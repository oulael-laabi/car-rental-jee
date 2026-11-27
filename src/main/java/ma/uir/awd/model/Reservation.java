package ma.uir.awd.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/** Réservation d'un véhicule par un client pour une période donnée. */
@Entity
@Table(name = "reservation")
public class Reservation implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_client", nullable = false)
    private Utilisateur client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_vehicule", nullable = false)
    private Vehicule vehicule;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut = StatutReservation.CONFIRMEE;

    @Column(name = "date_creation", insertable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_annulation")
    private LocalDateTime dateAnnulation;

    /** Détails de prix figé par équipement. */
    @OneToMany(mappedBy = "reservation", fetch = FetchType.LAZY)
    private List<ReservationEquipement> detailsEquipements = new ArrayList<>();

    /**
     * Vue directe de la relation plusieurs-à-plusieurs demandée dans le sujet.
     * Les colonnes de jointure sont en lecture seule ici : l'écriture et le prix
     * historique sont gérés par ReservationEquipement.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "reservation_equipement",
        joinColumns = @JoinColumn(name = "id_reservation", insertable = false, updatable = false),
        inverseJoinColumns = @JoinColumn(name = "id_equipement", insertable = false, updatable = false))
    private Set<Equipement> equipements = new HashSet<>();

    @OneToOne(mappedBy = "reservation", fetch = FetchType.LAZY)
    private Location location;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Utilisateur getClient() { return client; }
    public void setClient(Utilisateur client) { this.client = client; }
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public LocalDateTime getDateAnnulation() { return dateAnnulation; }
    public void setDateAnnulation(LocalDateTime dateAnnulation) { this.dateAnnulation = dateAnnulation; }
    public List<ReservationEquipement> getDetailsEquipements() { return detailsEquipements; }
    public void setDetailsEquipements(List<ReservationEquipement> detailsEquipements) { this.detailsEquipements = detailsEquipements; }
    public Set<Equipement> getEquipements() { return equipements; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
}
