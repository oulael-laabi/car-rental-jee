package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ma.uir.awd.dao.IStatistiqueDao;
import ma.uir.awd.dao.StatistiqueDaoImpl;
import ma.uir.awd.model.LigneChiffreAffaires;
import ma.uir.awd.model.TableauDeBord;

public class StatistiqueMetierImpl implements IStatistiqueMetier {

    private static final Locale FR = Locale.FRANCE;

    private final IStatistiqueDao statistiqueDao;

    public StatistiqueMetierImpl() {
        this(new StatistiqueDaoImpl());
    }

    public StatistiqueMetierImpl(IStatistiqueDao statistiqueDao) {
        this.statistiqueDao = statistiqueDao;
    }

    @Override
    public TableauDeBord tableauDeBord(int nbMois, LocalDate aujourdhui) {
        if (nbMois < 1 || nbMois > 60) {
            throw new MetierException("La période doit être comprise entre 1 et 60 mois.");
        }
        YearMonth dernier = YearMonth.from(aujourdhui);
        YearMonth premier = dernier.minusMonths(nbMois - 1L);
        java.time.LocalDateTime depuis = premier.atDay(1).atStartOfDay();

        // Mois : on part de la liste complète des mois pour afficher aussi ceux sans facture.
        Map<YearMonth, Object[]> trouves = new HashMap<>();
        for (Object[] l : statistiqueDao.chiffreAffairesParMois(depuis)) {
            trouves.put(YearMonth.of(((Number) l[0]).intValue(), ((Number) l[1]).intValue()), l);
        }
        List<LigneChiffreAffaires> parMois = new ArrayList<>();
        BigDecimal totalHt = BigDecimal.ZERO;
        BigDecimal totalTtc = BigDecimal.ZERO;
        long nbFactures = 0;
        for (YearMonth m = premier; !m.isAfter(dernier); m = m.plusMonths(1)) {
            Object[] l = trouves.get(m);
            LigneChiffreAffaires ligne = l == null
                    ? new LigneChiffreAffaires(libelleMois(m), 0, BigDecimal.ZERO, BigDecimal.ZERO)
                    : new LigneChiffreAffaires(libelleMois(m), ((Number) l[2]).longValue(), montant(l[3]), montant(l[4]));
            parMois.add(ligne);
            totalHt = totalHt.add(ligne.getMontantHt());
            totalTtc = totalTtc.add(ligne.getTotal());
            nbFactures += ligne.getNbFactures();
        }

        List<LigneChiffreAffaires> parCategorie = new ArrayList<>();
        for (Object[] l : statistiqueDao.chiffreAffairesParCategorie(depuis)) {
            parCategorie.add(new LigneChiffreAffaires((String) l[0], ((Number) l[1]).longValue(), montant(l[2]), montant(l[3])));
        }

        calculerBarres(parMois);
        calculerBarres(parCategorie);
        return new TableauDeBord(nbMois, parMois, parCategorie, totalHt, totalTtc, nbFactures,
                statistiqueDao.countLocationsEnCours(), statistiqueDao.countLocationsEnRetard(aujourdhui));
    }

    /** Longueur des barres en % de la plus grande valeur (la plus grande barre fait 100 %). */
    static void calculerBarres(List<LigneChiffreAffaires> lignes) {
        BigDecimal max = BigDecimal.ZERO;
        for (LigneChiffreAffaires l : lignes) {
            if (l.getMontantHt().compareTo(max) > 0) max = l.getMontantHt();
        }
        for (LigneChiffreAffaires l : lignes) {
            l.setPourcentageBarre(max.signum() == 0 ? 0
                    : l.getMontantHt().multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue());
        }
    }

    private static String libelleMois(YearMonth m) {
        return m.getMonth().getDisplayName(TextStyle.SHORT, FR) + " " + String.format("%02d", m.getYear() % 100);
    }

    private static BigDecimal montant(Object o) {
        if (o == null) return BigDecimal.ZERO;
        BigDecimal b = o instanceof BigDecimal ? (BigDecimal) o : new BigDecimal(o.toString());
        return b.setScale(2, RoundingMode.HALF_UP);
    }
}
