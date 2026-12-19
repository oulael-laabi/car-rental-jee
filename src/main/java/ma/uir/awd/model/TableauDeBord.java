package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/** Données du tableau de bord administrateur pour une période. */
public class TableauDeBord implements Serializable {

    private final int nbMois;
    private final List<LigneChiffreAffaires> parMois;
    private final List<LigneChiffreAffaires> parCategorie;
    private final BigDecimal chiffreAffairesHt;
    private final BigDecimal chiffreAffairesTtc;
    private final long nbFactures;
    private final long locationsEnCours;
    private final long locationsEnRetard;

    public TableauDeBord(int nbMois, List<LigneChiffreAffaires> parMois, List<LigneChiffreAffaires> parCategorie,
            BigDecimal chiffreAffairesHt, BigDecimal chiffreAffairesTtc, long nbFactures,
            long locationsEnCours, long locationsEnRetard) {
        this.nbMois = nbMois;
        this.parMois = parMois;
        this.parCategorie = parCategorie;
        this.chiffreAffairesHt = chiffreAffairesHt;
        this.chiffreAffairesTtc = chiffreAffairesTtc;
        this.nbFactures = nbFactures;
        this.locationsEnCours = locationsEnCours;
        this.locationsEnRetard = locationsEnRetard;
    }

    public int getNbMois() { return nbMois; }
    public List<LigneChiffreAffaires> getParMois() { return parMois; }
    public List<LigneChiffreAffaires> getParCategorie() { return parCategorie; }
    public BigDecimal getChiffreAffairesHt() { return chiffreAffairesHt; }
    public BigDecimal getChiffreAffairesTtc() { return chiffreAffairesTtc; }
    public long getNbFactures() { return nbFactures; }
    public long getLocationsEnCours() { return locationsEnCours; }
    public long getLocationsEnRetard() { return locationsEnRetard; }

    /** Panier moyen HT par facture. */
    public BigDecimal getPanierMoyenHt() {
        return nbFactures == 0 ? BigDecimal.ZERO
                : chiffreAffairesHt.divide(BigDecimal.valueOf(nbFactures), 2, java.math.RoundingMode.HALF_UP);
    }
}
