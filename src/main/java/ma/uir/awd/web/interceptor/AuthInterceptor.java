package ma.uir.awd.web.interceptor;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;

import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;

/**
 * Bloque l'accès aux actions si l'utilisateur n'est pas connecté
 * ou si son rôle n'est pas autorisé pour ce package Struts.
 * Les rôles autorisés sont passés par le paramètre "roles" dans struts.xml.
 */
public class AuthInterceptor extends AbstractInterceptor {

    public static final String SESSION_UTILISATEUR = "utilisateur";

    private Set<Role> roles = Set.of();

    public void setRoles(String roles) {
        this.roles = Arrays.stream(roles.split(","))
                .map(String::trim)
                .map(Role::valueOf)
                .collect(Collectors.toSet());
    }

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        Utilisateur u = (Utilisateur) session.get(SESSION_UTILISATEUR);
        if (u == null) {
            return "login";
        }
        if (!roles.isEmpty() && !roles.contains(u.getRole())) {
            return "interdit";
        }
        return invocation.invoke();
    }
}
