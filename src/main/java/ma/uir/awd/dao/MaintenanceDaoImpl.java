package ma.uir.awd.dao;

import java.util.List;

import ma.uir.awd.model.Maintenance;

public class MaintenanceDaoImpl extends GenericDaoImpl<Maintenance> implements IMaintenanceDao {

    public MaintenanceDaoImpl() {
        super(Maintenance.class);
    }

    @Override
    public List<Maintenance> findByVehicule(Long idVehicule) {
        return session()
                .createQuery("from Maintenance m where m.vehicule.id = :id "
                        + "order by m.dateOperation desc, m.id desc", Maintenance.class)
                .setParameter("id", idVehicule)
                .getResultList();
    }
}
