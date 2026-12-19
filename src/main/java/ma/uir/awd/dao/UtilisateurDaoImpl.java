package ma.uir.awd.dao;

import java.util.List;

import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;

public class UtilisateurDaoImpl extends GenericDaoImpl<Utilisateur> implements IUtilisateurDao {

    public UtilisateurDaoImpl() {
        super(Utilisateur.class);
    }

    @Override
    public Utilisateur findByEmail(String email) {
        return session()
                .createQuery("from Utilisateur u where u.email = :email", Utilisateur.class)
                .setParameter("email", email)
                .uniqueResult();
    }

    @Override
    public List<Utilisateur> findByRole(Role role) {
        if (role == null) {
            return session()
                    .createQuery("from Utilisateur u order by u.role, u.nom, u.prenom", Utilisateur.class)
                    .getResultList();
        }
        return session()
                .createQuery("from Utilisateur u where u.role = :role order by u.nom, u.prenom", Utilisateur.class)
                .setParameter("role", role)
                .getResultList();
    }

    @Override
    public long countActifsParRole(Role role) {
        return session()
                .createQuery("select count(u) from Utilisateur u where u.role = :role and u.actif = true", Long.class)
                .setParameter("role", role)
                .uniqueResult();
    }
}
