package ma.uir.awd.metier;

import java.util.List;
import ma.uir.awd.model.Location;

public interface ILocationMetier {
    Location trouver(Long id);
    List<Location> listerPourAgent(Long idAgent);
    List<Location> listerToutes();
    List<Location> listerEnCours();
    Location demarrer(Long idReservation, Long idAgent, int kmDepart, int carburantDepart);
    Location enregistrerRetour(Long idLocation, Long idAgent, boolean administrateur, int kmRetour, int carburantRetour);
}
