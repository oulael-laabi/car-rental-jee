package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.dao.VehiculeDaoImpl;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

public class VehiculeMetierImpl implements IVehiculeMetier {

    private final IVehiculeDao vehiculeDao;

    public VehiculeMetierImpl() {
        this(new VehiculeDaoImpl());
    }

    public VehiculeMetierImpl(IVehiculeDao vehiculeDao) {
        this.vehiculeDao = vehiculeDao;
    }

    @Override
    public List<Vehicule> lister() {
        return vehiculeDao.findActifs();
    }

    @Override
    public Vehicule trouver(Long id) {
        return vehiculeDao.findById(id);
    }

    @Override
    public Vehicule enregistrer(Vehicule v) {
        if (v.getCategorie() == null) {
            throw new MetierException("La catégorie est obligatoire.");
        }
        if (estVide(v.getMarque()) || estVide(v.getModele()) || estVide(v.getImmatriculation())) {
            throw new MetierException("La marque, le modèle et l'immatriculation sont obligatoires.");
        }
        if (v.getCarburant() == null || v.getBoite() == null) {
            throw new MetierException("Le carburant et la boîte de vitesses sont obligatoires.");
        }
        if (v.getNbPlaces() < 1 || v.getNbPlaces() > 9) {
            throw new MetierException("Le nombre de places doit être compris entre 1 et 9.");
        }
        if (v.getTarifJournalier() == null || v.getTarifJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new MetierException("Le tarif journalier doit être positif ou nul.");
        }
        if (v.getKilometrage() < 0) {
            throw new MetierException("Le kilométrage ne peut pas être négatif.");
        }

        v.setMarque(v.getMarque().trim());
        v.setModele(v.getModele().trim());
        v.setImmatriculation(v.getImmatriculation().trim().toUpperCase());

        Vehicule existant = vehiculeDao.findByImmatriculation(v.getImmatriculation());
        if (existant != null && !existant.getId().equals(v.getId())) {
            throw new MetierException("L'immatriculation « " + v.getImmatriculation() + " » est déjà utilisée.");
        }

        if (v.getId() == null) {
            v.setStatut(StatutVehicule.DISPONIBLE);
            v.setActif(true);
            vehiculeDao.save(v);
            return v;
        }

        // Modification : on copie les champs modifiables sur le véhicule enregistré, APRÈS toutes les
        // vérifications. Le statut et l'état actif ne sont jamais touchés par une modification.
        Vehicule cible = vehiculeDao.findById(v.getId());
        if (cible == null) {
            throw new MetierException("Véhicule introuvable.");
        }
        if (!cible.isActif()) {
            throw new MetierException("Ce véhicule a été supprimé : modification impossible.");
        }
        if (cible != v) {
            cible.setCategorie(v.getCategorie());
            cible.setMarque(v.getMarque());
            cible.setModele(v.getModele());
            cible.setImmatriculation(v.getImmatriculation());
            cible.setCarburant(v.getCarburant());
            cible.setBoite(v.getBoite());
            cible.setNbPlaces(v.getNbPlaces());
            cible.setTarifJournalier(v.getTarifJournalier());
            cible.setKilometrage(v.getKilometrage());
            cible.setPhoto(v.getPhoto());
        }
        return vehiculeDao.update(cible);
    }

