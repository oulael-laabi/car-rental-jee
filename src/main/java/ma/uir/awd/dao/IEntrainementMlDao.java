package ma.uir.awd.dao;

import java.util.List;

import ma.uir.awd.model.EntrainementMl;

public interface IEntrainementMlDao extends IGenericDao<EntrainementMl> {

    /** Entraînements d'une tâche, du plus récent au plus ancien. */
    List<EntrainementMl> findDerniers(String tache, int max);
}
