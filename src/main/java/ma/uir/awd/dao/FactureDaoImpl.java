package ma.uir.awd.dao;

import ma.uir.awd.model.Facture;

public class FactureDaoImpl extends GenericDaoImpl<Facture> implements IFactureDao {
    public FactureDaoImpl() { super(Facture.class); }

    @Override
    public Facture findByLocation(Long idLocation) {
        return session().createQuery(
                "select f from Facture f join fetch f.location l "
                + "join fetch l.reservation r where l.id = :id", Facture.class)
            .setParameter("id", idLocation).uniqueResult();
    }
}
