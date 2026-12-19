package ma.uir.awd.dao;

import java.util.List;
import ma.uir.awd.model.Location;

public interface ILocationDao extends IGenericDao<Location> {
    Location findByReservation(Long idReservation);
    List<Location> findByAgent(Long idAgent);
    List<Location> findAllWithDetails();
    List<Location> findEnCours();
    /**
     * Données d'apprentissage du modèle ML : locations clôturées (retour enregistré), avec client,
     * véhicule, catégorie et équipements, triées par date de début de réservation.
     */
    List<Location> findClotureesPourApprentissage();
}
