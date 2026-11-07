package ma.uir.awd.dao;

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
}
