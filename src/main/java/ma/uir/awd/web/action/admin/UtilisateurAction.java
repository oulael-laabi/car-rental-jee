package ma.uir.awd.web.action.admin;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import org.apache.struts2.action.SessionAware;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IUtilisateurMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.UtilisateurMetierImpl;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.web.interceptor.AuthInterceptor;

/** CRUD des utilisateurs (administrateur) : comptes admin, agent et client. */
public class UtilisateurAction extends ActionSupport implements SessionAware {

    private final IUtilisateurMetier utilisateurMetier = new UtilisateurMetierImpl();
    private Map<String, Object> session;

    private List<Utilisateur> utilisateurs;
    /** Filtre de la liste : ADMIN, AGENT, CLIENT ou vide (tous). */
    private String filtreRole;

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String role;
    private String telephone;
    private String dateNaissance;
    private String datePermis;
    private String motDePasse;
    private boolean actif = true;

    public String list() {
        utilisateurs = utilisateurMetier.lister(roleOuNull(filtreRole));
        return SUCCESS;
    }

    public String edit() {
        if (id != null) {
            Utilisateur u = utilisateurMetier.trouver(id);
            if (u == null) {
                addActionError("Utilisateur introuvable.");
                list();
                return ERROR;
            }
            nom = u.getNom();
            prenom = u.getPrenom();
            email = u.getEmail();
            role = u.getRole().name();
            telephone = u.getTelephone();
            dateNaissance = u.getDateNaissance() == null ? null : u.getDateNaissance().toString();
            datePermis = u.getDatePermis() == null ? null : u.getDatePermis().toString();
            actif = u.isActif();
        } else {
            role = Role.CLIENT.name();
        }
        return INPUT;
    }

    /** Validation serveur des champs saisis (les règles métier sont dans UtilisateurMetierImpl). */
    public void validateSave() {
        if (vide(nom)) addFieldError("nom", "Le nom est obligatoire.");
        if (vide(prenom)) addFieldError("prenom", "Le prénom est obligatoire.");
        if (vide(email)) {
            addFieldError("email", "L'adresse e-mail est obligatoire.");
        } else if (!email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            addFieldError("email", "Veuillez saisir une adresse e-mail valide.");
        }
        if (roleOuNull(role) == null) addFieldError("role", "Choisissez un rôle.");
        if (id == null && (motDePasse == null || motDePasse.length() < 8)) {
            addFieldError("motDePasse", "Le mot de passe doit contenir au moins 8 caractères.");
        } else if (motDePasse != null && !motDePasse.isEmpty() && motDePasse.length() < 8) {
            addFieldError("motDePasse", "8 caractères minimum (laisser vide pour ne pas le changer).");
        }
        verifierDate("dateNaissance", dateNaissance);
        verifierDate("datePermis", datePermis);
        if (roleOuNull(role) == Role.CLIENT) {
            if (vide(dateNaissance)) addFieldError("dateNaissance", "Obligatoire pour un client.");
            if (vide(datePermis)) addFieldError("datePermis", "Obligatoire pour un client.");
        }
    }

    public String save() {
        Utilisateur saisie = new Utilisateur();
        saisie.setId(id);
        saisie.setNom(nom);
        saisie.setPrenom(prenom);
        saisie.setEmail(email);
        saisie.setRole(roleOuNull(role));
        saisie.setTelephone(telephone);
        saisie.setDateNaissance(vide(dateNaissance) ? null : LocalDate.parse(dateNaissance));
        saisie.setDatePermis(vide(datePermis) ? null : LocalDate.parse(datePermis));
        try {
            utilisateurMetier.enregistrer(saisie, motDePasse);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return INPUT;
        }
        return SUCCESS;
    }

    public String activer() {
        return changerActif(true);
    }

    public String desactiver() {
        return changerActif(false);
    }

    private String changerActif(boolean valeur) {
        try {
            utilisateurMetier.changerActif(id, valeur, moi().getId());
        } catch (MetierException e) {
            addActionError(e.getMessage());
            utilisateurs = utilisateurMetier.lister(roleOuNull(filtreRole));
            return ERROR;
        }
        return SUCCESS;
    }

    private void verifierDate(String champ, String valeur) {
        if (vide(valeur)) return;
        try {
            LocalDate.parse(valeur);
        } catch (DateTimeParseException e) {
            addFieldError(champ, "Date invalide.");
        }
    }

    private static Role roleOuNull(String valeur) {
        if (vide(valeur)) return null;
        try {
            return Role.valueOf(valeur);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }

    private Utilisateur moi() {
        return (Utilisateur) session.get(AuthInterceptor.SESSION_UTILISATEUR);
    }

    @Override public void withSession(Map<String, Object> session) { this.session = session; }

    public Role[] getRoles() { return Role.values(); }
    public List<Utilisateur> getUtilisateurs() { return utilisateurs; }
    public String getFiltreRole() { return filtreRole; }
    public void setFiltreRole(String filtreRole) { this.filtreRole = filtreRole; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(String dateNaissance) { this.dateNaissance = dateNaissance; }
    public String getDatePermis() { return datePermis; }
    public void setDatePermis(String datePermis) { this.datePermis = datePermis; }
    public String getMotDePasse() { return null; } // jamais renvoyé à la vue
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public boolean isActif() { return actif; }
}
