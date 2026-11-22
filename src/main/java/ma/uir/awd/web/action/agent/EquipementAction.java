package ma.uir.awd.web.action.agent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.EquipementMetierImpl;
import ma.uir.awd.metier.IEquipementMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Equipement;

/**
 * CRUD des équipements optionnels : GPS, siège enfant, conducteur supplémentaire... (agent et administrateur).
 * Les champs du formulaire sont des String : la conversion et les messages en français sont gérés dans validateSave().
 */
public class EquipementAction extends ActionSupport {

    private final IEquipementMetier equipementMetier = new EquipementMetierImpl();

    private Long id;
    private String libelle;
    private String prixJournalier;

    private List<Equipement> equipements;

    /** Équipement construit par validateSave() quand les saisies sont correctes. */
    private Equipement saisie;

    public String list() {
        return SUCCESS;
    }

    public String edit() {
        if (id == null) {
            return INPUT;
        }
        Equipement e = equipementMetier.trouver(id);
        if (e == null) {
            addActionError("Équipement introuvable.");
            return ERROR;
        }
        libelle = e.getLibelle();
        prixJournalier = e.getPrixJournalier().toPlainString();
        return INPUT;
    }

    /** Validation serveur : s'applique à save() (voir validateSave). */
    public void validateSave() {
        saisie = null;
        if (libelle == null || libelle.isBlank()) {
            addFieldError("libelle", "Le libellé est obligatoire.");
        } else if (libelle.trim().length() > 100) {
            addFieldError("libelle", "100 caractères maximum.");
        }

        BigDecimal prix = lirePrix(prixJournalier);
        if (prix == null || prix.signum() < 0 || prix.compareTo(new BigDecimal("99999999")) > 0) {
            addFieldError("prixJournalier", "Montant positif ou nul (exemple : 30 ou 30.50).");
        }

        if (!hasFieldErrors()) {
            Equipement e = new Equipement(libelle.trim(), prix.setScale(2, RoundingMode.HALF_UP));
            e.setId(id);
            saisie = e;
        }
    }

    public String save() {
        if (saisie == null) {
            addActionError("Formulaire invalide.");
            return INPUT;
        }
        if (id != null && equipementMetier.trouver(id) == null) {
            addActionError("Équipement introuvable.");
            return INPUT;
        }
        try {
            // Objet neuf (avec l'id en cas de modification) : l'entité chargée n'est jamais modifiée avant le métier.
            equipementMetier.enregistrer(saisie);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return INPUT;
        }
        return SUCCESS;
    }

    public String delete() {
        try {
            equipementMetier.supprimer(id);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return ERROR;
        }
        return SUCCESS;
    }

    public List<Equipement> getEquipements() {
        if (equipements == null) {
            equipements = equipementMetier.lister();
        }
        return equipements;
    }

    private static BigDecimal lirePrix(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getPrixJournalier() { return prixJournalier; }
    public void setPrixJournalier(String prixJournalier) { this.prixJournalier = prixJournalier; }
}
