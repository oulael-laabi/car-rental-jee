package ma.uir.awd.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;

class UtilisateurMetierImplTest {

    private final FakeUtilisateurDao dao = new FakeUtilisateurDao();
    private final UtilisateurMetierImpl metier = new UtilisateurMetierImpl(dao);

    @Test
    void creeUnAgentAvecMotDePasseHache() {
        Utilisateur u = metier.enregistrer(saisie(null, "Agent@Car-Rental.ma", Role.AGENT), "Secret123!");
        assertEquals("agent@car-rental.ma", u.getEmail());
        assertNotEquals("Secret123!", u.getMotDePasse());
        assertTrue(BCrypt.checkpw("Secret123!", u.getMotDePasse()));
        assertTrue(u.isActif());
    }

    @Test
    void modificationSansMotDePasseGardeLAncien() {
        Utilisateur u = metier.enregistrer(saisie(null, "a@b.ma", Role.AGENT), "Secret123!");
        String hash = u.getMotDePasse();
        Utilisateur modif = saisie(u.getId(), "a@b.ma", Role.AGENT);
        modif.setNom("Nouveau");
        metier.enregistrer(modif, "");
        assertEquals(hash, dao.findById(u.getId()).getMotDePasse());
        assertEquals("Nouveau", dao.findById(u.getId()).getNom());
    }

    @Test
    void unClientSansDatesEstRefuse() {
        assertThrows(MetierException.class, () -> metier.enregistrer(saisie(null, "c@b.ma", Role.CLIENT), "Secret123!"));
    }

    @Test
    void emailDejaPrisEstRefuse() {
        metier.enregistrer(saisie(null, "a@b.ma", Role.AGENT), "Secret123!");
        assertThrows(MetierException.class, () -> metier.enregistrer(saisie(null, "A@B.ma", Role.AGENT), "Secret123!"));
    }

    @Test
    void protegeLeDernierAdministrateur() {
        Utilisateur admin = metier.enregistrer(saisie(null, "admin@b.ma", Role.ADMIN), "Secret123!");
        Utilisateur autre = metier.enregistrer(saisie(null, "agent@b.ma", Role.AGENT), "Secret123!");
        // Ne peut pas se désactiver lui-même
        assertThrows(MetierException.class, () -> metier.changerActif(admin.getId(), false, admin.getId()));
        // Ne peut pas perdre le rôle ADMIN s'il est le seul
        assertThrows(MetierException.class, () -> metier.enregistrer(saisie(admin.getId(), "admin@b.ma", Role.AGENT), null));
        assertEquals(Role.ADMIN, dao.findById(admin.getId()).getRole());
        // Un autre compte peut être désactivé puis réactivé
        metier.changerActif(autre.getId(), false, admin.getId());
        assertFalse(dao.findById(autre.getId()).isActif());
        metier.changerActif(autre.getId(), true, admin.getId());
        assertTrue(dao.findById(autre.getId()).isActif());
    }

    private static Utilisateur saisie(Long id, String email, Role role) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setNom("Test");
        u.setPrenom("Compte");
        u.setEmail(email);
        u.setRole(role);
        return u;
    }

    /** DAO en mémoire : les objets renvoyés sont ceux stockés (comme une session Hibernate). */
    private static final class FakeUtilisateurDao implements IUtilisateurDao {
        private final List<Utilisateur> base = new ArrayList<>();
        private long seq = 1;

        @Override public Utilisateur findById(Long id) {
            return base.stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
        }
        @Override public List<Utilisateur> findAll() { return base; }
        @Override public void save(Utilisateur u) { u.setId(seq++); base.add(u); }
        @Override public Utilisateur update(Utilisateur u) { return u; }
        @Override public void delete(Utilisateur u) { base.remove(u); }
        @Override public Utilisateur findByEmail(String email) {
            return base.stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);
        }
        @Override public List<Utilisateur> findByRole(Role role) {
            return base.stream().filter(u -> role == null || u.getRole() == role).collect(Collectors.toList());
        }
        @Override public long countActifsParRole(Role role) {
            return base.stream().filter(u -> u.getRole() == role && u.isActif()).count();
        }
    }

}
