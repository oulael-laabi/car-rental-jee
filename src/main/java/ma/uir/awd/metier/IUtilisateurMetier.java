package ma.uir.awd.metier;

import java.util.List;

import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;

public interface IUtilisateurMetier {

    /**
     * Vérifie l'e-mail et le mot de passe (BCrypt).
     * @return l'utilisateur, ou null si les identifiants sont faux ou le compte désactivé
     */
    Utilisateur authentifier(String email, String motDePasseClair);

    /** Crée un compte : le mot de passe est haché avant l'enregistrement. */
    Utilisateur inscrire(Utilisateur utilisateur, String motDePasseClair);

    // ---------- Administration des comptes (administrateur) ----------

    /** Utilisateurs d'un rôle ; role null = tous. */
    List<Utilisateur> lister(Role role);

    Utilisateur trouver(Long id);

    /**
     * Crée (id null) ou modifie un compte de n'importe quel rôle.
     * Création : mot de passe obligatoire (8 caractères minimum).
     * Modification : mot de passe vide = le mot de passe actuel est conservé.
     * Clients : date de naissance et date du permis obligatoires (utilisées par le modèle ML).
     * Le dernier administrateur actif ne peut pas perdre le rôle ADMIN.
     */
    Utilisateur enregistrer(Utilisateur utilisateur, String motDePasseClair);

    /**
     * Active ou désactive un compte. Pas de suppression physique : réservations, locations
     * et factures font référence à l'utilisateur et doivent rester dans l'historique.
     * Un administrateur ne peut pas se désactiver lui-même ni désactiver le dernier administrateur.
     */
    void changerActif(Long id, boolean actif, Long idAdministrateurConnecte);
}
