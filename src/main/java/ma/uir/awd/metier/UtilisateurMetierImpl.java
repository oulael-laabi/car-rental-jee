package ma.uir.awd.metier;

import org.mindrot.jbcrypt.BCrypt;

import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.model.Utilisateur;

public class UtilisateurMetierImpl implements IUtilisateurMetier {

    private final IUtilisateurDao utilisateurDao;

    public UtilisateurMetierImpl() {
        this(new UtilisateurDaoImpl());
    }

    public UtilisateurMetierImpl(IUtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    @Override
    public Utilisateur authentifier(String email, String motDePasseClair) {
        Utilisateur u = utilisateurDao.findByEmail(email.trim().toLowerCase());
        if (u == null || !u.isActif() || !BCrypt.checkpw(motDePasseClair, u.getMotDePasse())) {
            return null;
        }
        return u;
    }

    @Override
    public Utilisateur inscrire(Utilisateur utilisateur, String motDePasseClair) {
        if (utilisateur == null) {
            throw new MetierException("Les informations du compte sont obligatoires.");
        }
        if (utilisateur.getNom() == null || utilisateur.getNom().isBlank()
                || utilisateur.getPrenom() == null || utilisateur.getPrenom().isBlank()) {
            throw new MetierException("Le nom et le prénom sont obligatoires.");
        }
        if (utilisateur.getEmail() == null || utilisateur.getEmail().isBlank()) {
            throw new MetierException("L'adresse e-mail est obligatoire.");
        }
        if (motDePasseClair == null || motDePasseClair.length() < 8) {
            throw new MetierException("Le mot de passe doit contenir au moins 8 caractères.");
        }
        if (utilisateur.getDateNaissance() == null || utilisateur.getDatePermis() == null) {
            throw new MetierException("La date de naissance et la date du permis sont obligatoires.");
        }

        java.time.LocalDate aujourdHui = java.time.LocalDate.now();
        if (utilisateur.getDateNaissance().isAfter(aujourdHui.minusYears(18))) {
            throw new MetierException("L'inscription est réservée aux personnes âgées d'au moins 18 ans.");
        }
        if (utilisateur.getDatePermis().isAfter(aujourdHui)) {
            throw new MetierException("La date du permis ne peut pas être dans le futur.");
        }
        if (utilisateur.getDatePermis().isBefore(utilisateur.getDateNaissance())) {
            throw new MetierException("La date du permis doit être postérieure à la date de naissance.");
        }

        String email = utilisateur.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (utilisateurDao.findByEmail(email) != null) {
            throw new MetierException("Un compte existe déjà avec cet e-mail.");
        }

        // Le rôle est fixé côté serveur : un visiteur ne peut jamais s'inscrire ADMIN ou AGENT.
        utilisateur.setEmail(email);
        utilisateur.setRole(ma.uir.awd.model.Role.CLIENT);
        utilisateur.setActif(true);
        utilisateur.setMotDePasse(BCrypt.hashpw(motDePasseClair, BCrypt.gensalt()));
        utilisateurDao.save(utilisateur);
        return utilisateur;
    }
}
