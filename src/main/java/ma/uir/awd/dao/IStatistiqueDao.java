package ma.uir.awd.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Requêtes d'agrégation du tableau de bord administrateur.
 * Chaque Object[] est une ligne de résultat HQL (voir l'ordre des colonnes sur chaque méthode).
 */
public interface IStatistiqueDao {

    /** [annee (Integer), mois (Integer), nbFactures (Long), sommeHt (BigDecimal), sommeTotal (BigDecimal)] */
    List<Object[]> chiffreAffairesParMois(LocalDateTime depuis);

    /** [libelle catégorie (String), nbFactures (Long), sommeHt (BigDecimal), sommeTotal (BigDecimal)] */
    List<Object[]> chiffreAffairesParCategorie(LocalDateTime depuis);

    long countLocationsEnCours();

    long countLocationsEnRetard(LocalDate aujourdhui);
}
