package ma.uir.awd.dao;

import org.hibernate.Session;

import ma.uir.awd.model.Parametre;

public class ParametreDaoImpl implements IParametreDao {

    private Session session() {
        return HibernateUtil.getSessionFactory().getCurrentSession();
    }

    @Override
    public String findValeur(String cle) {
        return session()
                .createQuery("select p.valeur from Parametre p where p.cle = :cle", String.class)
                .setParameter("cle", cle).uniqueResult();
    }

    @Override
    public void enregistrerValeur(String cle, String valeur) {
        Parametre p = session().get(Parametre.class, cle);
        if (p == null) {
            p = new Parametre();
            p.setCle(cle);
            p.setValeur(valeur);
            session().persist(p);
        } else {
            p.setValeur(valeur);
        }
    }
}
