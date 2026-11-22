package ma.uir.awd.web.action.commun;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.web.util.PhotoStockage;

/**
 * Envoie la photo d'un véhicule au navigateur (URL : /vehiculePhoto?id=3).
 * Publique : le catalogue des clients affichera aussi les photos.
 * Le nom du fichier vient uniquement de la base de données, jamais de la requête.
 */
public class VehiculePhotoAction extends ActionSupport {

    public static final String NOTFOUND = "notfound";

    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();

    private Long id;
    private InputStream inputStream;
    private String contentType;

    @Override
    public String execute() throws IOException {
        Vehicule v = (id == null) ? null : vehiculeMetier.trouver(id);
        if (v == null || v.getPhoto() == null) {
            return NOTFOUND;
        }
        Path fichier = PhotoStockage.resoudre(v.getPhoto());
        if (fichier == null) {
            return NOTFOUND;
        }
        contentType = PhotoStockage.contentType(v.getPhoto());
        inputStream = Files.newInputStream(fichier);
        return SUCCESS;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public InputStream getInputStream() { return inputStream; }
    public String getContentType() { return contentType; }
}
