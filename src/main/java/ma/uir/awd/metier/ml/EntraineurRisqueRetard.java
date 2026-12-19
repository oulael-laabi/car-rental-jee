package ma.uir.awd.metier.ml;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Location;
import weka.classifiers.functions.Logistic;
import weka.core.Instances;

/**
 * Apprentissage et évaluation du modèle de risque de retard.
 *
 * Découpage CHRONOLOGIQUE : les 80 % de locations les plus anciennes servent à l'apprentissage,
 * les 20 % les plus récentes au test. C'est la situation réelle (prédire l'avenir à partir du passé)
 * et aucune information du futur ne fuit dans l'apprentissage. Le découpage est déterministe.
 *
 * Modèle : régression logistique (Weka). Elle donne une probabilité et des coefficients lisibles,
 * ce qui permet de vérifier qu'elle a retrouvé les motifs du générateur de données.
 * Variables : voir ModeleRisqueRetard.construireEntete.
 *
 * Pourquoi l'AUC comme métrique principale : environ 14 % des locations finissent en retard et aucun
 * profil ne dépasse 50 % de risque. Au seuil habituel de 0,5 tout modèle prédirait « jamais en retard »
 * (comme la baseline) ; l'AUC mesure la capacité à CLASSER les réservations du plus au moins risqué,
 * sans dépendre d'un seuil. Le F1 est donné en plus, au seuil choisi sur l'apprentissage.
 *
 * Baseline : classe majoritaire (« jamais en retard ») : AUC 0,5 et F1 0 pour la classe retard.
 */
public final class EntraineurRisqueRetard {

    public static final String ALGORITHME = "Régression logistique (Weka Logistic, ridge 1e-4)";
    public static final double PART_APPRENTISSAGE = 0.8;
    public static final int MINIMUM_LOCATIONS = 100;

    private EntraineurRisqueRetard() {
    }

    /** Découpage partagé par l'entraînement et la vérification des motifs. */
    public static final class Decoupage {
        public final List<Location> apprentissage;
        public final List<Location> test;

        Decoupage(List<Location> apprentissage, List<Location> test) {
            this.apprentissage = apprentissage;
            this.test = test;
        }
    }

    public static final class Resultat {
        public ModeleRisqueRetard modele;
        public int nbTrain;
        public int nbTest;
        public double aucModele;
        public double aucBaseline;
        public double f1Modele;
        public double f1Baseline;
        public double precisionModele;
        public double rappelModele;
        public double tauxRetardTest;
        public String decoupage;
    }

    /** @param locations locations clôturées triées par date de début de réservation */
    public static Decoupage decouper(List<Location> locations) {
        int nTrain = (int) Math.round(locations.size() * PART_APPRENTISSAGE);
        return new Decoupage(new ArrayList<>(locations.subList(0, nTrain)),
                new ArrayList<>(locations.subList(nTrain, locations.size())));
    }

    public static Resultat entrainer(List<Location> locations) {
        if (locations.size() < MINIMUM_LOCATIONS) {
            throw new MetierException("Historique insuffisant pour entraîner le modèle : "
                    + locations.size() + " locations clôturées (minimum " + MINIMUM_LOCATIONS + ").");
        }
        Decoupage d = decouper(locations);
        boolean[] yTrain = etiquettes(d.apprentissage);
        boolean[] yTest = etiquettes(d.test);
        if (Metriques.taux(yTrain) == 0 || Metriques.taux(yTrain) == 1) {
            throw new MetierException("L'historique d'apprentissage ne contient pas à la fois des retours à l'heure et en retard.");
        }

        TreeSet<String> categories = new TreeSet<>();
        for (Location l : d.apprentissage) {
            Caracteristiques c = Caracteristiques.de(l.getReservation());
            if (c.categorie != null) categories.add(c.categorie);
        }
        Instances entete = ModeleRisqueRetard.construireEntete(new ArrayList<>(categories));
        Instances train = new Instances(entete, d.apprentissage.size());
        for (int i = 0; i < d.apprentissage.size(); i++) {
            train.add(ModeleRisqueRetard.versInstance(entete, Caracteristiques.de(d.apprentissage.get(i).getReservation()), yTrain[i]));
        }

        Logistic logistique = new Logistic();
        logistique.setRidge(1e-4);
        try {
            logistique.buildClassifier(train);
        } catch (Exception e) {
            throw new MetierException("Échec de l'apprentissage : " + e.getMessage());
        }

        // Seuil « risque élevé » choisi sur l'APPRENTISSAGE uniquement (le test reste jamais vu).
        ModeleRisqueRetard provisoire = new ModeleRisqueRetard(logistique, entete, 0.5, 0, "");
        double[] pTrain = probabilites(provisoire, d.apprentissage);
        double seuil = Metriques.meilleurSeuil(pTrain, yTrain);
        ModeleRisqueRetard modele = new ModeleRisqueRetard(logistique, entete, seuil, Metriques.taux(yTrain),
                logistique.toString());

        double[] pTest = probabilites(modele, d.test);
        double[] baseline = new double[d.test.size()]; // « jamais en retard » : score 0 pour tous
        int[] cModele = Metriques.confusion(pTest, yTest, seuil);
        int[] cBaseline = Metriques.confusion(baseline, yTest, 0.5);

        Resultat r = new Resultat();
        r.modele = modele;
        r.nbTrain = d.apprentissage.size();
        r.nbTest = d.test.size();
        r.aucModele = Metriques.auc(pTest, yTest);
        r.aucBaseline = Metriques.auc(baseline, yTest);
        r.f1Modele = Metriques.f1(cModele);
        r.f1Baseline = Metriques.f1(cBaseline);
        r.precisionModele = Metriques.precision(cModele);
        r.rappelModele = Metriques.rappel(cModele);
        r.tauxRetardTest = Metriques.taux(yTest);
        r.decoupage = "Chronologique 80/20 : apprentissage jusqu'au "
                + d.apprentissage.get(d.apprentissage.size() - 1).getReservation().getDateDebut()
                + ", test du " + d.test.get(0).getReservation().getDateDebut()
                + " au " + d.test.get(d.test.size() - 1).getReservation().getDateDebut();
        return r;
    }

    private static boolean[] etiquettes(List<Location> locations) {
        boolean[] y = new boolean[locations.size()];
        for (int i = 0; i < y.length; i++) y[i] = Caracteristiques.estEnRetard(locations.get(i));
        return y;
    }

    private static double[] probabilites(ModeleRisqueRetard modele, List<Location> locations) {
        double[] p = new double[locations.size()];
        for (int i = 0; i < p.length; i++) p[i] = modele.probabilite(Caracteristiques.de(locations.get(i).getReservation()));
        return p;
    }
}
