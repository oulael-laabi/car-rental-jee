package ma.uir.awd.dao;

import java.util.List;

/**
 * Opérations CRUD communes à toutes les entités.
 * Chaque DAO spécifique (IVehiculeDao, IReservationDao...) étend cette interface.
 */
public interface IGenericDao<T> {

    T findById(Long id);

    List<T> findAll();

    void save(T entite);

    T update(T entite);

    void delete(T entite);
}
