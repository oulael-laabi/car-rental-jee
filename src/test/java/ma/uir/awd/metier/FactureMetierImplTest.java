package ma.uir.awd.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.IParametreDao;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.ReservationEquipement;
import ma.uir.awd.model.Vehicule;

class FactureMetierImplTest {

    @Test
    void calculeLocationEquipementsPenalitesEtTva() {
        FakeFactureDao factureDao = new FakeFactureDao();
        IParametreDao parametres = parametres("0.20", "0.10");
        FactureMetierImpl metier = new FactureMetierImpl(factureDao, parametres);

        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2026, 1, 1));
        reservation.setDateFin(LocalDate.of(2026, 1, 4)); // 3 jours
        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(new BigDecimal("100.00"));
        reservation.setVehicule(vehicule);
        ReservationEquipement gps = new ReservationEquipement();
        gps.setPrixApplique(new BigDecimal("20.00"));
        reservation.setDetailsEquipements(List.of(gps));

        Location location = new Location();
        location.setId(10L);
        location.setReservation(reservation);
        location.setDateRetourPrevue(LocalDate.of(2026, 1, 4));
        location.setDateRetourReelle(LocalDateTime.of(2026, 1, 6, 10, 0)); // 2 jours de retard

        Facture facture = metier.generer(location);

        assertEquals(new BigDecimal("360.00"), facture.getMontantHt());
        assertEquals(new BigDecimal("20.00"), facture.getPenalites());
        assertEquals(new BigDecimal("76.00"), facture.getTva());
        assertEquals(new BigDecimal("456.00"), facture.getTotal());
        assertEquals(facture, factureDao.saved);
    }

    @Test
    void refuseDeFacturerUneLocationPasEncoreRetournee() {
        Location location = new Location();
        location.setReservation(new Reservation());
        FactureMetierImpl metier = new FactureMetierImpl(new FakeFactureDao(), parametres("0.20", "0.20"));
        assertThrows(MetierException.class, () -> metier.generer(location));
    }

    private static IParametreDao parametres(String tva, String penalite) {
        return new IParametreDao() {
            @Override public String findValeur(String cle) { return "TAUX_TVA".equals(cle) ? tva : penalite; }
            @Override public void enregistrerValeur(String cle, String valeur) { }
        };
    }

    private static final class FakeFactureDao implements IFactureDao {
        private Facture saved;
        @Override public Facture findById(Long id) { return null; }
        @Override public List<Facture> findAll() { return List.of(); }
        @Override public void save(Facture facture) { saved = facture; }
        @Override public Facture update(Facture facture) { return facture; }
        @Override public void delete(Facture facture) { }
        @Override public Facture findByLocation(Long idLocation) { return null; }
    }
}
