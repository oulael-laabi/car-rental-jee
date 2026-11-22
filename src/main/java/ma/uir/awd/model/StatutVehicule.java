package ma.uir.awd.model;

/**
 * Statut d'un véhicule (colonne vehicule.statut).
 * Seule la maintenance est posée à la main ; LOUE et DISPONIBLE suivent le cycle de location.
 * Les noms servent aussi de classes CSS : statut-DISPONIBLE, statut-LOUE, statut-MAINTENANCE.
 */
public enum StatutVehicule {
    DISPONIBLE,
    LOUE,
    MAINTENANCE
}
