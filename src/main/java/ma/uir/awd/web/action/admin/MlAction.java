package ma.uir.awd.web.action.admin;

import java.util.List;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.RisqueRetardMetierImpl;
import ma.uir.awd.model.EntrainementMl;
import ma.uir.awd.model.VerificationMotif;

/** Pilotage du modèle ML (administrateur) : métriques, motifs retrouvés, ré-entraînement. */
public class MlAction extends ActionSupport {

    private final IRisqueRetardMetier risqueMetier = new RisqueRetardMetierImpl();

    private List<EntrainementMl> historique;
    private List<VerificationMotif> motifs;
    private String description;

    public String index() {
        charger();
        return SUCCESS;
    }

    public String entrainer() {
        try {
            EntrainementMl e = risqueMetier.entrainer();
            addActionMessage("Modèle ré-entraîné sur " + e.getNbTrain() + " locations et évalué sur "
                    + e.getNbTest() + " locations jamais vues. Il est en service.");
        } catch (MetierException e) {
            addActionError(e.getMessage());
        }
        charger();
        return SUCCESS;
    }

    private void charger() {
        motifs = risqueMetier.verifierMotifs(); // entraîne une première fois si aucun modèle n'existe
        description = risqueMetier.descriptionModele();
        historique = risqueMetier.historique(10);
    }

    public EntrainementMl getDernier() { return historique == null || historique.isEmpty() ? null : historique.get(0); }
    public List<EntrainementMl> getHistorique() { return historique; }
    public List<VerificationMotif> getMotifs() { return motifs; }
    public String getDescription() { return description; }
}
