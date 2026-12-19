package ma.uir.awd.web.action.admin;

import java.time.LocalDate;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IStatistiqueMetier;
import ma.uir.awd.metier.StatistiqueMetierImpl;
import ma.uir.awd.model.TableauDeBord;

/** Accueil administrateur : chiffre d'affaires par mois et par catégorie. */
public class TableauDeBordAction extends ActionSupport {

    private final IStatistiqueMetier statistiqueMetier = new StatistiqueMetierImpl();

    private int periode = 12;
    private TableauDeBord tableau;

    @Override
    public String execute() {
        boolean autorisee = false;
        for (int p : IStatistiqueMetier.PERIODES) {
            if (p == periode) autorisee = true;
        }
        if (!autorisee) periode = 12;
        tableau = statistiqueMetier.tableauDeBord(periode, LocalDate.now());
        return SUCCESS;
    }

    public int[] getPeriodes() { return IStatistiqueMetier.PERIODES; }
    public int getPeriode() { return periode; }
    public void setPeriode(int periode) { this.periode = periode; }
    public TableauDeBord getTableau() { return tableau; }
}
