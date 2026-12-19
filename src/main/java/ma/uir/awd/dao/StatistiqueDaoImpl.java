package ma.uir.awd.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.Session;

public class StatistiqueDaoImpl implements IStatistiqueDao {

    /** Chiffre d'affaires HT = location + équipements + pénalités (la TVA est reversée à l'État). */
    private static final String HT = "sum(f.montantHt + f.penalites)";

    private Session session() {
        return HibernateUtil.getSessionFactory().getCurrentSession();
    }

    @Override
    public List<Object[]> chiffreAffairesParMois(LocalDateTime depuis) {
        return session().createQuery(
                "select year(f.dateEmission), month(f.dateEmission), count(f), " + HT + ", sum(f.total) "
                + "from Facture f where f.dateEmission >= :depuis "
                + "group by year(f.dateEmission), month(f.dateEmission) "
                + "order by year(f.dateEmission), month(f.dateEmission)", Object[].class)
            .setParameter("depuis", depuis)
            .getResultList();
    }

    @Override
    public List<Object[]> chiffreAffairesParCategorie(LocalDateTime depuis) {
        return session().createQuery(
                "select c.libelle, count(f), " + HT + ", sum(f.total) "
                + "from Facture f join f.location l join l.reservation r join r.vehicule v join v.categorie c "
                + "where f.dateEmission >= :depuis "
                + "group by c.id, c.libelle order by " + HT + " desc", Object[].class)
            .setParameter("depuis", depuis)
            .getResultList();
    }

    @Override
    public long countLocationsEnCours() {
        return session().createQuery(
                "select count(l) from Location l where l.dateRetourReelle is null", Long.class)
            .uniqueResult();
    }

    @Override
    public long countLocationsEnRetard(LocalDate aujourdhui) {
        return session().createQuery(
                "select count(l) from Location l where l.dateRetourReelle is null and l.dateRetourPrevue < :auj", Long.class)
            .setParameter("auj", aujourdhui)
            .uniqueResult();
    }
}
