package ma.uir.awd.metier;

import java.time.LocalDate;
import java.util.List;

import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Vehicule;

/**
 * Règles métier de la flotte.
 * Les méthodes marquerLoue / marquerDisponible / mettreAJourKilometrage sont destinées
 * au cycle de location (départ et retour) : elles vérifient que la transition est permise.
 */
public interface IVehiculeMetier {

    /** Véhicules non supprimés, triés par marque puis modèle. */
    List<Vehicule> lister();

    Vehicule trouver(Long id);

    /**
     * Crée ou modifie un véhicule. Refuse une plaque déjà utilisée, un tarif négatif,
     * un nombre de places hors de 1 à 9. Un nouveau véhicule est DISPONIBLE et actif.
     * Ne change jamais le statut ni l'état actif d'un véhicule existant.
     * Pour une modification, passer un objet détaché portant l'id (par exemple new Vehicule() + setId) :
     * ses champs (dont la photo) remplacent ceux du véhicule enregistré, et seulement si tout est valide.
     */
    Vehicule enregistrer(Vehicule vehicule);

    /** Suppression logique (actif = false). Refusée si le véhicule est actuellement loué. */
    void desactiver(Long id);

    /** DISPONIBLE -> MAINTENANCE. Refusé s'il est loué, déjà en maintenance ou supprimé. */
    void mettreEnMaintenance(Long id);

    /** MAINTENANCE -> DISPONIBLE. Refusé si le véhicule n'est pas en maintenance. */
    void sortirDeMaintenance(Long id);

    /** DISPONIBLE -> LOUE (au départ). Refusé si le véhicule n'est pas disponible. */
    void marquerLoue(Long id);

    /** LOUE -> DISPONIBLE (au retour). Refusé si le véhicule n'est pas loué. */
    void marquerDisponible(Long id);

    /** Met à jour le kilométrage actuel. Sans effet si la valeur n'est pas supérieure à l'actuelle. */
    void mettreAJourKilometrage(Long id, int kilometrage);

    /**
     * Recherche avancée : catégorie, carburant, boîte, fourchette de prix et disponibilité sur une période.
     * Ne renvoie jamais un véhicule supprimé ou en maintenance. Avec une période, ne renvoie que les véhicules
     * libres tous les jours de [debut, fin] (voir estDisponible). Tous les critères sont facultatifs.
     * @throws MetierException si les critères sont incohérents (une seule date, période dans le passé, fin avant début,
     *                         prix négatif, minimum supérieur au maximum)
     */
    List<Vehicule> rechercher(CritereRecherche critere);

    /**
     * Règle de disponibilité à réutiliser pour les RÉSERVATIONS (détection de conflits) : le véhicule existe,
     * n'est pas supprimé, n'est pas en maintenance et n'est ni réservé ni loué un seul jour de [debut, fin]
     * (jours inclus). Les réservations annulées ne comptent pas.
     * @throws MetierException si les dates sont absentes ou si fin est avant debut
     */
    boolean estDisponible(Long idVehicule, LocalDate debut, LocalDate fin);
}
