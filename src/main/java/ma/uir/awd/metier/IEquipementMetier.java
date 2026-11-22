package ma.uir.awd.metier;

import java.util.List;

import ma.uir.awd.model.Equipement;

public interface IEquipementMetier {

    List<Equipement> lister();

    Equipement trouver(Long id);

    /** Crée ou modifie un équipement. Refuse un libellé déjà utilisé ou un prix négatif. */
    Equipement enregistrer(Equipement equipement);

    /** Refuse la suppression si l'équipement figure dans des réservations. */
    void supprimer(Long id);
}
