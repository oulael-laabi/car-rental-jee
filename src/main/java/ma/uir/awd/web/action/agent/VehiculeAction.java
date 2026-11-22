package ma.uir.awd.web.action.agent;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.CategorieMetierImpl;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Boite;
import ma.uir.awd.model.Carburant;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.web.util.PhotoStockage;

/**
 * CRUD des véhicules (agent et administrateur).
 * Suit le modèle de CategorieAction : l'action valide les saisies et n'appelle que l'interface métier.
 *
 * Les champs du formulaire sont des String : la conversion se fait dans validateSave(),
 * ce qui permet d'afficher des messages en français et de réafficher exactement la saisie.
 */
public class VehiculeAction extends ActionSupport {

    private static final Pattern PLAQUE = Pattern.compile("[\\p{L}\\p{N} \\-]{3,20}");

    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final ICategorieMetier categorieMetier = new CategorieMetierImpl();

    // Champs du formulaire
    private Long id;
    private String categorieId;
    private String marque;
    private String modele;
    private String immatriculation;
    private String carburant;
    private String boite;
    private String nbPlaces;
    private String tarifJournalier;
    private String kilometrage;

    // Photo envoyée (noms imposés par l'intercepteur fileUpload de Struts)
    private File photo;
    private String photoContentType;
    private String photoFileName;

    // Chargés à la demande pour les JSP
    private List<Vehicule> vehicules;
    private List<Categorie> categories;

    /** Véhicule construit par validateSave() quand toutes les saisies sont correctes. */
    private Vehicule saisie;

    // ------------------------------------------------------------------ actions

    public String list() {
        return SUCCESS;
    }

    public String edit() {
        if (id == null) {
            nbPlaces = "5";
            kilometrage = "0";
            return INPUT;
        }
        Vehicule v = vehiculeMetier.trouver(id);
        if (v == null || !v.isActif()) {
            addActionError("Véhicule introuvable.");
            return ERROR;
        }
        categorieId = String.valueOf(v.getCategorie().getId());
        marque = v.getMarque();
        modele = v.getModele();
        immatriculation = v.getImmatriculation();
        carburant = v.getCarburant().name();
        boite = v.getBoite().name();
        nbPlaces = String.valueOf(v.getNbPlaces());
        tarifJournalier = v.getTarifJournalier().toPlainString();
        kilometrage = String.valueOf(v.getKilometrage());
        return INPUT;
    }

    /** Validation serveur de tout le formulaire : s'applique à save() (voir validateSave). */
    public void validateSave() {
        saisie = null;
        Vehicule v = new Vehicule();
        v.setId(id);

        // Catégorie
        Long cid = lireEntier(categorieId);
        if (cid == null) {
            addFieldError("categorieId", "Choisissez une catégorie.");
        } else {
            Categorie c = categorieMetier.trouver(cid);
            if (c == null) {
                addFieldError("categorieId", "Cette catégorie n'existe pas.");
            }
            v.setCategorie(c);
        }

        // Textes
        if (vide(marque)) {
            addFieldError("marque", "La marque est obligatoire.");
        } else if (marque.trim().length() > 60) {
            addFieldError("marque", "60 caractères maximum.");
        }
        if (vide(modele)) {
            addFieldError("modele", "Le modèle est obligatoire.");
        } else if (modele.trim().length() > 60) {
            addFieldError("modele", "60 caractères maximum.");
        }
        if (vide(immatriculation)) {
            addFieldError("immatriculation", "L'immatriculation est obligatoire.");
        } else if (!PLAQUE.matcher(immatriculation.trim()).matches()) {
            addFieldError("immatriculation", "3 à 20 caractères : lettres, chiffres, espaces ou tirets.");
        }

        // Carburant et boîte (valeurs imposées par les listes déroulantes, mais jamais fait confiance au navigateur)
        try {
            v.setCarburant(Carburant.valueOf(carburant));
        } catch (IllegalArgumentException | NullPointerException e) {
            addFieldError("carburant", "Choisissez un carburant.");
        }
        try {
            v.setBoite(Boite.valueOf(boite));
        } catch (IllegalArgumentException | NullPointerException e) {
            addFieldError("boite", "Choisissez une boîte de vitesses.");
        }

        // Nombres
        Long places = lireEntier(nbPlaces);
        if (places == null || places < 1 || places > 9) {
            addFieldError("nbPlaces", "Nombre entier entre 1 et 9.");
        } else {
            v.setNbPlaces(places.intValue());
        }
        BigDecimal tarif = lireDecimal(tarifJournalier);
        if (tarif == null || tarif.signum() < 0 || tarif.compareTo(new BigDecimal("99999999")) > 0) {
            addFieldError("tarifJournalier", "Montant positif ou nul (exemple : 350 ou 350.50).");
        } else {
            v.setTarifJournalier(tarif.setScale(2, RoundingMode.HALF_UP));
        }
        Long km = lireEntier(kilometrage);
        if (km == null || km < 0 || km > 2_000_000) {
            addFieldError("kilometrage", "Nombre entier entre 0 et 2 000 000.");
        } else {
            v.setKilometrage(km.intValue());
        }

        // Photo (facultative)
        if (photo != null) {
            String erreur = PhotoStockage.verifier(photo, photoFileName);
            if (erreur != null) {
                addFieldError("photo", erreur);
            }
        }

        if (!hasFieldErrors()) {
            v.setMarque(marque.trim());
            v.setModele(modele.trim());
            v.setImmatriculation(immatriculation.trim());
            saisie = v;
        }
    }

