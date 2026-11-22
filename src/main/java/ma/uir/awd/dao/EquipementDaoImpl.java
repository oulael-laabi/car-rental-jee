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
        // SQL natif tant que l'association Reservation <-> Equipement n'est pas mappée (bloc B).
        // À remplacer ensuite par une requête HQL sur l'entité d'association.
        Number n = (Number) session()
                .createNativeQuery("SELECT COUNT(*) FROM reservation_equipement WHERE id_equipement = :id")
                .setParameter("id", idEquipement)
                .getSingleResult();
        return n.longValue();
    }
}
