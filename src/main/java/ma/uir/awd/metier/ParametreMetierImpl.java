package ma.uir.awd.metier;

import java.math.BigDecimal;

import ma.uir.awd.dao.IParametreDao;
import ma.uir.awd.dao.ParametreDaoImpl;

public class ParametreMetierImpl implements IParametreMetier {

    static final BigDecimal TVA_MAX = BigDecimal.ONE;
    static final BigDecimal PENALITE_MAX = new BigDecimal("2");

    private final IParametreDao parametreDao;

    public ParametreMetierImpl() {
        this(new ParametreDaoImpl());
    }

    public ParametreMetierImpl(IParametreDao parametreDao) {
        this.parametreDao = parametreDao;
    }

    @Override
    public BigDecimal tauxTva() {
        return lire(TAUX_TVA);
    }

    @Override
    public BigDecimal tauxPenaliteRetard() {
        return lire(TAUX_PENALITE_RETARD);
    }

    @Override
    public void modifierTaux(BigDecimal tauxTva, BigDecimal tauxPenaliteRetard) {
        verifier(tauxTva, TVA_MAX, "Le taux de TVA doit être compris entre 0 et 100 %.");
        verifier(tauxPenaliteRetard, PENALITE_MAX,
                "La pénalité de retard doit être comprise entre 0 et 200 % du tarif journalier.");
        parametreDao.enregistrerValeur(TAUX_TVA, normaliser(tauxTva));
        parametreDao.enregistrerValeur(TAUX_PENALITE_RETARD, normaliser(tauxPenaliteRetard));
    }

    private static void verifier(BigDecimal taux, BigDecimal max, String message) {
        if (taux == null || taux.signum() < 0 || taux.compareTo(max) > 0) {
            throw new MetierException(message);
        }
        if (taux.stripTrailingZeros().scale() > 4) {
            throw new MetierException("Les taux acceptent au plus 2 décimales en pourcentage (ex. 12,25 %).");
        }
    }

    /** 0.2000 -> "0.2" : même format que les valeurs du script SQL. */
    private static String normaliser(BigDecimal taux) {
        BigDecimal t = taux.stripTrailingZeros();
        return (t.scale() < 0 ? t.setScale(0) : t).toPlainString();
    }

    private BigDecimal lire(String cle) {
        String valeur = parametreDao.findValeur(cle);
        if (valeur == null) {
            throw new MetierException("Le paramètre " + cle + " est absent de la base.");
        }
        try {
            return new BigDecimal(valeur.trim());
        } catch (NumberFormatException e) {
            throw new MetierException("Le paramètre " + cle + " n'est pas un nombre valide.");
        }
    }
}
