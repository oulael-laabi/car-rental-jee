package ma.uir.awd.metier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.LocationDaoImpl;
import ma.uir.awd.dao.ReservationDaoImpl;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

/** Règles métier du départ, du retour et du suivi des locations. */
public class LocationMetierImpl implements ILocationMetier {
    private final ILocationDao locationDao;
    private final IReservationDao reservationDao;
    private final IUtilisateurDao utilisateurDao;
    private final IVehiculeMetier vehiculeMetier;
    private final IFactureMetier factureMetier;

    public LocationMetierImpl() {
        this(new LocationDaoImpl(), new ReservationDaoImpl(), new UtilisateurDaoImpl(),
                new VehiculeMetierImpl(), new FactureMetierImpl());
    }
    public LocationMetierImpl(ILocationDao locationDao) {
        this(locationDao, new ReservationDaoImpl(), new UtilisateurDaoImpl(),
                new VehiculeMetierImpl(), new FactureMetierImpl());
    }
    public LocationMetierImpl(ILocationDao locationDao, IReservationDao reservationDao,
            IUtilisateurDao utilisateurDao, IVehiculeMetier vehiculeMetier, IFactureMetier factureMetier) {
        this.locationDao = locationDao;
        this.reservationDao = reservationDao;
        this.utilisateurDao = utilisateurDao;
        this.vehiculeMetier = vehiculeMetier;
        this.factureMetier = factureMetier;
    }

    @Override public Location trouver(Long id) { return id == null ? null : locationDao.findById(id); }
    @Override public List<Location> listerPourAgent(Long idAgent) { return locationDao.findByAgent(idAgent); }
    @Override public List<Location> listerToutes() { return locationDao.findAllWithDetails(); }
    @Override public List<Location> listerEnCours() { return locationDao.findEnCours(); }

    @Override public Location demarrer(Long idReservation, Long idAgent, int kmDepart, int carburantDepart) {
        Reservation reservation = idReservation == null ? null : reservationDao.findById(idReservation);
        if (reservation == null) throw new MetierException("Réservation introuvable.");
        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new MetierException("Cette réservation n'est pas confirmée ou a déjà été convertie.");
        }
        if (locationDao.findByReservation(idReservation) != null) {
            throw new MetierException("Une location existe déjà pour cette réservation.");
        }
        Utilisateur agent = idAgent == null ? null : utilisateurDao.findById(idAgent);
        if (agent == null || !agent.isActif() || (agent.getRole() != Role.AGENT && agent.getRole() != Role.ADMIN)) {
            throw new MetierException("Agent connecté introuvable ou inactif.");
        }
        LocalDate aujourdHui = LocalDate.now();
        if (aujourdHui.isBefore(reservation.getDateDebut()) || aujourdHui.isAfter(reservation.getDateFin())) {
            throw new MetierException("Le départ doit être effectué pendant la période de réservation.");
        }
        Vehicule vehicule = reservation.getVehicule();
        if (kmDepart < vehicule.getKilometrage()) {
            throw new MetierException("Le kilométrage de départ ne peut pas être inférieur au dernier kilométrage connu (" + vehicule.getKilometrage() + " km).");
        }
        verifierCarburant(carburantDepart);
        vehiculeMetier.marquerLoue(vehicule.getId());
        vehiculeMetier.mettreAJourKilometrage(vehicule.getId(), kmDepart);

        Location location = new Location();
        location.setReservation(reservation);
        location.setAgent(agent);
        location.setDateDepart(LocalDateTime.now());
        location.setDateRetourPrevue(reservation.getDateFin());
        location.setKmDepart(kmDepart);
        location.setNiveauCarburantDepart(carburantDepart);
        locationDao.save(location);
        reservation.setStatut(StatutReservation.CONVERTIE);
        reservationDao.update(reservation);
        return location;
    }

    @Override public Location enregistrerRetour(Long idLocation, Long idAgent, boolean administrateur, int kmRetour, int carburantRetour) {
        Location location = idLocation == null ? null : locationDao.findById(idLocation);
        if (location == null) throw new MetierException("Location introuvable.");
        if (!administrateur && (location.getAgent() == null || !location.getAgent().getId().equals(idAgent))) {
            throw new MetierException("Vous ne pouvez enregistrer le retour que d'une location que vous avez prise en charge.");
        }
        if (location.getDateRetourReelle() != null) throw new MetierException("Cette location a déjà été clôturée.");
        if (kmRetour < location.getKmDepart()) throw new MetierException("Le kilométrage de retour doit être supérieur ou égal au kilométrage de départ.");
        verifierCarburant(carburantRetour);
        location.setDateRetourReelle(LocalDateTime.now());
        location.setKmRetour(kmRetour);
        location.setNiveauCarburantRetour(carburantRetour);
        locationDao.update(location);
        Long idVehicule = location.getReservation().getVehicule().getId();
        vehiculeMetier.mettreAJourKilometrage(idVehicule, kmRetour);
        vehiculeMetier.marquerDisponible(idVehicule);
        factureMetier.generer(location);
        return location;
    }

    private void verifierCarburant(int niveau) {
        if (niveau < 0 || niveau > 100) throw new MetierException("Le niveau de carburant doit être compris entre 0 et 100 %.");
    }
}
