package ma.uir.awd.metier.ml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

/** Entraînement Weka réel sur un historique synthétique où les jeunes conducteurs sont souvent en retard. */
class EntraineurRisqueRetardTest {

    @Test
    void apprendLeMotifEtBatLaBaseline() {
        EntraineurRisqueRetard.Resultat r = EntraineurRisqueRetard.entrainer(historique(1000));
        assertEquals(800, r.nbTrain);
        assertEquals(200, r.nbTest);
        assertEquals(0.5, r.aucBaseline, 1e-9);
        assertEquals(0.0, r.f1Baseline, 1e-9);
        assertTrue(r.aucModele > 0.7, "AUC trop faible : " + r.aucModele);
        assertTrue(r.f1Modele > r.f1Baseline);

        Caracteristiques jeune = Caracteristiques.de(reservation(LocalDate.of(2026, 3, 2), 21, 1));
        Caracteristiques experimente = Caracteristiques.de(reservation(LocalDate.of(2026, 3, 2), 45, 20));
        assertTrue(r.modele.probabilite(jeune) > r.modele.probabilite(experimente));
        assertNotNull(r.modele.predire(jeune).getNiveau());
    }

    @Test
    void categorieInconnueNeFaitPasPlanterLaPrediction() {
        EntraineurRisqueRetard.Resultat r = EntraineurRisqueRetard.entrainer(historique(300));
        Reservation res = reservation(LocalDate.of(2026, 3, 2), 30, 5);
        res.getVehicule().setCategorie(new Categorie("Catégorie créée après l'entraînement"));
        double p = r.modele.probabilite(Caracteristiques.de(res));
        assertTrue(p >= 0 && p <= 1);
    }

    @Test
    void refuseUnHistoriqueTropPetit() {
        assertThrows(MetierException.class, () -> EntraineurRisqueRetard.entrainer(historique(50)));
    }

    private static List<Location> historique(int n) {
        Random rng = new Random(42);
        List<Location> l = new ArrayList<>();
        LocalDate d = LocalDate.of(2024, 1, 1);
        for (int i = 0; i < n; i++) {
            int age = 19 + rng.nextInt(45);
            int permis = Math.max(0, Math.min(age - 18, rng.nextInt(20)));
            Reservation r = reservation(d.plusDays(i), age, permis);
            double p = age < 25 ? 0.7 : 0.03;
            Location loc = new Location();
            loc.setReservation(r);
            loc.setDateRetourPrevue(r.getDateFin());
            loc.setDateRetourReelle(r.getDateFin().plusDays(rng.nextDouble() < p ? 2 : 0).atTime(10, 0));
            l.add(loc);
        }
        return l;
    }

    private static Reservation reservation(LocalDate debut, int age, int anneesPermis) {
        Utilisateur c = new Utilisateur();
        c.setDateNaissance(debut.minusYears(age));
        c.setDatePermis(debut.minusYears(anneesPermis));
        Vehicule v = new Vehicule();
        v.setCategorie(new Categorie(age % 2 == 0 ? "SUV" : "Citadine"));
        v.setTarifJournalier(new BigDecimal("300"));
        Reservation r = new Reservation();
        r.setClient(c);
        r.setVehicule(v);
        r.setDateDebut(debut);
        r.setDateFin(debut.plusDays(3));
        return r;
    }
}
