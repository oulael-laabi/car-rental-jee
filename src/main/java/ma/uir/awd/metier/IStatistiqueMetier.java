package ma.uir.awd.metier;

import java.time.LocalDate;

import ma.uir.awd.model.TableauDeBord;

/** Tableau de bord administrateur : chiffre d'affaires par mois et par catégorie. */
public interface IStatistiqueMetier {

    /** Périodes proposées à l'écran (en mois). */
    int[] PERIODES = {6, 12, 24};

    /**
     * Chiffre d'affaires des nbMois derniers mois (mois en cours compris), d'après la date d'émission
     * des factures. Les mois sans facture apparaissent avec 0.
     */
    TableauDeBord tableauDeBord(int nbMois, LocalDate aujourdhui);
}
