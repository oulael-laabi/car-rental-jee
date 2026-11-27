package ma.uir.awd.web.action.commun;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.CategorieMetierImpl;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.IEquipementMetier;
import ma.uir.awd.metier.EquipementMetierImpl;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Boite;
import ma.uir.awd.model.Carburant;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Vehicule;

/**
 * Recherche avancée de véhicules (catégorie, carburant, boîte, prix, disponibilité sur une période).
 * Page publique : les clients, les agents et les visiteurs l'utilisent. Formulaire en GET : l'adresse
 * de la recherche peut être copiée, enregistrée dans les favoris ou partagée.
 *
 * Les champs sont des String : la conversion et les messages en français sont gérés dans validateRechercher().
 */
public class RechercheAction extends ActionSupport {

    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final ICategorieMetier categorieMetier = new CategorieMetierImpl();
    private final IEquipementMetier equipementMetier = new EquipementMetierImpl();

    private String categorieId;
    private String carburant;
    private String boite;
    private String prixMin;
    private String prixMax;
    private String debut;
    private String fin;

    /** Critères construits par validateRechercher() quand toutes les saisies sont correctes. */
    private CritereRecherche critere = new CritereRecherche();

    private List<Vehicule> resultats = Collections.emptyList();
    /** Vrai quand la recherche a réellement été exécutée (pas d'erreur de saisie ni de règle métier). */
    private boolean recherche;
    private List<Categorie> categories;

    /** Validation serveur : s'applique à rechercher() (voir validateRechercher). */
    public void validateRechercher() {
        critere = new CritereRecherche();

        if (!vide(categorieId)) {
            Long id = lireEntier(categorieId);
            if (id == null) {
                addFieldError("categorieId", "Catégorie invalide.");
            } else {
                critere.setCategorieId(id);
            }
        }
        if (!vide(carburant)) {
            try {
                critere.setCarburant(Carburant.valueOf(carburant.trim()));
            } catch (IllegalArgumentException e) {
                addFieldError("carburant", "Carburant invalide.");
            }
        }
        if (!vide(boite)) {
            try {
                critere.setBoite(Boite.valueOf(boite.trim()));
            } catch (IllegalArgumentException e) {
                addFieldError("boite", "Boîte de vitesses invalide.");
            }
        }
        if (!vide(prixMin)) {
            BigDecimal p = lireDecimal(prixMin);
            if (p == null || p.signum() < 0) {
                addFieldError("prixMin", "Montant positif ou nul.");
            } else {
                critere.setPrixMin(p);
            }
        }
        if (!vide(prixMax)) {
            BigDecimal p = lireDecimal(prixMax);
            if (p == null || p.signum() < 0) {
                addFieldError("prixMax", "Montant positif ou nul.");
            } else {
                critere.setPrixMax(p);
            }
        }
        if (!vide(debut)) {
            try {
                critere.setDebut(LocalDate.parse(debut.trim()));
            } catch (DateTimeParseException e) {
                addFieldError("debut", "Date invalide.");
            }
        }
        if (!vide(fin)) {
            try {
                critere.setFin(LocalDate.parse(fin.trim()));
            } catch (DateTimeParseException e) {
                addFieldError("fin", "Date invalide.");
            }
        }
    }

    public String rechercher() {
        try {
            resultats = vehiculeMetier.rechercher(critere);
            recherche = true;
        } catch (MetierException e) {
            addActionError(e.getMessage());
            resultats = Collections.emptyList();
        }
        return SUCCESS;
    }

    // ------------------------------------------------------------------ pour la JSP

    public List<Vehicule> getResultats() { return resultats; }

    public boolean isRecherche() { return recherche; }

    public boolean isAvecPeriode() { return recherche && critere.aUnePeriode(); }

    /** Nombre de jours facturés pour la période choisie (au minimum 1, comme sur la facture). */
    public long getJours() {
        if (!critere.aUnePeriode()) {
            return 0;
        }
        return Math.max(1, ChronoUnit.DAYS.between(critere.getDebut(), critere.getFin()));
    }

    public String getAujourdhui() { return LocalDate.now().toString(); }

    public List<Equipement> getEquipements() { return equipementMetier.lister(); }

    public List<Categorie> getCategories() {
        if (categories == null) {
            categories = categorieMetier.lister();
        }
        return categories;
    }

    public List<String> getCarburants() {
        List<String> noms = new ArrayList<>();
        for (Carburant c : Carburant.values()) {
            noms.add(c.name());
        }
        return noms;
    }

    public List<String> getBoites() {
        List<String> noms = new ArrayList<>();
        for (Boite b : Boite.values()) {
            noms.add(b.name());
        }
        return noms;
    }

    // ------------------------------------------------------------------ outils

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }

    private static Long lireEntier(String s) {
        try {
            return Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal lireDecimal(String s) {
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ getters / setters du formulaire

    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }

    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }

    public String getBoite() { return boite; }
    public void setBoite(String boite) { this.boite = boite; }

    public String getPrixMin() { return prixMin; }
    public void setPrixMin(String prixMin) { this.prixMin = prixMin; }

    public String getPrixMax() { return prixMax; }
    public void setPrixMax(String prixMax) { this.prixMax = prixMax; }

    public String getDebut() { return debut; }
    public void setDebut(String debut) { this.debut = debut; }

    public String getFin() { return fin; }
    public void setFin(String fin) { this.fin = fin; }
}
