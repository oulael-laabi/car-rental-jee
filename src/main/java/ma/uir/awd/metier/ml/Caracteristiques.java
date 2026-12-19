package ma.uir.awd.metier.ml;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Utilisateur;

/**
 * Caractéristiques (features) d'une réservation, connues AU MOMENT DU DÉPART.
 *
 * Une seule méthode d'extraction sert à l'apprentissage ET à la prédiction : le modèle voit
 * exactement les mêmes variables dans les deux cas. Rien de ce qui n'est connu qu'au retour
 * (date de retour réelle, kilométrage, carburant, pénalités) n'est utilisé : ce serait une fuite
 * de la réponse dans les données.
 */
public final class Caracteristiques implements Serializable {

    /** Âge du conducteur (années, décimal) à la date de début ; NaN si inconnu. */
    public final double age;
    /** Ancienneté du permis (années, décimal) à la date de début ; NaN si inconnue. */
    public final double anciennetePermis;
    /** Durée prévue en jours (date de fin - date de début, au moins 1). */
    public final double dureePrevue;
    public final double nbEquipements;
    public final double tarifJournalier;
    /** Mois de début, 1 à 12 (non utilisé par le modèle : sans effet mesuré). */
    public final int mois;
    /** Jour de la semaine du début, 1 (lundi) à 7 (dimanche) ; sert de témoin dans la vérification des motifs. */
    public final int jourSemaine;
    /** Libellé de la catégorie du véhicule ; null si inconnu. */
    public final String categorie;

    private Caracteristiques(double age, double anciennetePermis, double dureePrevue, double nbEquipements,
            double tarifJournalier, int mois, int jourSemaine, String categorie) {
        this.age = age;
        this.anciennetePermis = anciennetePermis;
        this.dureePrevue = dureePrevue;
        this.nbEquipements = nbEquipements;
        this.tarifJournalier = tarifJournalier;
        this.mois = mois;
        this.jourSemaine = jourSemaine;
        this.categorie = categorie;
    }

    public static Caracteristiques de(Reservation r) {
        LocalDate debut = r.getDateDebut();
        Utilisateur client = r.getClient();
        double age = client == null ? Double.NaN : annees(client.getDateNaissance(), debut);
        double permis = client == null ? Double.NaN : annees(client.getDatePermis(), debut);
        double duree = Math.max(1, ChronoUnit.DAYS.between(debut, r.getDateFin()));
        int nbEquipements = r.getDetailsEquipements() == null ? 0 : r.getDetailsEquipements().size();
        double tarif = r.getVehicule() == null || r.getVehicule().getTarifJournalier() == null
                ? Double.NaN : r.getVehicule().getTarifJournalier().doubleValue();
        String categorie = r.getVehicule() == null || r.getVehicule().getCategorie() == null
                ? null : r.getVehicule().getCategorie().getLibelle();
        return new Caracteristiques(age, permis, duree, nbEquipements, tarif,
                debut.getMonthValue(), debut.getDayOfWeek().getValue(), categorie);
    }

    /** Étiquette à prédire : le véhicule est-il rendu après la date de retour prévue ? */
    public static boolean estEnRetard(Location l) {
        return l.getDateRetourReelle() != null
                && l.getDateRetourReelle().toLocalDate().isAfter(l.getDateRetourPrevue());
    }

    public boolean departWeekEnd() {
        return jourSemaine >= DayOfWeek.SATURDAY.getValue();
    }

    private static double annees(LocalDate depuis, LocalDate a) {
        if (depuis == null || a == null) return Double.NaN;
        return ChronoUnit.DAYS.between(depuis, a) / 365.25;
    }
}
