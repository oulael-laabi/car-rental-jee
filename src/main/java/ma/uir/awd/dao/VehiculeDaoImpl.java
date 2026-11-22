package ma.uir.awd.dao;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.query.Query;

import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

public class VehiculeDaoImpl extends GenericDaoImpl<Vehicule> implements IVehiculeDao {

    /**
     * Réservations non annulées qui chevauchent [:debut, :fin] (jours inclus aux deux bouts).
     * Fin d'occupation : date_fin prévue ; prolongée jusqu'au retour réel si la location s'est terminée en retard ;
     * si la location est encore en cours, au moins jusqu'à :aujourdhui (le véhicule n'est pas encore revenu).
     * SQL natif tant que l'entité Reservation n'est pas mappée (bloc B) : à remplacer ensuite par du HQL.
     */
    private static final String SQL_OCCUPES =
            "SELECT DISTINCT r.id_vehicule FROM reservation r "
            + "LEFT JOIN location l ON l.id_reservation = r.id "
            + "WHERE r.statut <> 'ANNULEE' AND r.date_debut <= :fin "
            + "AND CASE WHEN l.id IS NULL THEN r.date_fin "
            + "         WHEN l.date_retour_reelle IS NULL THEN GREATEST(r.date_fin, :aujourdhui) "
            + "         ELSE GREATEST(r.date_fin, DATE(l.date_retour_reelle)) END >= :debut";

    public VehiculeDaoImpl() {
        super(Vehicule.class);
    }

    @Override
    public List<Vehicule> findActifs() {
        // join fetch : la catégorie est chargée avec le véhicule (évite une requête par ligne de la liste)
        return session()
                .createQuery("select v from Vehicule v join fetch v.categorie "
                        + "where v.actif = true order by v.marque, v.modele, v.id", Vehicule.class)
                .getResultList();
    }

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        return session()
                .createQuery("from Vehicule v where v.immatriculation = :immat", Vehicule.class)
                .setParameter("immat", immatriculation)
                .uniqueResult();
    }

    @Override
    public List<Vehicule> rechercher(CritereRecherche c, Collection<Long> idsExclus) {
        // La requête est assemblée à partir de morceaux FIXES ; les valeurs saisies passent toutes par setParameter.
        StringBuilder hql = new StringBuilder(
                "select v from Vehicule v join fetch v.categorie c where v.actif = true and v.statut <> :maintenance");
        if (c.getCategorieId() != null) {
            hql.append(" and c.id = :categorie");
        }
        if (c.getCarburant() != null) {
            hql.append(" and v.carburant = :carburant");
        }
        if (c.getBoite() != null) {
            hql.append(" and v.boite = :boite");
        }
        if (c.getPrixMin() != null) {
            hql.append(" and v.tarifJournalier >= :prixMin");
        }
        if (c.getPrixMax() != null) {
            hql.append(" and v.tarifJournalier <= :prixMax");
        }
        boolean exclure = idsExclus != null && !idsExclus.isEmpty();
        if (exclure) {
            hql.append(" and v.id not in (:exclus)");
        }
        hql.append(" order by v.tarifJournalier, v.marque, v.modele, v.id");

        Query<Vehicule> q = session().createQuery(hql.toString(), Vehicule.class)
                .setParameter("maintenance", StatutVehicule.MAINTENANCE);
        if (c.getCategorieId() != null) {
            q.setParameter("categorie", c.getCategorieId());
        }
        if (c.getCarburant() != null) {
            q.setParameter("carburant", c.getCarburant());
        }
        if (c.getBoite() != null) {
            q.setParameter("boite", c.getBoite());
        }
        if (c.getPrixMin() != null) {
            q.setParameter("prixMin", c.getPrixMin());
        }
        if (c.getPrixMax() != null) {
            q.setParameter("prixMax", c.getPrixMax());
        }
        if (exclure) {
            q.setParameterList("exclus", idsExclus);
        }
        return q.getResultList();
    }

    @Override
    public Set<Long> findIdsOccupes(LocalDate debut, LocalDate fin, LocalDate aujourdhui) {
        @SuppressWarnings("unchecked")
        List<Number> ids = session().createNativeQuery(SQL_OCCUPES)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .setParameter("aujourdhui", aujourdhui)
                .getResultList();
        Set<Long> resultat = new HashSet<>();
        for (Number n : ids) {
            resultat.add(n.longValue());
        }
        return resultat;
    }

    @Override
    public boolean estOccupe(Long idVehicule, LocalDate debut, LocalDate fin, LocalDate aujourdhui) {
        return !session().createNativeQuery(SQL_OCCUPES + " AND r.id_vehicule = :idVehicule")
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .setParameter("aujourdhui", aujourdhui)
                .setParameter("idVehicule", idVehicule)
                .getResultList().isEmpty();
    }
}
