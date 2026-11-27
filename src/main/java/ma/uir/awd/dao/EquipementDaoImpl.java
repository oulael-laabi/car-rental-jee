package ma.uir.awd.dao;

import ma.uir.awd.model.Equipement;

public class EquipementDaoImpl extends GenericDaoImpl<Equipement> implements IEquipementDao {

    public EquipementDaoImpl() {
        super(Equipement.class);
    }

    @Override
    public Equipement findByLibelle(String libelle) {
        return session()
                .createQuery("from Equipement e where e.libelle = :libelle", Equipement.class)
                .setParameter("libelle", libelle)
                .uniqueResult();
    }

    @Override
    public long countUtilisations(Long idEquipement) {
        Long nombre = session()
                .createQuery("select count(re.id.equipementId) from ReservationEquipement re "
                        + "where re.equipement.id = :id", Long.class)
                .setParameter("id", idEquipement)
                .getSingleResult();
        return nombre;
    }
}
