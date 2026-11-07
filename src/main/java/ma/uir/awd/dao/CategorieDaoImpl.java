package ma.uir.awd.dao;

import ma.uir.awd.model.Categorie;

public class CategorieDaoImpl extends GenericDaoImpl<Categorie> implements ICategorieDao {

    public CategorieDaoImpl() {
        super(Categorie.class);
    }

    @Override
    public Categorie findByLibelle(String libelle) {
        // Requête paramétrée : jamais de concaténation de la saisie utilisateur
        return session()
                .createQuery("from Categorie c where c.libelle = :libelle", Categorie.class)
                .setParameter("libelle", libelle)
                .uniqueResult();
    }

    @Override
    public long countVehicules(Long idCategorie) {
        // SQL natif tant que l'entité Vehicule n'existe pas.
        // À remplacer par : select count(v) from Vehicule v where v.categorie.id = :id
        Number n = (Number) session()
                .createNativeQuery("SELECT COUNT(*) FROM vehicule WHERE id_categorie = :id")
                .setParameter("id", idCategorie)
                .getSingleResult();
        return n.longValue();
    }
}
