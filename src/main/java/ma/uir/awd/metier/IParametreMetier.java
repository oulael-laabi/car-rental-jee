package ma.uir.awd.metier;

import java.math.BigDecimal;

/**
 * Paramètres globaux modifiables par l'administrateur.
 * Les taux sont des fractions : 0.20 = 20 %.
 */
public interface IParametreMetier {

    String TAUX_TVA = "TAUX_TVA";
    String TAUX_PENALITE_RETARD = "TAUX_PENALITE_RETARD";

    /** Taux de TVA appliqué aux factures (ex. 0.20). */
    BigDecimal tauxTva();

    /** Pénalité par jour de retard, en fraction du tarif journalier (ex. 0.10). */
    BigDecimal tauxPenaliteRetard();

    /**
     * Modifie les deux taux. Ils s'appliquent aux factures émises ensuite ;
     * les factures déjà émises gardent leurs montants.
     * TVA entre 0 et 1 (0 à 100 %), pénalité entre 0 et 2 (0 à 200 % du tarif journalier).
     */
    void modifierTaux(BigDecimal tauxTva, BigDecimal tauxPenaliteRetard);
}
