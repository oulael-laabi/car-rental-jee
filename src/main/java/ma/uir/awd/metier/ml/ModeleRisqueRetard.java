package ma.uir.awd.metier.ml;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ma.uir.awd.model.NiveauRisque;
import ma.uir.awd.model.PredictionRisque;
import weka.classifiers.Classifier;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.Utils;

/**
 * Modèle entraîné + tout ce qu'il faut pour s'en servir après rechargement :
 * l'en-tête Weka (liste et ordre des attributs, catégories connues), le seuil de décision et le
 * taux de retard de référence. Sérialisé tel quel dans un fichier par StockageModele.
 */
public final class ModeleRisqueRetard implements Serializable {

    /** À changer si les attributs changent : un ancien fichier devient illisible et le modèle est ré-entraîné. */
    private static final long serialVersionUID = 3L;

    static final String OUI = "oui";
    static final String NON = "non";

    private final Classifier classifieur;
    /** En-tête vide (aucune ligne) : définit les attributs dans le même ordre qu'à l'apprentissage. */
    private final Instances entete;
    /** Probabilité à partir de laquelle le risque est « élevé » (choisie sur l'apprentissage). */
    private final double seuil;
    /** Taux de retard observé à l'apprentissage (affiché à côté de la prédiction pour la situer). */
    private final double tauxReference;
    private final LocalDateTime dateEntrainement;
    private final String description;

    ModeleRisqueRetard(Classifier classifieur, Instances entete, double seuil, double tauxReference,
            String description) {
        this.classifieur = classifieur;
        this.entete = new Instances(entete, 0);
        this.seuil = seuil;
        this.tauxReference = tauxReference;
        this.dateEntrainement = LocalDateTime.now();
        this.description = description;
    }

    /**
     * Construit l'en-tête Weka ; les catégories connues à l'apprentissage deviennent les valeurs possibles.
     *
     * Choix des variables (validation croisée chronologique sur l'apprentissage seul, voir le rapport) :
     * - log de l'âge et du permis en plus des valeurs brutes : le risque baisse vite chez les jeunes
     *   conducteurs et les permis récents puis se stabilise, ce qu'une droite seule ne capte pas ;
     * - mois et jour de la semaine retirés : sans effet, ils ajoutaient 17 coefficients et du sur-apprentissage.
     */
    static Instances construireEntete(List<String> categories) {
        ArrayList<Attribute> attributs = new ArrayList<>();
        attributs.add(new Attribute("age"));
        attributs.add(new Attribute("log_age"));
        attributs.add(new Attribute("anciennete_permis"));
        attributs.add(new Attribute("log_anciennete_permis"));
        attributs.add(new Attribute("duree_prevue"));
        attributs.add(new Attribute("nb_equipements"));
        attributs.add(new Attribute("tarif_journalier"));
        attributs.add(new Attribute("categorie", new ArrayList<>(categories)));
        // « oui » en premier : Weka affiche les coefficients de la première classe, ils se lisent donc
        // directement dans le sens du risque de retard (rapport de cotes > 1 = risque plus élevé).
        attributs.add(new Attribute("en_retard", List.of(OUI, NON)));
        Instances entete = new Instances("risque_retard", attributs, 0);
        entete.setClassIndex(entete.numAttributes() - 1);
        return entete;
    }

    /** Transforme des caractéristiques en ligne Weka ; une catégorie inconnue devient une valeur manquante. */
    static Instance versInstance(Instances entete, Caracteristiques c, Boolean enRetard) {
        double[] v = new double[entete.numAttributes()];
        v[0] = manquantSiNaN(c.age);
        v[1] = manquantSiNaN(Math.log(Math.max(c.age, 1)));
        v[2] = manquantSiNaN(c.anciennetePermis);
        v[3] = manquantSiNaN(Math.log(Math.max(c.anciennetePermis, 0) + 0.5));
        v[4] = c.dureePrevue;
        v[5] = c.nbEquipements;
        v[6] = manquantSiNaN(c.tarifJournalier);
        int cat = c.categorie == null ? -1 : entete.attribute("categorie").indexOfValue(c.categorie);
        v[7] = cat < 0 ? Utils.missingValue() : cat;
        v[8] = enRetard == null ? Utils.missingValue() : entete.classAttribute().indexOfValue(enRetard ? OUI : NON);
        Instance instance = new DenseInstance(1.0, v);
        instance.setDataset(entete);
        return instance;
    }

    /** Probabilité estimée d'un retour en retard. */
    public synchronized double probabilite(Caracteristiques c) {
        try {
            double[] distribution = classifieur.distributionForInstance(versInstance(entete, c, null));
            return distribution[entete.classAttribute().indexOfValue(OUI)];
        } catch (Exception e) {
            throw new IllegalStateException("Prédiction impossible : " + e.getMessage(), e);
        }
    }

    public PredictionRisque predire(Caracteristiques c) {
        double p = probabilite(c);
        return new PredictionRisque(p, p >= seuil ? NiveauRisque.ELEVE : NiveauRisque.FAIBLE, tauxReference);
    }

    public double getSeuil() { return seuil; }
    public double getTauxReference() { return tauxReference; }
    public LocalDateTime getDateEntrainement() { return dateEntrainement; }
    /** Texte du modèle (coefficients et rapports de cotes de la régression logistique). */
    public String getDescription() { return description; }

    private static double manquantSiNaN(double x) {
        return Double.isNaN(x) ? Utils.missingValue() : x;
    }
}
