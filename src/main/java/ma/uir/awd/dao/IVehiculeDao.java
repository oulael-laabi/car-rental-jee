package ma.uir.awd.dao;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Vehicule;

public interface IVehiculeDao extends IGenericDao<Vehicule> {

    /** Véhicules non supprimés (actif = true), triés par marque puis modèle. */
    List<Vehicule> findActifs();

    /** Cherche par plaque d'immatriculation (casse exacte), null si inconnue. */
    Vehicule findByImmatriculation(String immatriculation);

    /**
     * Véhicules non supprimés et pas en maintenance qui respectent les critères (catégorie, carburant, boîte, prix),
     * sans ceux dont l'identifiant figure dans idsExclus. Triés par tarif puis marque. Les dates du critère sont
     * ignorées ici : la disponibilité est décidée par la couche métier (voir findIdsOccupes).
     */
    List<Vehicule> rechercher(CritereRecherche critere, Collection<Long> idsExclus);

    /**
     * Identifiants des véhicules occupés pendant la période [debut, fin] (jours inclus) : réservation non annulée
     * qui chevauche la période. Une location terminée en retard occupe le véhicule jusqu'au jour du retour réel ;
     * une location en cours l'occupe au moins jusqu'à aujourdhui.
     */
    Set<Long> findIdsOccupes(LocalDate debut, LocalDate fin, LocalDate aujourdhui);

    /** Même règle que findIdsOccupes, pour un seul véhicule. */
    boolean estOccupe(Long idVehicule, LocalDate debut, LocalDate fin, LocalDate aujourdhui);
}
