package ma.uir.awd.web.action.admin;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IParametreMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ParametreMetierImpl;

/**
 * Paramètres globaux (administrateur) : taux de TVA et pénalité de retard.
 * L'écran travaille en pourcentages (20 = 20 %), la base en fractions (0.20).
 */
public class ParametreAction extends ActionSupport {

    private static final BigDecimal CENT = new BigDecimal("100");

    private final IParametreMetier parametreMetier = new ParametreMetierImpl();

    private String tvaPourcent;
    private String penalitePourcent;

    public String edit() {
        tvaPourcent = enPourcent(parametreMetier.tauxTva());
        penalitePourcent = enPourcent(parametreMetier.tauxPenaliteRetard());
        return INPUT;
    }

    public void validateSave() {
        verifierNombre("tvaPourcent", tvaPourcent);
        verifierNombre("penalitePourcent", penalitePourcent);
    }

    public String save() {
        try {
            parametreMetier.modifierTaux(enFraction(tvaPourcent), enFraction(penalitePourcent));
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return INPUT;
        }
        addActionMessage("Paramètres enregistrés : ils s'appliquent aux prochaines factures.");
        return edit();
    }

    private void verifierNombre(String champ, String valeur) {
        if (valeur == null || valeur.isBlank()) {
            addFieldError(champ, "Ce champ est obligatoire.");
            return;
        }
        try {
            new BigDecimal(valeur.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            addFieldError(champ, "Saisissez un nombre (ex. 20 ou 12,5).");
        }
    }

    private static BigDecimal enFraction(String pourcent) {
        return new BigDecimal(pourcent.trim().replace(',', '.')).divide(CENT);
    }

    private static String enPourcent(BigDecimal fraction) {
        BigDecimal p = fraction.multiply(CENT).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        return (p.scale() < 0 ? p.setScale(0) : p).toPlainString();
    }

    public String getTvaPourcent() { return tvaPourcent; }
    public void setTvaPourcent(String tvaPourcent) { this.tvaPourcent = tvaPourcent; }
    public String getPenalitePourcent() { return penalitePourcent; }
    public void setPenalitePourcent(String penalitePourcent) { this.penalitePourcent = penalitePourcent; }
}
