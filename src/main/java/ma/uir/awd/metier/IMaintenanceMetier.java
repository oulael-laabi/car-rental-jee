package ma.uir.awd.metier;

import java.util.List;

import ma.uir.awd.model.Maintenance;

public interface IMaintenanceMetier {

    /** Journal de maintenance du véhicule, l'opération la plus récente d'abord. */
    List<Maintenance> historique(Long idVehicule);

    /**
     * Ajoute une opération au journal du véhicule (sans changer son statut).
     * Refuse une date future, un type vide, un coût ou un kilométrage négatif.
     * Si le kilométrage de l'opération dépasse celui du véhicule, le véhicule est mis à jour.
     */
    Maintenance enregistrer(Long idVehicule, Maintenance operation);

    /**
     * Termine la maintenance : enregistre l'opération puis remet le véhicule DISPONIBLE.
     * Refusé si le véhicule n'est pas en maintenance.
     */
    Maintenance terminer(Long idVehicule, Maintenance operation);
}
