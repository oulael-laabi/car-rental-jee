package ma.uir.awd.dao;

import java.util.List;

import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;

public interface IUtilisateurDao extends IGenericDao<Utilisateur> {

    Utilisateur findByEmail(String email);

    /** Utilisateurs d'un rôle, triés par nom ; role null = tous. */
    List<Utilisateur> findByRole(Role role);

    long countActifsParRole(Role role);
}
