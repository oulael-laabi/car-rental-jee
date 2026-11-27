package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MapsId;
import javax.persistence.Table;
import javax.persistence.Column;

/** Détail d'équipement réservé : conserve le tarif appliqué au jour de la réservation. */
@Entity
@Table(name = "reservation_equipement")
public class ReservationEquipement implements Serializable {
    @EmbeddedId
    private ReservationEquipementId id = new ReservationEquipementId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("reservationId")
    @JoinColumn(name = "id_reservation", nullable = false)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("equipementId")
    @JoinColumn(name = "id_equipement", nullable = false)
    private Equipement equipement;

    @Column(name = "prix_applique", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixApplique;

    public ReservationEquipementId getId() { return id; }
    public void setId(ReservationEquipementId id) { this.id = id; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public Equipement getEquipement() { return equipement; }
    public void setEquipement(Equipement equipement) { this.equipement = equipement; }
    public BigDecimal getPrixApplique() { return prixApplique; }
    public void setPrixApplique(BigDecimal prixApplique) { this.prixApplique = prixApplique; }
}
