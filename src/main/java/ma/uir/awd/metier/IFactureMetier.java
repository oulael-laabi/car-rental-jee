package ma.uir.awd.metier;

import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;

public interface IFactureMetier {
    Facture trouver(Long id);
    Facture trouverPourLocation(Long idLocation);
    Facture generer(Location location);
}
