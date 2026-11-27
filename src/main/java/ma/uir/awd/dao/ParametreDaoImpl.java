package ma.uir.awd.dao;

public class ParametreDaoImpl implements IParametreDao {
    @Override
    public String findValeur(String cle) {
        return HibernateUtil.getSessionFactory().getCurrentSession()
                .createQuery("select p.valeur from Parametre p where p.cle = :cle", String.class)
                .setParameter("cle", cle).uniqueResult();
    }
}
