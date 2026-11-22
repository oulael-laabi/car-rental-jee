package ma.uir.awd.dao;

import ma.uir.awd.model.Equipement;

public interface IEquipementDao extends IGenericDao<Equipement> {

    Equipement findByLibelle(String libelle);

    /** Nombre de réservations qui utilisent cet équipement. */
    long countUtilisations(Long idEquipement);
}
