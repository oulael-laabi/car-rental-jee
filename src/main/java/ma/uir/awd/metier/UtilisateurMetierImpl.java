package ma.uir.awd.metier;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.mindrot.jbcrypt.BCrypt;

import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;

public class UtilisateurMetierImpl implements IUtilisateurMetier {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final int MOT_DE_PASSE_MIN = 8;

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
        verifierIdentite(utilisateur);
        verifierMotDePasse(motDePasseClair);
        verifierDatesConducteur(utilisateur);

        String email = normaliserEmail(utilisateur.getEmail());
        if (utilisateurDao.findByEmail(email) != null) {
            throw new MetierException("Un compte existe déjà avec cet e-mail.");
        }

        // Le rôle est fixé côté serveur : un visiteur ne peut jamais s'inscrire ADMIN ou AGENT.
        utilisateur.setEmail(email);
        utilisateur.setRole(Role.CLIENT);
        utilisateur.setActif(true);
        utilisateur.setMotDePasse(BCrypt.hashpw(motDePasseClair, BCrypt.gensalt()));
        utilisateurDao.save(utilisateur);
        return utilisateur;
    }

    @Override
    public List<Utilisateur> lister(Role role) {
        return utilisateurDao.findByRole(role);
    }

    @Override
    public Utilisateur trouver(Long id) {
        return id == null ? null : utilisateurDao.findById(id);
    }

    @Override
    public Utilisateur enregistrer(Utilisateur saisie, String motDePasseClair) {
        if (saisie == null) {
            throw new MetierException("Les informations du compte sont obligatoires.");
        }
        verifierIdentite(saisie);
        if (saisie.getRole() == null) {
            throw new MetierException("Le rôle est obligatoire.");
        }
        if (saisie.getRole() == Role.CLIENT) {
            verifierDatesConducteur(saisie);
        }
        boolean nouveau = saisie.getId() == null;
        boolean changerMotDePasse = motDePasseClair != null && !motDePasseClair.isEmpty();
        if (nouveau || changerMotDePasse) {
            verifierMotDePasse(motDePasseClair);
        }

        String email = normaliserEmail(saisie.getEmail());
        Utilisateur memeEmail = utilisateurDao.findByEmail(email);
        if (memeEmail != null && !memeEmail.getId().equals(saisie.getId())) {
            throw new MetierException("Un compte existe déjà avec l'e-mail " + email + ".");
        }

        Utilisateur cible;
        if (nouveau) {
            cible = new Utilisateur();
            cible.setActif(true);
        } else {
            cible = utilisateurDao.findById(saisie.getId());
            if (cible == null) {
                throw new MetierException("Utilisateur introuvable.");
            }
            if (cible.getRole() == Role.ADMIN && saisie.getRole() != Role.ADMIN && cible.isActif()
                    && utilisateurDao.countActifsParRole(Role.ADMIN) <= 1) {
                throw new MetierException("Impossible de retirer le rôle administrateur au dernier administrateur actif.");
            }
        }

        // Toutes les règles sont vérifiées : on peut maintenant modifier l'entité.
        cible.setNom(saisie.getNom().trim());
        cible.setPrenom(saisie.getPrenom().trim());
        cible.setEmail(email);
        cible.setRole(saisie.getRole());
        cible.setTelephone(vide(saisie.getTelephone()) ? null : saisie.getTelephone().trim());
        cible.setDateNaissance(saisie.getDateNaissance());
        cible.setDatePermis(saisie.getDatePermis());
        if (nouveau || changerMotDePasse) {
            cible.setMotDePasse(BCrypt.hashpw(motDePasseClair, BCrypt.gensalt()));
        }
        if (nouveau) {
            utilisateurDao.save(cible);
        }
        return cible;
    }

    @Override
    public void changerActif(Long id, boolean actif, Long idAdministrateurConnecte) {
        Utilisateur u = trouver(id);
        if (u == null) {
            throw new MetierException("Utilisateur introuvable.");
        }
        if (!actif) {
            if (u.getId().equals(idAdministrateurConnecte)) {
                throw new MetierException("Vous ne pouvez pas désactiver votre propre compte.");
            }
            if (u.getRole() == Role.ADMIN && u.isActif() && utilisateurDao.countActifsParRole(Role.ADMIN) <= 1) {
                throw new MetierException("Impossible de désactiver le dernier administrateur actif.");
            }
        }
        u.setActif(actif);
    }

    // ---------- Règles communes ----------

    private static void verifierIdentite(Utilisateur u) {
        if (vide(u.getNom()) || vide(u.getPrenom())) {
            throw new MetierException("Le nom et le prénom sont obligatoires.");
        }
        if (u.getNom().trim().length() > 100 || u.getPrenom().trim().length() > 100) {
            throw new MetierException("Le nom et le prénom font 100 caractères maximum.");
        }
        if (vide(u.getEmail())) {
            throw new MetierException("L'adresse e-mail est obligatoire.");
        }
        String email = u.getEmail().trim();
        if (email.length() > 190 || !EMAIL.matcher(email).matches()) {
            throw new MetierException("L'adresse e-mail n'est pas valide.");
        }
        if (u.getTelephone() != null && u.getTelephone().trim().length() > 30) {
            throw new MetierException("Le téléphone fait 30 caractères maximum.");
        }
    }

    private static void verifierMotDePasse(String motDePasseClair) {
        if (motDePasseClair == null || motDePasseClair.length() < MOT_DE_PASSE_MIN) {
            throw new MetierException("Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères.");
        }
    }

    /** Règles du conducteur : majeur, permis obtenu après la naissance et pas dans le futur. */
    private static void verifierDatesConducteur(Utilisateur u) {
        if (u.getDateNaissance() == null || u.getDatePermis() == null) {
            throw new MetierException("La date de naissance et la date du permis sont obligatoires.");
        }
        LocalDate aujourdHui = LocalDate.now();
        if (u.getDateNaissance().isAfter(aujourdHui.minusYears(18))) {
            throw new MetierException("Un client doit être âgé d'au moins 18 ans.");
        }
        if (u.getDatePermis().isAfter(aujourdHui)) {
            throw new MetierException("La date du permis ne peut pas être dans le futur.");
        }
        if (u.getDatePermis().isBefore(u.getDateNaissance())) {
            throw new MetierException("La date du permis doit être postérieure à la date de naissance.");
        }
    }

    private static String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }
}
