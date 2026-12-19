package ma.uir.awd.dao;

import java.util.List;

import ma.uir.awd.model.EntrainementMl;

public class EntrainementMlDaoImpl extends GenericDaoImpl<EntrainementMl> implements IEntrainementMlDao {

    public EntrainementMlDaoImpl() {
        super(EntrainementMl.class);
    }

    @Override
    public List<EntrainementMl> findDerniers(String tache, int max) {
        return session().createQuery(
                "from EntrainementMl e where e.tache = :tache order by e.dateExecution desc, e.id desc",
                EntrainementMl.class)
            .setParameter("tache", tache)
            .setMaxResults(max)
            .getResultList();
    }
}
