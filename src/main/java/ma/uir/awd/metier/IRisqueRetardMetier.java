package ma.uir.awd.metier;

import java.util.List;
import java.util.Map;

import ma.uir.awd.model.EntrainementMl;
import ma.uir.awd.model.PredictionRisque;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.VerificationMotif;

/**
 * Composant intelligent : risque qu'une réservation se termine par un retour en retard.
 * Affiché à l'agent au moment du départ ; entraîné et suivi par l'administrateur.
 *
 * Le modèle apprend sur les locations clôturées de la base (lues par le DAO), est évalué sur des
 * locations qu'il n'a jamais vues, puis enregistré dans un fichier et rechargé : il n'est pas
 * ré-entraîné à chaque requête.
 */
public interface IRisqueRetardMetier {

    String TACHE = "RISQUE_RETARD";

    /**
     * Met le modèle en service : relit le fichier enregistré, ou, s'il n'existe pas encore
     * (première installation), entraîne et enregistre le modèle. Appelé au démarrage de l'application.
     */
    void preparerModele();

    /**
     * Prédiction pour une réservation. N'entraîne jamais et n'écrit rien en base :
     * sans modèle disponible, renvoie null et la page reste utilisable.
     */
    PredictionRisque predire(Reservation reservation);

    /** Prédictions pour plusieurs réservations, indexées par id de réservation (vide si pas de modèle). Même règle. */
    Map<Long, PredictionRisque> predire(List<Reservation> reservations);

    /**
     * Ré-entraîne le modèle sur l'historique actuel, l'évalue, l'enregistre et le met en service.
     * @return les métriques de cet entraînement (aussi enregistrées dans entrainement_ml)
     */
    EntrainementMl entrainer();

    /** Derniers entraînements, du plus récent au plus ancien. */
    List<EntrainementMl> historique(int max);

    /**
     * Pour chaque motif injecté dans les données générées : taux de retard observé vs risque moyen
     * prédit, sur le jeu de test. Vide si aucun modèle n'est disponible.
     */
    List<VerificationMotif> verifierMotifs();

    /** Coefficients du modèle en service, ou null. */
    String descriptionModele();
}
