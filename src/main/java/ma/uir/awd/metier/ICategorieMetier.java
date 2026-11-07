package ma.uir.awd.metier;

import java.util.List;

import ma.uir.awd.model.Categorie;

public interface ICategorieMetier {

    List<Categorie> lister();

    Categorie trouver(Long id);

    /** Crée ou modifie une catégorie. Refuse un libellé déjà utilisé. */
    Categorie enregistrer(Categorie categorie);

    /** Refuse la suppression si des véhicules utilisent la catégorie. */
    void supprimer(Long id);
}
