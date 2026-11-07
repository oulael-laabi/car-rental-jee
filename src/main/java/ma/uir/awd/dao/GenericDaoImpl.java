package ma.uir.awd.dao;

import java.util.List;

import org.hibernate.Session;

/**
 * Implémentation Hibernate des opérations CRUD communes.
 *
 * La session et la transaction sont ouvertes par HibernateSessionFilter
 * (une transaction par requête HTTP) : les DAO ne font ni begin ni commit.
 */
public abstract class GenericDaoImpl<T> implements IGenericDao<T> {

    private final Class<T> type;

    protected GenericDaoImpl(Class<T> type) {
        this.type = type;
    }

    /** Session Hibernate de la requête en cours. */
    protected Session session() {
        return HibernateUtil.getSessionFactory().getCurrentSession();
    }

    @Override
    public T findById(Long id) {
        return session().get(type, id);
    }

    @Override
    public List<T> findAll() {
        return session()
                .createQuery("from " + type.getSimpleName() + " e order by e.id", type)
                .getResultList();
    }

    @Override
    public void save(T entite) {
        session().persist(entite);
    }

    @Override
    public T update(T entite) {
        return type.cast(session().merge(entite));
    }

    @Override
    public void delete(T entite) {
        session().remove(entite);
    }
}
