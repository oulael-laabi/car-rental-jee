package ma.uir.awd.dao;

import ma.uir.awd.model.ReservationEquipement;

public class ReservationEquipementDaoImpl implements IReservationEquipementDao {
    @Override
    public void save(ReservationEquipement detail) {
        HibernateUtil.getSessionFactory().getCurrentSession().persist(detail);
    }
}
