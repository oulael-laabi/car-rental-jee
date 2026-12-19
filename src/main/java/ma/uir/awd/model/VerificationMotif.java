package ma.uir.awd.model;

import java.io.Serializable;

/**
 * Vérifie qu'un motif injecté par le générateur de données est retrouvé par le modèle :
 * sur le jeu de test, taux de retard réellement observé dans le groupe vs risque moyen prédit.
 */
public class VerificationMotif implements Serializable {

    private final String motif;
    private final String groupe;
    private final int nb;
    private final double tauxObserve;
    private final double risqueMoyenPredit;

    public VerificationMotif(String motif, String groupe, int nb, double tauxObserve, double risqueMoyenPredit) {
        this.motif = motif;
        this.groupe = groupe;
        this.nb = nb;
        this.tauxObserve = tauxObserve;
        this.risqueMoyenPredit = risqueMoyenPredit;
    }

    public String getMotif() { return motif; }
    public String getGroupe() { return groupe; }
    public int getNb() { return nb; }
    public double getTauxObserve() { return tauxObserve; }
    public double getRisqueMoyenPredit() { return risqueMoyenPredit; }
    public int getTauxObservePct() { return (int) Math.round(tauxObserve * 100); }
    public int getRisqueMoyenPreditPct() { return (int) Math.round(risqueMoyenPredit * 100); }
}
