package ma.uir.awd.web.action.client;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.struts2.action.SessionAware;
import com.opensymphony.xwork2.ActionSupport;
import ma.uir.awd.metier.EquipementMetierImpl;
import ma.uir.awd.metier.IEquipementMetier;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.dao.HibernateUtil;
import ma.uir.awd.metier.ReservationMetierImpl;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.web.interceptor.AuthInterceptor;

public class ReservationAction extends ActionSupport implements SessionAware {
    private final IReservationMetier reservationMetier = new ReservationMetierImpl();
    private final IEquipementMetier equipementMetier = new EquipementMetierImpl();
    private Map<String, Object> session;
    private Long idVehicule;
    private Long idReservation;
    private String debut;
    private String fin;
    private List<Long> idsEquipements = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private List<Equipement> equipements = new ArrayList<>();

    public String list() {
        Utilisateur moi = utilisateurConnecte();
        reservations = reservationMetier.listerPourClient(moi.getId());
        return SUCCESS;
    }

    public String reserver() {
        try {
            if (debut == null || fin == null || debut.isBlank() || fin.isBlank()) {
                throw new MetierException("Choisissez une date de début et une date de retour dans le catalogue.");
            }
            LocalDate d = LocalDate.parse(debut);
            LocalDate f = LocalDate.parse(fin);
            Reservation r = reservationMetier.reserver(utilisateurConnecte().getId(), idVehicule, d, f, idsEquipements);
            addActionMessage("Réservation n°" + r.getId() + " enregistrée avec succès.");
            reservations = reservationMetier.listerPourClient(utilisateurConnecte().getId());
            return SUCCESS;
        } catch (MetierException | java.time.format.DateTimeParseException e) {
            annulerTransaction();
            addActionError(e instanceof MetierException ? e.getMessage() : "Les dates de réservation sont invalides.");
            equipements = equipementMetier.lister();
            reservations = reservationMetier.listerPourClient(utilisateurConnecte().getId());
            return INPUT;
        }
    }

    public String annuler() {
        try {
            reservationMetier.annuler(idReservation, utilisateurConnecte().getId());
            addActionMessage("La réservation a été annulée.");
        } catch (MetierException e) {
            annulerTransaction();
            addActionError(e.getMessage());
        }
        reservations = reservationMetier.listerPourClient(utilisateurConnecte().getId());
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

    private Utilisateur utilisateurConnecte() {
        return (Utilisateur) session.get(AuthInterceptor.SESSION_UTILISATEUR);
    }
    @Override public void withSession(Map<String, Object> session) { this.session = session; }
    public Long getIdVehicule() { return idVehicule; }
    public void setIdVehicule(Long idVehicule) { this.idVehicule = idVehicule; }
    public Long getIdReservation() { return idReservation; }
    public void setIdReservation(Long idReservation) { this.idReservation = idReservation; }
    public String getDebut() { return debut; }
    public void setDebut(String debut) { this.debut = debut; }
    public String getFin() { return fin; }
    public void setFin(String fin) { this.fin = fin; }
    public List<Long> getIdsEquipements() { return idsEquipements; }
    public void setIdsEquipements(List<Long> idsEquipements) { this.idsEquipements = idsEquipements; }
    public List<Reservation> getReservations() { return reservations; }
    public List<Equipement> getEquipements() { return equipements; }
}
