package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Critères de la recherche avancée de véhicules. Tous les critères sont facultatifs :
 * un critère à null n'est pas appliqué. Les dates vont ensemble (début ET fin, jours inclus).
 */
public class CritereRecherche implements Serializable {

    private Long categorieId;
    private Carburant carburant;
    private Boite boite;
    /** Tarif journalier minimum (inclus). */
    private BigDecimal prixMin;
    /** Tarif journalier maximum (inclus). */
    private BigDecimal prixMax;
    /** Premier jour de la période souhaitée (inclus). */
    private LocalDate debut;
    /** Dernier jour de la période souhaitée (inclus). */
    private LocalDate fin;

    public boolean aUnePeriode() {
        return debut != null && fin != null;
    }

    public Long getCategorieId() { return categorieId; }
    public void setCategorieId(Long categorieId) { this.categorieId = categorieId; }

    public Carburant getCarburant() { return carburant; }
    public void setCarburant(Carburant carburant) { this.carburant = carburant; }

    public Boite getBoite() { return boite; }
    public void setBoite(Boite boite) { this.boite = boite; }

    public BigDecimal getPrixMin() { return prixMin; }
    public void setPrixMin(BigDecimal prixMin) { this.prixMin = prixMin; }

    public BigDecimal getPrixMax() { return prixMax; }
    public void setPrixMax(BigDecimal prixMax) { this.prixMax = prixMax; }

    public LocalDate getDebut() { return debut; }
    public void setDebut(LocalDate debut) { this.debut = debut; }

    public LocalDate getFin() { return fin; }
    public void setFin(LocalDate fin) { this.fin = fin; }
}
