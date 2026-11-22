package ma.uir.awd.dao;

import java.util.List;

import ma.uir.awd.model.Maintenance;

public interface IMaintenanceDao extends IGenericDao<Maintenance> {

    /** Journal de maintenance d'un véhicule, l'opération la plus récente d'abord. */
    List<Maintenance> findByVehicule(Long idVehicule);
}
