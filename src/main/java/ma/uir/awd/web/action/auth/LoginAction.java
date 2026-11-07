package ma.uir.awd.web.action.auth;

import java.util.Map;

import org.apache.struts2.action.SessionAware;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IUtilisateurMetier;
import ma.uir.awd.metier.UtilisateurMetierImpl;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.web.interceptor.AuthInterceptor;

public class LoginAction extends ActionSupport implements SessionAware {

    private final IUtilisateurMetier utilisateurMetier = new UtilisateurMetierImpl();

    private Map<String, Object> session;
    private String email;
    private String motDePasse;

    /** Affiche le formulaire. */
    public String form() {
        return INPUT;
    }

    /** Validation serveur, appelée par Struts avant login() uniquement. */
    public void validateLogin() {
        if (email == null || email.isBlank()) {
            addFieldError("email", "L'e-mail est obligatoire.");
        }
        if (motDePasse == null || motDePasse.isEmpty()) {
            addFieldError("motDePasse", "Le mot de passe est obligatoire.");
        }
    }

    public String login() {
        Utilisateur u = utilisateurMetier.authentifier(email, motDePasse);
        if (u == null) {
            addActionError("E-mail ou mot de passe incorrect.");
            return INPUT;
        }
        session.put(AuthInterceptor.SESSION_UTILISATEUR, u);
        return u.getRole().name(); // résultat ADMIN, AGENT ou CLIENT -> page d'accueil du rôle
    }

    public String logout() {
        if (session instanceof org.apache.struts2.dispatcher.SessionMap) {
            ((org.apache.struts2.dispatcher.SessionMap) session).invalidate();
        }
        return SUCCESS;
    }

    @Override
    public void withSession(Map<String, Object> session) {
        this.session = session;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
