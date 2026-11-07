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
        String email = utilisateur.getEmail().trim().toLowerCase();
        if (utilisateurDao.findByEmail(email) != null) {
            throw new MetierException("Un compte existe déjà avec cet e-mail.");
        }
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(BCrypt.hashpw(motDePasseClair, BCrypt.gensalt()));
        utilisateurDao.save(utilisateur);
        return utilisateur;
    }
}
