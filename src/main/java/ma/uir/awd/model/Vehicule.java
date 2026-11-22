package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

/** Véhicule du catalogue de l'agence. */
@Entity
@Table(name = "vehicule")
public class Vehicule implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Plusieurs véhicules -> une catégorie. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categorie", nullable = false)
    private Categorie categorie;

    @Column(nullable = false, length = 60)
    private String marque;

    @Column(nullable = false, length = 60)
    private String modele;

    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Carburant carburant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Boite boite;

    @Column(name = "nb_places", nullable = false)
    private int nbPlaces;

    @Column(name = "tarif_journalier", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifJournalier;

    @Column(nullable = false)
    private int kilometrage;

    /** Nom du fichier de la photo (le fichier lui-même est stocké hors de l'application). */
    @Column(length = 255)
    private String photo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    /** Suppression logique : un véhicule désactivé garde son historique. */
    @Column(nullable = false)
    private boolean actif = true;

    /** Un véhicule -> plusieurs opérations de maintenance (la plus récente d'abord). */
    @OneToMany(mappedBy = "vehicule")
    @OrderBy("dateOperation DESC, id DESC")
    private List<Maintenance> maintenances = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public Carburant getCarburant() { return carburant; }
    public void setCarburant(Carburant carburant) { this.carburant = carburant; }

    public Boite getBoite() { return boite; }
    public void setBoite(Boite boite) { this.boite = boite; }

    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }

    public BigDecimal getTarifJournalier() { return tarifJournalier; }
    public void setTarifJournalier(BigDecimal tarifJournalier) { this.tarifJournalier = tarifJournalier; }

    public int getKilometrage() { return kilometrage; }
    public void setKilometrage(int kilometrage) { this.kilometrage = kilometrage; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public StatutVehicule getStatut() { return statut; }
    public void setStatut(StatutVehicule statut) { this.statut = statut; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public List<Maintenance> getMaintenances() { return maintenances; }
    public void setMaintenances(List<Maintenance> maintenances) { this.maintenances = maintenances; }

    /** Texte pratique pour les listes et les messages : « Dacia Logan (12345-A-6) ». */
    public String getLibelle() {
        return marque + " " + modele + " (" + immatriculation + ")";
    }
}
