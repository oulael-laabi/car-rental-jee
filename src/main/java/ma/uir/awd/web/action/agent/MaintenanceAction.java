package ma.uir.awd.web.action.agent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.IMaintenanceMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MaintenanceMetierImpl;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.Vehicule;

/**
 * Journal de maintenance d'un véhicule + passage en maintenance (agent et administrateur).
 *
 * Trois actions :
 *   index()  affiche la page d'un véhicule (/agent/maintenance?id=3)
 *   debut()  passe le véhicule DISPONIBLE -> MAINTENANCE
 *   save()   ajoute une opération au journal ; avec terminer=true, remet aussi le véhicule DISPONIBLE
 */
public class MaintenanceAction extends ActionSupport {

    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final IMaintenanceMetier maintenanceMetier = new MaintenanceMetierImpl();

    /** Identifiant du VÉHICULE. */
    private Long id;

    // Champs du formulaire d'une opération (String : conversion et messages gérés ici)
    private String dateOperation;
    private String typeOperation;
    private String cout;
    private String kilometrage;
    /** "true" quand on clique sur « Enregistrer et remettre en service ». */
    private String terminer;

    private Vehicule vehicule;
    private List<Maintenance> operations;

    /** Opération construite par validateSave() quand les saisies sont correctes. */
    private Maintenance saisie;

    // ------------------------------------------------------------------ actions

    public String index() {
        if (getVehicule() == null) {
            addActionError("Véhicule introuvable.");
            return SUCCESS;
        }
        preremplir();
        return SUCCESS;
    }

    public String debut() {
        try {
            vehiculeMetier.mettreEnMaintenance(id);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            preremplir();
            return INPUT;
        }
        return SUCCESS;
    }

    /** Validation serveur : s'applique à save() (voir validateSave). */
    public void validateSave() {
        saisie = null;
        Maintenance op = new Maintenance();

        if (dateOperation == null || dateOperation.isBlank()) {
            addFieldError("dateOperation", "La date est obligatoire.");
        } else {
            try {
                op.setDateOperation(LocalDate.parse(dateOperation.trim()));
            } catch (DateTimeParseException e) {
                addFieldError("dateOperation", "Date invalide.");
            }
        }

        if (typeOperation == null || typeOperation.isBlank()) {
            addFieldError("typeOperation", "Le type d'opération est obligatoire (vidange, pneus, freins...).");
        } else if (typeOperation.trim().length() > 100) {
            addFieldError("typeOperation", "100 caractères maximum.");
        } else {
            op.setTypeOperation(typeOperation.trim());
        }

        BigDecimal montant = lireDecimal(cout);
        if (montant == null || montant.signum() < 0 || montant.compareTo(new BigDecimal("99999999")) > 0) {
            addFieldError("cout", "Montant positif ou nul (mettez 0 si c'est gratuit).");
        } else {
            op.setCout(montant.setScale(2, RoundingMode.HALF_UP));
        }

        Long km = lireEntier(kilometrage);
        if (km == null || km < 0 || km > 2_000_000) {
            addFieldError("kilometrage", "Nombre entier entre 0 et 2 000 000.");
        } else {
            op.setKilometrage(km.intValue());
        }

        if (!hasFieldErrors()) {
            saisie = op;
        }
    }

    public String save() {
        if (saisie == null) {
            addActionError("Formulaire invalide.");
            return INPUT;
        }
        try {
            if ("true".equals(terminer)) {
                maintenanceMetier.terminer(id, saisie);
            } else {
                maintenanceMetier.enregistrer(id, saisie);
            }
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return INPUT;
        }
        return SUCCESS;
    }

    // ------------------------------------------------------------------ pour la JSP

    public Vehicule getVehicule() {
        if (vehicule == null && id != null) {
            vehicule = vehiculeMetier.trouver(id);
        }
        return vehicule;
    }

    public List<Maintenance> getOperations() {
        if (operations == null && getVehicule() != null) {
            operations = maintenanceMetier.historique(id);
        }
        return operations;
    }

    // ------------------------------------------------------------------ outils

    /** Propose la date du jour et le kilométrage actuel dans les champs laissés vides. */
    private void preremplir() {
        if (dateOperation == null || dateOperation.isBlank()) {
            dateOperation = LocalDate.now().toString();
        }
        Vehicule v = getVehicule();
        if ((kilometrage == null || kilometrage.isBlank()) && v != null) {
            kilometrage = String.valueOf(v.getKilometrage());
        }
    }

    private static Long lireEntier(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal lireDecimal(String s) {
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

    public String getDateOperation() { return dateOperation; }
    public void setDateOperation(String dateOperation) { this.dateOperation = dateOperation; }

    public String getTypeOperation() { return typeOperation; }
    public void setTypeOperation(String typeOperation) { this.typeOperation = typeOperation; }

    public String getCout() { return cout; }
    public void setCout(String cout) { this.cout = cout; }

    public String getKilometrage() { return kilometrage; }
    public void setKilometrage(String kilometrage) { this.kilometrage = kilometrage; }

    public void setTerminer(String terminer) { this.terminer = terminer; }
}
