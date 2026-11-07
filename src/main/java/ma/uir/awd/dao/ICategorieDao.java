package ma.uir.awd.dao;

import ma.uir.awd.model.Categorie;

public interface ICategorieDao extends IGenericDao<Categorie> {

    Categorie findByLibelle(String libelle);

    /** Nombre de véhicules rattachés à la catégorie. */
    long countVehicules(Long idCategorie);
}
