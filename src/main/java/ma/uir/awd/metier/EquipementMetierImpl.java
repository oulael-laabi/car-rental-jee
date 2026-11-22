package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.util.List;

import ma.uir.awd.dao.EquipementDaoImpl;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.model.Equipement;

public class EquipementMetierImpl implements IEquipementMetier {

    private final IEquipementDao equipementDao;

    public EquipementMetierImpl() {
        this(new EquipementDaoImpl());
    }

    public EquipementMetierImpl(IEquipementDao equipementDao) {
        this.equipementDao = equipementDao;
    }

    @Override
    public List<Equipement> lister() {
        return equipementDao.findAll();
    }

    @Override
    public Equipement trouver(Long id) {
        return equipementDao.findById(id);
    }

    @Override
    public Equipement enregistrer(Equipement e) {
        if (e.getLibelle() == null || e.getLibelle().isBlank()) {
            throw new MetierException("Le libellé est obligatoire.");
        }
        String libelle = e.getLibelle().trim();
        if (libelle.length() > 100) {
            throw new MetierException("Le libellé est limité à 100 caractères.");
        }
        if (e.getPrixJournalier() == null || e.getPrixJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new MetierException("Le prix par jour doit être positif ou nul.");
        }
        Equipement existant = equipementDao.findByLibelle(libelle);
        if (existant != null && !existant.getId().equals(e.getId())) {
            throw new MetierException("L'équipement « " + libelle + " » existe déjà.");
        }
        e.setLibelle(libelle);
        if (e.getId() == null) {
            equipementDao.save(e);
            return e;
        }
        return equipementDao.update(e);
    }

    @Override
    public void supprimer(Long id) {
        Equipement e = (id == null) ? null : equipementDao.findById(id);
        if (e == null) {
            throw new MetierException("Équipement introuvable.");
        }
        if (equipementDao.countUtilisations(id) > 0) {
            throw new MetierException("Impossible de supprimer « " + e.getLibelle()
                    + " » : cet équipement est utilisé dans des réservations.");
        }
        equipementDao.delete(e);
    }
}
