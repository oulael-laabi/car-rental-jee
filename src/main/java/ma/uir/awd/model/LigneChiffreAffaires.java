package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Une ligne du tableau de bord : chiffre d'affaires d'un mois ou d'une catégorie.
 * Ce n'est pas une entité : elle est construite à partir de requêtes d'agrégation.
 */
public class LigneChiffreAffaires implements Serializable {

    private final String libelle;
    private final long nbFactures;
    /** Location + équipements + pénalités, hors TVA. */
    private final BigDecimal montantHt;
    private final BigDecimal total;
    /** Part de la barre (0 à 100) par rapport à la plus grande valeur du graphique. */
    private int pourcentageBarre;

    public LigneChiffreAffaires(String libelle, long nbFactures, BigDecimal montantHt, BigDecimal total) {
        this.libelle = libelle;
        this.nbFactures = nbFactures;
        this.montantHt = montantHt == null ? BigDecimal.ZERO : montantHt;
        this.total = total == null ? BigDecimal.ZERO : total;
    }

    public String getLibelle() { return libelle; }
    public long getNbFactures() { return nbFactures; }
    public BigDecimal getMontantHt() { return montantHt; }
    public BigDecimal getTotal() { return total; }
    public int getPourcentageBarre() { return pourcentageBarre; }
    public void setPourcentageBarre(int pourcentageBarre) { this.pourcentageBarre = pourcentageBarre; }
}