    @Override
    public void desactiver(Long id) {
        Vehicule v = charger(id);
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new MetierException("Impossible de supprimer " + v.getLibelle()
                    + " : le véhicule est actuellement loué.");
        }
        // TODO (bloc B) : refuser aussi s'il existe des réservations confirmées à venir.
        v.setActif(false);
        vehiculeDao.update(v);
    }

    @Override
    public void mettreEnMaintenance(Long id) {
        Vehicule v = charger(id);
        if (!v.isActif()) {
            throw new MetierException("Ce véhicule a été supprimé.");
        }
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new MetierException(v.getLibelle() + " est actuellement loué : "
                    + "attendez son retour avant de le mettre en maintenance.");
        }
        if (v.getStatut() == StatutVehicule.MAINTENANCE) {
            throw new MetierException(v.getLibelle() + " est déjà en maintenance.");
        }
        // TODO (bloc B) : avertir ou refuser s'il existe des réservations confirmées à venir.
        v.setStatut(StatutVehicule.MAINTENANCE);
        vehiculeDao.update(v);
    }

    @Override
    public void sortirDeMaintenance(Long id) {
        Vehicule v = charger(id);
        if (v.getStatut() != StatutVehicule.MAINTENANCE) {
            throw new MetierException(v.getLibelle() + " n'est pas en maintenance.");
        }
        v.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeDao.update(v);
    }

    @Override
    public void marquerLoue(Long id) {
        Vehicule v = charger(id);
        if (!v.isActif() || v.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new MetierException(v.getLibelle() + " n'est pas disponible (statut : " + v.getStatut() + ").");
        }
        v.setStatut(StatutVehicule.LOUE);
        vehiculeDao.update(v);
    }

    @Override
    public void marquerDisponible(Long id) {
        Vehicule v = charger(id);
        if (v.getStatut() != StatutVehicule.LOUE) {
            throw new MetierException(v.getLibelle() + " n'est pas loué (statut : " + v.getStatut() + ").");
        }
        v.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeDao.update(v);
    }

    @Override
    public void mettreAJourKilometrage(Long id, int kilometrage) {
        Vehicule v = charger(id);
        if (kilometrage > v.getKilometrage()) {
            v.setKilometrage(kilometrage);
            vehiculeDao.update(v);
        }
    }

    @Override
    public List<Vehicule> rechercher(CritereRecherche c) {
        verifier(c);
        Set<Long> occupes = Collections.emptySet();
        if (c.aUnePeriode()) {
            occupes = vehiculeDao.findIdsOccupes(c.getDebut(), c.getFin(), LocalDate.now());
        }
        return vehiculeDao.rechercher(c, occupes);
    }

    @Override
    public boolean estDisponible(Long idVehicule, LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new MetierException("Les dates de début et de fin sont obligatoires.");
        }
        if (fin.isBefore(debut)) {
            throw new MetierException("La date de fin doit être égale ou postérieure à la date de début.");
        }
        Vehicule v = (idVehicule == null) ? null : vehiculeDao.findById(idVehicule);
        if (v == null || !v.isActif() || v.getStatut() == StatutVehicule.MAINTENANCE) {
            return false;
        }
        return !vehiculeDao.estOccupe(idVehicule, debut, fin, LocalDate.now());
    }

    /** Cohérence des critères de recherche. */
    private void verifier(CritereRecherche c) {
        if ((c.getDebut() == null) != (c.getFin() == null)) {
            throw new MetierException("Indiquez la date de début ET la date de fin, ou aucune des deux.");
        }
        if (c.aUnePeriode()) {
            if (c.getDebut().isBefore(LocalDate.now())) {
                throw new MetierException("La date de début ne peut pas être dans le passé.");
            }
            if (c.getFin().isBefore(c.getDebut())) {
                throw new MetierException("La date de fin doit être égale ou postérieure à la date de début.");
            }
        }
        if ((c.getPrixMin() != null && c.getPrixMin().signum() < 0)
                || (c.getPrixMax() != null && c.getPrixMax().signum() < 0)) {
            throw new MetierException("Les prix doivent être positifs ou nuls.");
        }
        if (c.getPrixMin() != null && c.getPrixMax() != null && c.getPrixMin().compareTo(c.getPrixMax()) > 0) {
            throw new MetierException("Le prix minimum dépasse le prix maximum.");
        }
    }

    private Vehicule charger(Long id) {
        Vehicule v = (id == null) ? null : vehiculeDao.findById(id);
        if (v == null) {
            throw new MetierException("Véhicule introuvable.");
        }
        return v;
    }

    private static boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}
