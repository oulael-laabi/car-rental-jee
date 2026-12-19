package ma.uir.awd.metier;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

import ma.uir.awd.dao.EntrainementMlDaoImpl;
import ma.uir.awd.dao.IEntrainementMlDao;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.LocationDaoImpl;
import ma.uir.awd.metier.ml.Caracteristiques;
import ma.uir.awd.metier.ml.EntraineurRisqueRetard;
import ma.uir.awd.metier.ml.ModeleRisqueRetard;
import ma.uir.awd.metier.ml.StockageModele;
import ma.uir.awd.model.EntrainementMl;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.PredictionRisque;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.VerificationMotif;

public class RisqueRetardMetierImpl implements IRisqueRetardMetier {

    /** Modèle en service, partagé par toutes les requêtes ; remplacé d'un seul coup après un ré-entraînement. */
    private static final AtomicReference<ModeleRisqueRetard> MODELE_EN_SERVICE = new AtomicReference<>();
    private static final Object VERROU = new Object();

    private final ILocationDao locationDao;
    private final IEntrainementMlDao entrainementDao;

    public RisqueRetardMetierImpl() {
        this(new LocationDaoImpl(), new EntrainementMlDaoImpl());
    }

    public RisqueRetardMetierImpl(ILocationDao locationDao, IEntrainementMlDao entrainementDao) {
        this.locationDao = locationDao;
        this.entrainementDao = entrainementDao;
    }

    @Override
    public void preparerModele() {
        modele(true);
    }

    @Override
    public PredictionRisque predire(Reservation reservation) {
        if (reservation == null) return null;
        return predire(List.of(reservation)).get(reservation.getId());
    }

    @Override
    public Map<Long, PredictionRisque> predire(List<Reservation> reservations) {
        Map<Long, PredictionRisque> resultat = new HashMap<>();
        if (reservations == null) return resultat;
        try {
            // Côté agent : jamais d'entraînement ni d'écriture en base pendant la requête.
            ModeleRisqueRetard modele = modele(false);
            if (modele == null) return resultat;
            for (Reservation r : reservations) {
                resultat.put(r.getId(), modele.predire(Caracteristiques.de(r)));
            }
        } catch (RuntimeException | LinkageError e) {
            // La prédiction est une aide : en cas de problème (librairie, fichier), la page agent reste utilisable.
            resultat.clear();
        }
        return resultat;
    }

    @Override
    public EntrainementMl entrainer() {
        synchronized (VERROU) {
            EntraineurRisqueRetard.Resultat res = EntraineurRisqueRetard.entrainer(locationDao.findClotureesPourApprentissage());
            Path fichier;
            try {
                fichier = StockageModele.enregistrer(res.modele);
            } catch (IOException e) {
                throw new MetierException("Le modèle n'a pas pu être enregistré : " + e.getMessage());
            }
            MODELE_EN_SERVICE.set(res.modele);

            EntrainementMl e = new EntrainementMl();
            e.setDateExecution(LocalDateTime.now());
            e.setTache(TACHE);
            e.setAlgorithme(EntraineurRisqueRetard.ALGORITHME);
            e.setMetrique("AUC");
            e.setScoreModele(arrondi(res.aucModele));
            e.setScoreBaseline(arrondi(res.aucBaseline));
            e.setF1Modele(arrondi(res.f1Modele));
            e.setF1Baseline(arrondi(res.f1Baseline));
            e.setPrecisionModele(arrondi(res.precisionModele));
            e.setRappelModele(arrondi(res.rappelModele));
            e.setSeuil(arrondi(res.modele.getSeuil()));
            e.setTauxRetardTest(arrondi(res.tauxRetardTest));
            e.setDecoupage(res.decoupage);
            e.setNbTrain(res.nbTrain);
            e.setNbTest(res.nbTest);
            e.setCheminModele(fichier.toString());
            entrainementDao.save(e);
            return e;
        }
    }

    @Override
    public List<EntrainementMl> historique(int max) {
        return entrainementDao.findDerniers(TACHE, max);
    }

