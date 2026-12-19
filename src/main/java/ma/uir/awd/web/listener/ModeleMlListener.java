package ma.uir.awd.web.listener;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import ma.uir.awd.dao.HibernateUtil;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.RisqueRetardMetierImpl;

/**
 * Au démarrage de l'application, met le modèle ML en service en arrière-plan :
 * relit le fichier enregistré, ou l'entraîne une première fois sur une installation neuve.
 * Ainsi aucune étape manuelle n'est nécessaire après l'import de la base, et aucune requête
 * d'agent ne déclenche d'entraînement.
 */
public class ModeleMlListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evenement) {
        ServletContext contexte = evenement.getServletContext();
        Thread t = new Thread(() -> preparer(contexte), "preparation-modele-ml");
        t.setDaemon(true);
        t.start();
    }

    private static void preparer(ServletContext contexte) {
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Transaction tx = null;
        try {
            tx = sf.getCurrentSession().beginTransaction();
            IRisqueRetardMetier metier = new RisqueRetardMetierImpl();
            metier.preparerModele();
            tx.commit();
            contexte.log("Modèle ML de risque de retard prêt.");
        } catch (RuntimeException | LinkageError e) {
            if (tx != null && tx.isActive()) tx.rollback();
            // L'application fonctionne sans modèle : l'agent voit « indisponible », l'admin peut ré-entraîner.
            contexte.log("Modèle ML non disponible au démarrage : " + e, e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evenement) {
        // Rien à libérer : le fil de préparation est un démon.
    }
}
