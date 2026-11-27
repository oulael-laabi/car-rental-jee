package ma.uir.awd.dao;

import java.util.List;
import ma.uir.awd.model.Reservation;

public class ReservationDaoImpl extends GenericDaoImpl<Reservation> implements IReservationDao {
    public ReservationDaoImpl() { super(Reservation.class); }

    @Override
    public List<Reservation> findByClient(Long idClient) {
        return session().createQuery(
                "select distinct r from Reservation r "
                + "join fetch r.vehicule "
                + "left join fetch r.detailsEquipements de "
                + "left join fetch de.equipement "
                + "left join fetch r.location loc left join fetch loc.facture "
                + "where r.client.id = :id order by r.dateCreation desc, r.id desc",
                Reservation.class)
            .setParameter("id", idClient)
            .getResultList();
    }

    @Override
    public List<Reservation> findAllWithDetails() {
        return session().createQuery(
                "select distinct r from Reservation r "
                + "join fetch r.client join fetch r.vehicule "
                + "left join fetch r.detailsEquipements de "
                + "left join fetch de.equipement order by r.id desc",
                Reservation.class)
            .getResultList();
    }
}