    public String save() {
        if (saisie == null) {
            addActionError("Formulaire invalide.");
            return INPUT;
        }

        // On ne modifie jamais directement l'entité chargée : en cas de refus métier, rien ne doit être enregistré.
        String anciennePhoto = null;
        if (id != null) {
            Vehicule actuel = vehiculeMetier.trouver(id);
            if (actuel == null || !actuel.isActif()) {
                addActionError("Véhicule introuvable.");
                return INPUT;
            }
            anciennePhoto = actuel.getPhoto();
            saisie.setPhoto(anciennePhoto);
        }

        String nouvellePhoto = null;
        if (photo != null) {
            try {
                nouvellePhoto = PhotoStockage.enregistrer(photo);
            } catch (IOException e) {
                addFieldError("photo", "Impossible d'enregistrer la photo, réessayez.");
                return INPUT;
            }
            saisie.setPhoto(nouvellePhoto);
        }

        try {
            vehiculeMetier.enregistrer(saisie);
        } catch (MetierException e) {
            if (nouvellePhoto != null) {
                PhotoStockage.supprimer(nouvellePhoto);
            }
            addActionError(e.getMessage());
            return INPUT;
        }

        if (nouvellePhoto != null && anciennePhoto != null) {
            PhotoStockage.supprimer(anciennePhoto);
        }
        return SUCCESS;
    }

    public String delete() {
        try {
            vehiculeMetier.desactiver(id);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return ERROR;
        }
        return SUCCESS;
    }

    // ------------------------------------------------------------------ pour les JSP

    public List<Vehicule> getVehicules() {
        if (vehicules == null) {
            vehicules = vehiculeMetier.lister();
        }
        return vehicules;
    }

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

    /** Photo actuellement enregistrée (pour l'afficher dans le formulaire de modification). */
    public String getPhotoActuelle() {
        if (id == null) {
            return null;
        }
        Vehicule v = vehiculeMetier.trouver(id);
        return (v == null) ? null : v.getPhoto();
    }

    // ------------------------------------------------------------------ outils

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }

    private static Long lireEntier(String s) {
        if (vide(s)) {
            return null;
        }
        try {
            return Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal lireDecimal(String s) {
        if (vide(s)) {
            return null;
        }
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ getters / setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }

    public String getBoite() { return boite; }
    public void setBoite(String boite) { this.boite = boite; }

    public String getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(String nbPlaces) { this.nbPlaces = nbPlaces; }

    public String getTarifJournalier() { return tarifJournalier; }
    public void setTarifJournalier(String tarifJournalier) { this.tarifJournalier = tarifJournalier; }

    public String getKilometrage() { return kilometrage; }
    public void setKilometrage(String kilometrage) { this.kilometrage = kilometrage; }

    public void setPhoto(File photo) { this.photo = photo; }
    public void setPhotoContentType(String photoContentType) { this.photoContentType = photoContentType; }
    public void setPhotoFileName(String photoFileName) { this.photoFileName = photoFileName; }
}
