package ma.uir.awd.web.action.agent;

import java.util.List;
import java.util.Map;
import org.apache.struts2.action.SessionAware;
import com.opensymphony.xwork2.ActionSupport;
import ma.uir.awd.metier.ILocationMetier;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.RisqueRetardMetierImpl;
import ma.uir.awd.model.PredictionRisque;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.metier.ReservationMetierImpl;
import ma.uir.awd.metier.LocationMetierImpl;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.dao.HibernateUtil;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.web.interceptor.AuthInterceptor;

public class LocationAction extends ActionSupport implements SessionAware {
    private final ILocationMetier locationMetier = new LocationMetierImpl();
    private final IReservationMetier reservationMetier = new ReservationMetierImpl();
    private final IRisqueRetardMetier risqueMetier = new RisqueRetardMetierImpl();
    private Map<String, Object> session;
    private Long idReservation;
    private Long idLocation;
    private int kmDepart;
    private int carburantDepart;
    private int kmRetour;
    private int carburantRetour;
    private List<Reservation> reservations;
    private List<Location> locations;
    /** Risque de retard prédit pour chaque réservation à prendre en charge (clé = id de réservation). */
    private Map<Long, PredictionRisque> predictions;

    public String index() {
        chargerListes();
        return SUCCESS;
    }

    private void chargerListes() {
        Utilisateur utilisateur = moi();
        reservations = reservationMetier.listerToutes();
        locations = utilisateur.getRole() == Role.ADMIN ? locationMetier.listerToutes()
                : locationMetier.listerPourAgent(utilisateur.getId());
        List<Reservation> aPrendreEnCharge = new java.util.ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getStatut() == StatutReservation.CONFIRMEE) aPrendreEnCharge.add(r);
        }
        predictions = risqueMetier.predire(aPrendreEnCharge);
    }

    public String depart() {
        try {
            Location l = locationMetier.demarrer(idReservation, moi().getId(), kmDepart, carburantDepart);
            addActionMessage("Départ enregistré. Contrat de location n°" + l.getId() + ".");
        } catch (MetierException e) { annulerTransaction(); addActionError(e.getMessage()); }
        chargerListes();
        return SUCCESS;
    }

    public String retour() {
        try {
            Location l = locationMetier.enregistrerRetour(idLocation, moi().getId(), moi().getRole() == Role.ADMIN, kmRetour, carburantRetour);
            addActionMessage("Retour enregistré et facture générée pour la location n°" + l.getId() + ".");
        } catch (MetierException e) { annulerTransaction(); addActionError(e.getMessage()); }
        chargerListes();
        return SUCCESS;
    }

    private void annulerTransaction() {
        // Annule les écritures déjà faites, puis ouvre une transaction neuve pour
        // que le rechargement des listes et le rendu de la JSP puissent encore lire la base.
        org.hibernate.SessionFactory sf = HibernateUtil.getSessionFactory();
        org.hibernate.Transaction tx = sf.getCurrentSession().getTransaction();
        if (tx.isActive()) tx.rollback();
        sf.getCurrentSession().beginTransaction();
    }

    public java.time.LocalDate getAujourdhui() { return java.time.LocalDate.now(); }

    private Utilisateur moi() { return (Utilisateur) session.get(AuthInterceptor.SESSION_UTILISATEUR); }
    @Override public void withSession(Map<String, Object> session) { this.session = session; }
    public Long getIdReservation() { return idReservation; }
    public void setIdReservation(Long idReservation) { this.idReservation = idReservation; }
    public Long getIdLocation() { return idLocation; }
    public void setIdLocation(Long idLocation) { this.idLocation = idLocation; }
    public int getKmDepart() { return kmDepart; }
    public void setKmDepart(int kmDepart) { this.kmDepart = kmDepart; }
    public int getCarburantDepart() { return carburantDepart; }
    public void setCarburantDepart(int carburantDepart) { this.carburantDepart = carburantDepart; }
    public int getKmRetour() { return kmRetour; }
    public void setKmRetour(int kmRetour) { this.kmRetour = kmRetour; }
    public int getCarburantRetour() { return carburantRetour; }
    public void setCarburantRetour(int carburantRetour) { this.carburantRetour = carburantRetour; }
    // Chargement à la demande : aussi quand Struts renvoie "input" (saisie non numérique) sans exécuter l'action.
    public List<Reservation> getReservations() { if (reservations == null) chargerListes(); return reservations; }
    public Map<Long, PredictionRisque> getPredictions() { if (predictions == null) chargerListes(); return predictions; }
    public List<Location> getLocations() { if (locations == null) chargerListes(); return locations; }
}
