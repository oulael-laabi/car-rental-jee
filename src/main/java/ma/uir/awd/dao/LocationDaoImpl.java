package ma.uir.awd.dao;

import java.util.List;
import ma.uir.awd.model.Location;

public class LocationDaoImpl extends GenericDaoImpl<Location> implements ILocationDao {
    public LocationDaoImpl() { super(Location.class); }

    @Override public Location findByReservation(Long idReservation) {
        return session().createQuery("select distinct l from Location l "
                + "join fetch l.reservation r join fetch r.client join fetch r.vehicule "
                + "left join fetch r.detailsEquipements de left join fetch de.equipement "
                + "where r.id = :id", Location.class)
            .setParameter("id", idReservation).uniqueResult();
    }

    @Override public List<Location> findByAgent(Long idAgent) {
        return session().createQuery("select distinct l from Location l "
                + "join fetch l.reservation r join fetch r.client join fetch r.vehicule "
                + "left join fetch r.detailsEquipements de left join fetch de.equipement "
                + "left join fetch l.facture where l.agent.id = :id order by l.dateDepart desc", Location.class)
            .setParameter("id", idAgent).getResultList();
    }

    @Override public List<Location> findAllWithDetails() {
        return session().createQuery("select distinct l from Location l "
                + "join fetch l.reservation r join fetch r.client join fetch r.vehicule "
                + "left join fetch r.detailsEquipements de left join fetch de.equipement "
                + "left join fetch l.facture order by l.dateDepart desc", Location.class).getResultList();
    }

    @Override public List<Location> findEnCours() {
        return session().createQuery("select distinct l from Location l "
                + "join fetch l.reservation r join fetch r.client join fetch r.vehicule "
                + "where l.dateRetourReelle is null order by l.dateRetourPrevue", Location.class).getResultList();
    }

    @Override public List<Location> findClotureesPourApprentissage() {
        return session().createQuery("select distinct l from Location l "
                + "join fetch l.reservation r join fetch r.client join fetch r.vehicule v join fetch v.categorie "
                + "left join fetch r.detailsEquipements "
                + "where l.dateRetourReelle is not null order by r.dateDebut, l.id", Location.class).getResultList();
    }
}
