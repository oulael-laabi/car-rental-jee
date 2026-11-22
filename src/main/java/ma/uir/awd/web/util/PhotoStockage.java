package ma.uir.awd.web.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Stockage des photos de véhicules, HORS de l'application.
 *
 * Pourquoi hors du war : deploy.bat supprime le dossier de l'application à chaque déploiement,
 * les photos y seraient perdues. Dossier utilisé, par ordre de priorité :
 *   1. la propriété système  -Dupload.dir=...
 *   2. la clé  upload.dir  de db.properties
 *   3. par défaut :  ~/car-rental-uploads
 *
 * Sécurité : le type du fichier est déterminé par son contenu (signature), jamais par le nom
 * envoyé par le navigateur ; le nom enregistré est un UUID généré ici ; une photo n'est lue
 * que si son nom respecte exactement ce format (aucun chemin fourni par l'utilisateur).
 */
public final class PhotoStockage {

    public static final long TAILLE_MAX = 2L * 1024 * 1024; // 2 Mo

    private static final Pattern NOM_VALIDE =
            Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)");

    private static final String MSG_FORMAT = "Format non accepté : choisissez une image JPG ou PNG.";

    private static Path dossier;

    private PhotoStockage() {
    }

    /** Dossier de stockage (créé au besoin). */
    public static synchronized Path dossier() throws IOException {
        if (dossier == null) {
            String chemin = System.getProperty("upload.dir");
            if (chemin == null || chemin.isBlank()) {
                chemin = lireDbProperties();
            }
            if (chemin == null || chemin.isBlank()) {
                chemin = Paths.get(System.getProperty("user.home"), "car-rental-uploads").toString();
            }
            dossier = Paths.get(chemin).toAbsolutePath().normalize();
        }
        Files.createDirectories(dossier);
        return dossier;
    }

    private static String lireDbProperties() {
        try (InputStream in = PhotoStockage.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                return null;
            }
            Properties p = new Properties();
            p.load(in);
            return p.getProperty("upload.dir");
        } catch (IOException e) {
            return null;
        }
    }

    /** Vérifie la photo envoyée. @return un message d'erreur pour l'utilisateur, ou null si elle est acceptée. */
    public static String verifier(File fichier, String nomOriginal) {
        if (fichier == null || !fichier.isFile() || fichier.length() == 0) {
            return "Le fichier est vide.";
        }
        if (fichier.length() > TAILLE_MAX) {
            return "La photo dépasse 2 Mo.";
        }
        if (extensionSelonContenu(fichier) == null) {
            return MSG_FORMAT;
        }
        return null;
    }

    /** Copie la photo dans le dossier de stockage. @return le nom généré, à mettre dans vehicule.photo. */
    public static String enregistrer(File fichier) throws IOException {
        String extension = extensionSelonContenu(fichier);
        if (extension == null) {
            throw new IOException(MSG_FORMAT);
        }
        String nom = UUID.randomUUID() + "." + extension;
        Files.copy(fichier.toPath(), dossier().resolve(nom), StandardCopyOption.REPLACE_EXISTING);
        return nom;
    }

    /** Supprime une photo (sans erreur si elle n'existe pas ou si le nom est invalide). */
    public static void supprimer(String nom) {
        try {
            Path p = resoudre(nom);
            if (p != null) {
                Files.deleteIfExists(p);
            }
        } catch (IOException e) {
            // une photo orpheline n'est pas grave : on ne bloque pas l'utilisateur
        }
    }

    /** Chemin d'une photo enregistrée, ou null si le nom est invalide ou le fichier absent. */
    public static Path resoudre(String nom) throws IOException {
        if (nom == null || !NOM_VALIDE.matcher(nom).matches()) {
            return null;
        }
        Path base = dossier();
        Path p = base.resolve(nom).normalize();
        if (!p.startsWith(base) || !Files.isRegularFile(p)) {
            return null;
        }
        return p;
    }

    public static String contentType(String nom) {
        return (nom != null && nom.endsWith(".png")) ? "image/png" : "image/jpeg";
    }

    /** "jpg" ou "png" d'après les premiers octets du fichier, null pour tout autre contenu. */
    private static String extensionSelonContenu(File fichier) {
        byte[] debut = new byte[8];
        int lus;
        try (InputStream in = Files.newInputStream(fichier.toPath())) {
            lus = in.readNBytes(debut, 0, debut.length);
        } catch (IOException e) {
            return null;
        }
        if (lus >= 3 && (debut[0] & 0xFF) == 0xFF && (debut[1] & 0xFF) == 0xD8 && (debut[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (lus >= 8 && (debut[0] & 0xFF) == 0x89 && debut[1] == 'P' && debut[2] == 'N' && debut[3] == 'G'
                && debut[4] == 0x0D && debut[5] == 0x0A && debut[6] == 0x1A && debut[7] == 0x0A) {
            return "png";
        }
        return null;
    }
}