    @Override
    public List<VerificationMotif> verifierMotifs() {
        ModeleRisqueRetard modele = modele(true);
        List<VerificationMotif> motifs = new ArrayList<>();
        if (modele == null) return motifs;
        List<Location> test = EntraineurRisqueRetard.decouper(locationDao.findClotureesPourApprentissage()).test;
        List<Caracteristiques> c = new ArrayList<>();
        boolean[] retard = new boolean[test.size()];
        double[] p = new double[test.size()];
        for (int i = 0; i < test.size(); i++) {
            Caracteristiques x = Caracteristiques.de(test.get(i).getReservation());
            c.add(x);
            retard[i] = Caracteristiques.estEnRetard(test.get(i));
            p[i] = modele.probabilite(x);
        }
        // Motifs injectés par sql/generate_seed.py (fonction proba_retard)
        ajouter(motifs, "Âge du conducteur", "moins de 25 ans", c, retard, p, x -> x.age < 25);
        ajouter(motifs, "Âge du conducteur", "25 à 29 ans", c, retard, p, x -> x.age >= 25 && x.age < 30);
        ajouter(motifs, "Âge du conducteur", "30 ans et plus", c, retard, p, x -> x.age >= 30);
        ajouter(motifs, "Ancienneté du permis", "moins de 2 ans", c, retard, p, x -> x.anciennetePermis < 2);
        ajouter(motifs, "Ancienneté du permis", "2 ans et plus", c, retard, p, x -> x.anciennetePermis >= 2);
        ajouter(motifs, "Durée prévue", "8 jours et plus", c, retard, p, x -> x.dureePrevue >= 8);
        ajouter(motifs, "Durée prévue", "moins de 8 jours", c, retard, p, x -> x.dureePrevue < 8);
        // Les longues locations sont prises par des profils peu risqués (aucun moins de 25 ans) : l'effet de la
        // durée n'apparaît qu'à profil comparable.
        Predicate<Caracteristiques> profilSur = x -> x.age >= 30 && x.anciennetePermis >= 2;
        ajouter(motifs, "Durée, profil comparable (30 ans et plus, permis de 2 ans et plus)", "8 jours et plus",
                c, retard, p, x -> profilSur.test(x) && x.dureePrevue >= 8);
        ajouter(motifs, "Durée, profil comparable (30 ans et plus, permis de 2 ans et plus)", "moins de 8 jours",
                c, retard, p, x -> profilSur.test(x) && x.dureePrevue < 8);
        // Témoin : aucun effet injecté, le modèle ne doit pas inventer d'écart
        ajouter(motifs, "Témoin (aucun effet injecté)", "départ le week-end", c, retard, p, Caracteristiques::departWeekEnd);
        ajouter(motifs, "Témoin (aucun effet injecté)", "départ en semaine", c, retard, p, x -> !x.departWeekEnd());
        return motifs;
    }

    @Override
    public String descriptionModele() {
        ModeleRisqueRetard modele = modele(true);
        return modele == null ? null : modele.getDescription();
    }

    /**
     * Modèle en service : en mémoire, sinon relu depuis le fichier, sinon (si entrainerSiAbsent)
     * entraîné une fois puis enregistré. Null si indisponible.
     */
    private ModeleRisqueRetard modele(boolean entrainerSiAbsent) {
        ModeleRisqueRetard m = MODELE_EN_SERVICE.get();
        if (m != null) return m;
        if (!entrainerSiAbsent) {
            // Lecture seule, sans verrou : une page agent n'attend jamais un entraînement en cours.
            m = StockageModele.charger();
            if (m == null) return null;
            MODELE_EN_SERVICE.compareAndSet(null, m); // ne remplace pas un modèle plus récent
            return MODELE_EN_SERVICE.get();
        }
        synchronized (VERROU) {
            if (MODELE_EN_SERVICE.get() == null) {
                m = StockageModele.charger();
                if (m != null) MODELE_EN_SERVICE.compareAndSet(null, m);
            }
            if (MODELE_EN_SERVICE.get() == null) {
                try {
                    entrainer();
                } catch (MetierException e) {
                    return null;
                }
            }
            return MODELE_EN_SERVICE.get();
        }
    }

    private static void ajouter(List<VerificationMotif> motifs, String motif, String groupe,
            List<Caracteristiques> c, boolean[] retard, double[] p, Predicate<Caracteristiques> filtre) {
        int n = 0, nRetard = 0;
        double sommeP = 0;
        for (int i = 0; i < c.size(); i++) {
            if (filtre.test(c.get(i))) {
                n++;
                if (retard[i]) nRetard++;
                sommeP += p[i];
            }
        }
        if (n > 0) motifs.add(new VerificationMotif(motif, groupe, n, nRetard / (double) n, sommeP / n));
    }

    private static BigDecimal arrondi(double x) {
        return BigDecimal.valueOf(x).setScale(4, RoundingMode.HALF_UP);
    }

}
