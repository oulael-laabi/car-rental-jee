package ma.uir.awd.model;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/** Clé composite de la ligne reservation_equipement. */
@Embeddable
public class ReservationEquipementId implements Serializable {
    @Column(name = "id_reservation")
    private Long reservationId;

    @Column(name = "id_equipement")
    private Long equipementId;

    public ReservationEquipementId() { }
    public ReservationEquipementId(Long reservationId, Long equipementId) {
        this.reservationId = reservationId;
        this.equipementId = equipementId;
    }
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public Long getEquipementId() { return equipementId; }
    public void setEquipementId(Long equipementId) { this.equipementId = equipementId; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReservationEquipementId)) return false;
        ReservationEquipementId that = (ReservationEquipementId) o;
        return Objects.equals(reservationId, that.reservationId)
                && Objects.equals(equipementId, that.equipementId);
    }
    @Override public int hashCode() { return Objects.hash(reservationId, equipementId); }
}
