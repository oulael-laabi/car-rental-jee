package ma.uir.awd.metier;

import ma.uir.awd.model.Utilisateur;

public interface IUtilisateurMetier {

    /**
     * Vérifie l'e-mail et le mot de passe (BCrypt).
     * @return l'utilisateur, ou null si les identifiants sont faux ou le compte désactivé
     */
    Utilisateur authentifier(String email, String motDePasseClair);

    /** Crée un compte : le mot de passe est haché avant l'enregistrement. */
    Utilisateur inscrire(Utilisateur utilisateur, String motDePasseClair);
}
