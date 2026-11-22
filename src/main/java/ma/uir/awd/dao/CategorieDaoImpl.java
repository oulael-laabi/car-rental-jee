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
        // Tous les véhicules comptent, même désactivés : la clé étrangère les protège aussi.
        return session()
                .createQuery("select count(v) from Vehicule v where v.categorie.id = :id", Long.class)
                .setParameter("id", idCategorie)
                .uniqueResult();
    }
}
