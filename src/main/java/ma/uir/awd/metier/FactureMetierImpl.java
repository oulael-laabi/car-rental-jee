package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import ma.uir.awd.dao.FactureDaoImpl;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.IParametreDao;
import ma.uir.awd.dao.ParametreDaoImpl;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.ReservationEquipement;

/** Calcul centralisé de la facture selon les taux stockés dans parametre. */
public class FactureMetierImpl implements IFactureMetier {
    private final IFactureDao factureDao;
    private final IParametreDao parametreDao;

    public FactureMetierImpl() { this(new FactureDaoImpl(), new ParametreDaoImpl()); }
    public FactureMetierImpl(IFactureDao factureDao) { this(factureDao, new ParametreDaoImpl()); }
    public FactureMetierImpl(IFactureDao factureDao, IParametreDao parametreDao) {
        this.factureDao = factureDao;
        this.parametreDao = parametreDao;
    }

    @Override public Facture trouver(Long id) { return id == null ? null : factureDao.findById(id); }
    @Override public Facture trouverPourLocation(Long idLocation) {
        return idLocation == null ? null : factureDao.findByLocation(idLocation);
    }

    @Override public Facture generer(Location location) {
        if (location == null || location.getReservation() == null || location.getDateRetourReelle() == null) {
            throw new MetierException("La location doit être retournée avant de générer sa facture.");
        }
        if (factureDao.findByLocation(location.getId()) != null) {
            throw new MetierException("Une facture existe déjà pour cette location.");
        }
        long jours = Math.max(1L, ChronoUnit.DAYS.between(
                location.getReservation().getDateDebut(), location.getReservation().getDateFin()));
        BigDecimal tarif = location.getReservation().getVehicule().getTarifJournalier();
        BigDecimal prixEquipementsParJour = BigDecimal.ZERO;
        for (ReservationEquipement detail : location.getReservation().getDetailsEquipements()) {
            if (detail.getPrixApplique() != null) prixEquipementsParJour = prixEquipementsParJour.add(detail.getPrixApplique());
        }
        BigDecimal montantHt = tarif.add(prixEquipementsParJour).multiply(BigDecimal.valueOf(jours));
        long joursRetard = Math.max(0L, ChronoUnit.DAYS.between(
                location.getDateRetourPrevue(), location.getDateRetourReelle().toLocalDate()));
        BigDecimal tauxPenalite = lireTaux("TAUX_PENALITE_RETARD");
        BigDecimal penalites = tarif.multiply(tauxPenalite).multiply(BigDecimal.valueOf(joursRetard));
        BigDecimal tva = montantHt.add(penalites).multiply(lireTaux("TAUX_TVA"));

        Facture facture = new Facture();
        facture.setLocation(location);
        facture.setMontantHt(arrondir(montantHt));
        facture.setPenalites(arrondir(penalites));
        facture.setTva(arrondir(tva));
        facture.setTotal(arrondir(montantHt.add(penalites).add(tva)));
        factureDao.save(facture);
        return facture;
    }

    private BigDecimal lireTaux(String cle) {
        String valeur = parametreDao.findValeur(cle);
        if (valeur == null) throw new MetierException("Le paramètre " + cle + " est absent de la base.");
        try {
            BigDecimal taux = new BigDecimal(valeur);
            if (taux.signum() < 0) throw new NumberFormatException();
            return taux;
        } catch (NumberFormatException e) {
            throw new MetierException("Le paramètre " + cle + " doit être un nombre positif ou nul.");
        }
    }
    private BigDecimal arrondir(BigDecimal montant) { return montant.setScale(2, RoundingMode.HALF_UP); }
}
