package ma.uir.awd.dao;

import java.util.List;
import ma.uir.awd.model.Reservation;

public interface IReservationDao extends IGenericDao<Reservation> {
    List<Reservation> findByClient(Long idClient);
    List<Reservation> findAllWithDetails();
}
