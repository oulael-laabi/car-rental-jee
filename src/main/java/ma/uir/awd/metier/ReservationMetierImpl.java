package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IReservationEquipementDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.EquipementDaoImpl;
import ma.uir.awd.dao.ReservationDaoImpl;
import ma.uir.awd.dao.ReservationEquipementDaoImpl;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.ReservationEquipement;
import ma.uir.awd.model.ReservationEquipementId;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

/** Règles métier du processus de réservation. */
public class ReservationMetierImpl implements IReservationMetier {
    private final IReservationDao reservationDao;
    private final IUtilisateurDao utilisateurDao;
    private final IEquipementDao equipementDao;
    private final IReservationEquipementDao detailDao;
    private final IVehiculeMetier vehiculeMetier;

    public ReservationMetierImpl() {
        this(new ReservationDaoImpl(), new UtilisateurDaoImpl(), new EquipementDaoImpl(),
                new ReservationEquipementDaoImpl(), new VehiculeMetierImpl());
    }

    public ReservationMetierImpl(IReservationDao reservationDao, IUtilisateurDao utilisateurDao,
            IEquipementDao equipementDao, IReservationEquipementDao detailDao,
            IVehiculeMetier vehiculeMetier) {
        this.reservationDao = reservationDao;
        this.utilisateurDao = utilisateurDao;
        this.equipementDao = equipementDao;
        this.detailDao = detailDao;
        this.vehiculeMetier = vehiculeMetier;
    }

    @Override
    public Reservation trouver(Long id) {
        return id == null ? null : reservationDao.findById(id);
    }

    @Override
    public List<Reservation> listerPourClient(Long idClient) {
        return reservationDao.findByClient(idClient);
    }

    @Override
    public List<Reservation> listerToutes() {
        return reservationDao.findAllWithDetails();
    }

    @Override
    public Reservation reserver(Long idClient, Long idVehicule, LocalDate debut,
            LocalDate fin, List<Long> idsEquipements) {
        if (idClient == null || idVehicule == null || debut == null || fin == null) {
            throw new MetierException("Le client, le véhicule et les deux dates sont obligatoires.");
        }
        if (debut.isBefore(LocalDate.now()) || fin.isBefore(debut)) {
            throw new MetierException("La période de réservation est invalide.");
        }

        Utilisateur client = utilisateurDao.findById(idClient);
        if (client == null || !client.isActif() || client.getRole() != Role.CLIENT) {
            throw new MetierException("Le compte client est introuvable ou inactif.");
        }

        // Cette méthode vérifie aussi l'état du véhicule et les conflits réservation/location.
        if (!vehiculeMetier.estDisponible(idVehicule, debut, fin)) {
            throw new MetierException("Ce véhicule n'est pas disponible sur la période choisie.");
        }
        Vehicule vehicule = vehiculeMetier.trouver(idVehicule);
        if (vehicule == null) {
            throw new MetierException("Véhicule introuvable.");
        }

        Set<Long> uniques = idsEquipements == null ? java.util.Collections.emptySet()
                : new LinkedHashSet<>(idsEquipements);
        java.util.Map<Long, Equipement> equipementsValides = new java.util.LinkedHashMap<>();
        for (Long idEquipement : uniques) {
            Equipement equipement = idEquipement == null ? null : equipementDao.findById(idEquipement);
            if (equipement == null) {
                throw new MetierException("Un équipement sélectionné n'existe plus.");
            }
            equipementsValides.put(idEquipement, equipement);
        }

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservationDao.save(reservation);

        for (Equipement equipement : equipementsValides.values()) {
            ReservationEquipement detail = new ReservationEquipement();
            detail.setId(new ReservationEquipementId(reservation.getId(), equipement.getId()));
            detail.setReservation(reservation);
            detail.setEquipement(equipement);
            detail.setPrixApplique(equipement.getPrixJournalier() == null
                    ? BigDecimal.ZERO : equipement.getPrixJournalier());
            detailDao.save(detail);
        }
        return reservation;
    }

    @Override
    public void annuler(Long idReservation, Long idClient) {
        Reservation reservation = idReservation == null ? null : reservationDao.findById(idReservation);
        if (reservation == null) throw new MetierException("Réservation introuvable.");
        if (reservation.getClient() == null || !reservation.getClient().getId().equals(idClient)) {
            throw new MetierException("Vous ne pouvez pas annuler la réservation d'un autre client.");
        }
        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new MetierException("Seule une réservation confirmée peut être annulée.");
        }
        if (LocalDate.now().isAfter(reservation.getDateDebut())) {
            throw new MetierException("Une réservation ne peut plus être annulée après sa date de début.");
        }
        reservation.setStatut(StatutReservation.ANNULEE);
        reservation.setDateAnnulation(LocalDateTime.now());
        reservationDao.update(reservation);
    }
}
