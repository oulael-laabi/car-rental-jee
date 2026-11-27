package ma.uir.awd.web.action.auth;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IUtilisateurMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.UtilisateurMetierImpl;
import ma.uir.awd.model.Utilisateur;

/** Inscription publique : le rôle CLIENT est attribué exclusivement côté serveur. */
public class InscriptionAction extends ActionSupport {

    private final IUtilisateurMetier utilisateurMetier = new UtilisateurMetierImpl();

    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String motDePasse;
    private String confirmationMotDePasse;
    private String dateNaissance;
    private String datePermis;

    public String form() {
        return INPUT;
    }

    public void validateInscrire() {
        if (nom == null || nom.isBlank()) addFieldError("nom", "Le nom est obligatoire.");
        if (prenom == null || prenom.isBlank()) addFieldError("prenom", "Le prénom est obligatoire.");
        if (email == null || email.isBlank()) {
            addFieldError("email", "L'adresse e-mail est obligatoire.");
        } else if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            addFieldError("email", "Veuillez saisir une adresse e-mail valide.");
        }
        if (motDePasse == null || motDePasse.length() < 8) {
            addFieldError("motDePasse", "Le mot de passe doit contenir au moins 8 caractères.");
        }
        if (confirmationMotDePasse == null || !confirmationMotDePasse.equals(motDePasse)) {
            addFieldError("confirmationMotDePasse", "Les deux mots de passe ne correspondent pas.");
        }
        if (dateNaissance == null || dateNaissance.isBlank()) {
            addFieldError("dateNaissance", "La date de naissance est obligatoire.");
        }
        if (datePermis == null || datePermis.isBlank()) {
            addFieldError("datePermis", "La date du permis est obligatoire.");
        }
    }

    public String inscrire() {
        try {
            Utilisateur client = new Utilisateur();
            client.setNom(nom.trim());
            client.setPrenom(prenom.trim());
            client.setEmail(email);
            client.setTelephone(telephone == null || telephone.isBlank() ? null : telephone.trim());
            client.setDateNaissance(LocalDate.parse(dateNaissance));
            client.setDatePermis(LocalDate.parse(datePermis));

            utilisateurMetier.inscrire(client, motDePasse);
            addActionMessage("Votre compte client a été créé. Vous pouvez maintenant vous connecter.");
            return SUCCESS;
        } catch (DateTimeParseException e) {
            addActionError("Veuillez saisir des dates valides.");
            return INPUT;
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return INPUT;
        }
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getConfirmationMotDePasse() { return confirmationMotDePasse; }
    public void setConfirmationMotDePasse(String confirmationMotDePasse) { this.confirmationMotDePasse = confirmationMotDePasse; }
    public String getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(String dateNaissance) { this.dateNaissance = dateNaissance; }
    public String getDatePermis() { return datePermis; }
    public void setDatePermis(String datePermis) { this.datePermis = datePermis; }
}
