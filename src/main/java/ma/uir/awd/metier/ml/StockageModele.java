package ma.uir.awd.metier.ml;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/**
 * Sauvegarde et rechargement du modèle, HORS de l'application (comme les photos) :
 * deploy.bat supprime le dossier de l'application à chaque déploiement.
 * Dossier, par ordre de priorité : propriété système -Dml.dir, clé ml.dir de db.properties,
 * sinon ~/car-rental-ml.
 */
public final class StockageModele {

    public static final String NOM_FICHIER = "risque-retard.model";

    private StockageModele() {
    }

    public static Path fichier() throws IOException {
        String chemin = System.getProperty("ml.dir");
        if (chemin == null || chemin.isBlank()) chemin = lireDbProperties();
        if (chemin == null || chemin.isBlank()) {
            chemin = Paths.get(System.getProperty("user.home"), "car-rental-ml").toString();
        }
        Path dossier = Paths.get(chemin).toAbsolutePath().normalize();
        Files.createDirectories(dossier);
        return dossier.resolve(NOM_FICHIER);
    }

    /** Écrit d'abord un fichier temporaire puis le renomme : un modèle à moitié écrit n'est jamais lu. */
    public static Path enregistrer(ModeleRisqueRetard modele) throws IOException {
        Path cible = fichier();
        Path tmp = cible.resolveSibling(NOM_FICHIER + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(tmp))) {
            out.writeObject(modele);
        }
        Files.move(tmp, cible, StandardCopyOption.REPLACE_EXISTING);
        return cible;
    }

    /** @return le modèle enregistré, ou null s'il n'existe pas encore ou est illisible (version incompatible). */
    public static ModeleRisqueRetard charger() {
        try {
            Path f = fichier();
            if (!Files.isRegularFile(f)) return null;
            try (ObjectInputStream in = new ChargeurClasses(Files.newInputStream(f))) {
                return (ModeleRisqueRetard) in.readObject();
            }
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            return null;
        }
    }

    private static String lireDbProperties() {
        try (InputStream in = StockageModele.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) return null;
            Properties p = new Properties();
            p.load(in);
            return p.getProperty("ml.dir");
        } catch (IOException e) {
            return null;
        }
    }

    /** Sous Tomcat, les classes du modèle (Weka, ce projet) sont dans le chargeur de l'application web. */
    private static final class ChargeurClasses extends ObjectInputStream {
        ChargeurClasses(InputStream in) throws IOException {
            super(in);
        }

        @Override
        protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
            try {
                return Class.forName(desc.getName(), false, StockageModele.class.getClassLoader());
            } catch (ClassNotFoundException e) {
                return super.resolveClass(desc);
            }
        }
    }
}
