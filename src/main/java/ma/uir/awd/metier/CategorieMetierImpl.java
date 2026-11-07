package ma.uir.awd.metier;

import java.util.List;

import ma.uir.awd.dao.CategorieDaoImpl;
import ma.uir.awd.dao.ICategorieDao;
import ma.uir.awd.model.Categorie;

public class CategorieMetierImpl implements ICategorieMetier {

    // Dépend de l'INTERFACE du DAO, pas de son implémentation
    private final ICategorieDao categorieDao;

    public CategorieMetierImpl() {
        this(new CategorieDaoImpl());
    }

    public CategorieMetierImpl(ICategorieDao categorieDao) {
        this.categorieDao = categorieDao;
    }

    @Override
    public List<Categorie> lister() {
        return categorieDao.findAll();
    }

    @Override
    public Categorie trouver(Long id) {
        return categorieDao.findById(id);
    }

    @Override
    public Categorie enregistrer(Categorie categorie) {
        String libelle = categorie.getLibelle().trim();
        Categorie existante = categorieDao.findByLibelle(libelle);
        if (existante != null && !existante.getId().equals(categorie.getId())) {
            throw new MetierException("La catégorie « " + libelle + " » existe déjà.");
        }
        categorie.setLibelle(libelle);
        if (categorie.getId() == null) {
            categorieDao.save(categorie);
            return categorie;
        }
        return categorieDao.update(categorie);
    }

    @Override
    public void supprimer(Long id) {
        Categorie categorie = categorieDao.findById(id);
        if (categorie == null) {
            throw new MetierException("Catégorie introuvable.");
        }
        if (categorieDao.countVehicules(id) > 0) {
            throw new MetierException("Impossible de supprimer « " + categorie.getLibelle()
                    + " » : des véhicules utilisent cette catégorie.");
        }
        categorieDao.delete(categorie);
    }
}
