package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import ma.uir.awd.dao.IMaintenanceDao;
import ma.uir.awd.dao.MaintenanceDaoImpl;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

public class MaintenanceMetierImpl implements IMaintenanceMetier {

    private final IMaintenanceDao maintenanceDao;
    private final IVehiculeMetier vehiculeMetier;

    public MaintenanceMetierImpl() {
        this(new MaintenanceDaoImpl(), new VehiculeMetierImpl());
    }

    public MaintenanceMetierImpl(IMaintenanceDao maintenanceDao, IVehiculeMetier vehiculeMetier) {
        this.maintenanceDao = maintenanceDao;
        this.vehiculeMetier = vehiculeMetier;
    }

    @Override
    public List<Maintenance> historique(Long idVehicule) {
        trouverVehicule(idVehicule);
        return maintenanceDao.findByVehicule(idVehicule);
    }

    @Override
    public Maintenance enregistrer(Long idVehicule, Maintenance op) {
        Vehicule v = trouverVehicule(idVehicule);
        valider(op);
        op.setTypeOperation(op.getTypeOperation().trim());
        op.setVehicule(v);
        maintenanceDao.save(op);
        vehiculeMetier.mettreAJourKilometrage(idVehicule, op.getKilometrage());
        return op;
    }

    @Override
    public Maintenance terminer(Long idVehicule, Maintenance op) {
        Vehicule v = trouverVehicule(idVehicule);
        if (v.getStatut() != StatutVehicule.MAINTENANCE) {
            throw new MetierException(v.getLibelle() + " n'est pas en maintenance.");
        }
        Maintenance enregistree = enregistrer(idVehicule, op);
        vehiculeMetier.sortirDeMaintenance(idVehicule);
        return enregistree;
    }

    private Vehicule trouverVehicule(Long idVehicule) {
        Vehicule v = (idVehicule == null) ? null : vehiculeMetier.trouver(idVehicule);
        if (v == null) {
            throw new MetierException("Véhicule introuvable.");
        }
        return v;
    }

    private void valider(Maintenance op) {
        if (op.getDateOperation() == null) {
            throw new MetierException("La date de l'opération est obligatoire.");
        }
        if (op.getDateOperation().isAfter(LocalDate.now())) {
            throw new MetierException("La date de l'opération ne peut pas être dans le futur.");
        }
        if (op.getTypeOperation() == null || op.getTypeOperation().isBlank()) {
            throw new MetierException("Le type d'opération est obligatoire.");
        }
        if (op.getTypeOperation().trim().length() > 100) {
            throw new MetierException("Le type d'opération est limité à 100 caractères.");
        }
        if (op.getCout() == null || op.getCout().compareTo(BigDecimal.ZERO) < 0) {
            throw new MetierException("Le coût doit être positif ou nul.");
        }
        if (op.getKilometrage() < 0) {
            throw new MetierException("Le kilométrage ne peut pas être négatif.");
        }
    }
}
