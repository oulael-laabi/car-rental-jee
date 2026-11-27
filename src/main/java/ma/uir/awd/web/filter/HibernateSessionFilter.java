package ma.uir.awd.web.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.resource.transaction.spi.TransactionStatus;

import ma.uir.awd.dao.HibernateUtil;

/**
 * Une transaction Hibernate par requête HTTP ("session per request").
 * - Toutes les opérations d'une requête (ex. retour véhicule + facture) sont atomiques.
 * - Les associations LAZY restent chargeables pendant le rendu de la JSP.
 * Déclaré dans web.xml AVANT le filtre Struts.
 */
public class HibernateSessionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            chain.doFilter(request, response);
            // Une action peut avoir annulé puis rouvert la transaction : on termine la transaction courante.
            tx = sf.getCurrentSession().getTransaction();
            if (tx.getStatus() == TransactionStatus.MARKED_ROLLBACK) {
                tx.rollback();
            } else if (tx.getStatus() == TransactionStatus.ACTIVE) {
                tx.commit();
            }
        } catch (RuntimeException | IOException | ServletException e) {
            tx = sf.getCurrentSession().getTransaction();
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}
