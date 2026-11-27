package ma.uir.awd.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/** Contrat de location créé au départ et complété au retour du véhicule. */
@Entity
@Table(name = "location")
public class Location implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_reservation", nullable = false, unique = true)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_agent", nullable = false)
    private Utilisateur agent;

    @Column(name = "date_depart", nullable = false)
    private LocalDateTime dateDepart;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    @Column(name = "date_retour_reelle")
    private LocalDateTime dateRetourReelle;

    @Column(name = "km_depart", nullable = false)
    private int kmDepart;

    @Column(name = "km_retour")
    private Integer kmRetour;

    @Column(name = "niveau_carburant_depart", nullable = false)
    private int niveauCarburantDepart;

    @Column(name = "niveau_carburant_retour")
    private Integer niveauCarburantRetour;

    @OneToOne(mappedBy = "location", fetch = FetchType.LAZY)
    private Facture facture;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public Utilisateur getAgent() { return agent; }
    public void setAgent(Utilisateur agent) { this.agent = agent; }
    public LocalDateTime getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDateTime dateDepart) { this.dateDepart = dateDepart; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }
    public LocalDateTime getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDateTime dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }
    public int getKmDepart() { return kmDepart; }
    public void setKmDepart(int kmDepart) { this.kmDepart = kmDepart; }
    public Integer getKmRetour() { return kmRetour; }
    public void setKmRetour(Integer kmRetour) { this.kmRetour = kmRetour; }
    public int getNiveauCarburantDepart() { return niveauCarburantDepart; }
    public void setNiveauCarburantDepart(int niveauCarburantDepart) { this.niveauCarburantDepart = niveauCarburantDepart; }
    public Integer getNiveauCarburantRetour() { return niveauCarburantRetour; }
    public void setNiveauCarburantRetour(Integer niveauCarburantRetour) { this.niveauCarburantRetour = niveauCarburantRetour; }
    public Facture getFacture() { return facture; }
    public void setFacture(Facture facture) { this.facture = facture; }
}
