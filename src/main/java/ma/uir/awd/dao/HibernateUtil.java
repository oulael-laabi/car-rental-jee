package ma.uir.awd.dao;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Fournit l'unique SessionFactory de l'application.
 * La configuration vient de hibernate.cfg.xml, les identifiants MySQL de db.properties.
 */
public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = build();

    private HibernateUtil() {
    }

    private static SessionFactory build() {
        Properties db = new Properties();
        try (InputStream in = HibernateUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "db.properties introuvable : copiez db.properties.example en db.properties "
                                + "dans src/main/resources et renseignez vos identifiants MySQL.");
            }
            db.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de db.properties impossible", e);
        }

        return new Configuration()
                .configure() // hibernate.cfg.xml
                .setProperty("hibernate.connection.url", db.getProperty("db.url"))
                .setProperty("hibernate.connection.username", db.getProperty("db.user"))
                .setProperty("hibernate.connection.password", db.getProperty("db.password", ""))
                .buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }
}
