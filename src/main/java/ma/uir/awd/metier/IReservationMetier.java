package ma.uir.awd.metier;

import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.model.Reservation;

public interface IReservationMetier {
    Reservation trouver(Long id);
    List<Reservation> listerPourClient(Long idClient);
    List<Reservation> listerToutes();
    Reservation reserver(Long idClient, Long idVehicule, LocalDate debut, LocalDate fin, List<Long> idsEquipements);
    void annuler(Long idReservation, Long idClient);
}
