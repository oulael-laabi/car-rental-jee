package ma.uir.awd.model;

import java.io.Serializable;

/** Sortie du modèle pour une réservation : probabilité estimée de retour en retard. */
public class PredictionRisque implements Serializable {

    private final double probabilite;
    private final NiveauRisque niveau;
    /** Taux de retard moyen de l'historique d'apprentissage, pour situer la probabilité. */
    private final double tauxMoyen;

    public PredictionRisque(double probabilite, NiveauRisque niveau, double tauxMoyen) {
        this.probabilite = probabilite;
        this.niveau = niveau;
        this.tauxMoyen = tauxMoyen;
    }

    public double getProbabilite() { return probabilite; }
    public NiveauRisque getNiveau() { return niveau; }
    /** Probabilité en pourcentage entier (ex. 37). */
    public int getPourcentage() { return (int) Math.round(probabilite * 100); }
    public int getPourcentageMoyen() { return (int) Math.round(tauxMoyen * 100); }
}
