package ma.uir.awd.web.action.admin;

import java.util.List;

import com.opensymphony.xwork2.ActionSupport;

import ma.uir.awd.metier.CategorieMetierImpl;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Categorie;

/**
 * CRUD des catégories (administrateur).
 * MODÈLE À COPIER pour les autres modules : l'action n'appelle que l'interface métier,
 * valide les saisies dans validate(), et affiche les MetierException comme erreurs.
 */
public class CategorieAction extends ActionSupport {

    private final ICategorieMetier categorieMetier = new CategorieMetierImpl();

    private List<Categorie> categories;
    private Long id;
    private String libelle;

    public String list() {
        categories = categorieMetier.lister();
        return SUCCESS;
    }

    public String edit() {
        if (id != null) {
            Categorie c = categorieMetier.trouver(id);
            if (c != null) {
                libelle = c.getLibelle();
            }
        }
        return INPUT;
    }

    /** Validation serveur : s'applique à save() (voir validateSave). */
    public void validateSave() {
        if (libelle == null || libelle.isBlank()) {
            addFieldError("libelle", "Le libellé est obligatoire.");
        } else if (libelle.trim().length() > 80) {
            addFieldError("libelle", "80 caractères maximum.");
        }
    }

    public String save() {
        if (id != null && categorieMetier.trouver(id) == null) {
            addActionError("Catégorie introuvable.");
            return INPUT;
        }
        // Objet neuf (avec l'id en cas de modification) : on ne modifie JAMAIS l'entité chargée avant l'appel
        // métier, sinon un refus (ex. doublon) laisserait Hibernate enregistrer quand même la modification.
        Categorie c = new Categorie();
        c.setId(id);
        c.setLibelle(libelle);
        try {
            categorieMetier.enregistrer(c);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            return INPUT;
        }
        return SUCCESS;
    }

    public String delete() {
        try {
            categorieMetier.supprimer(id);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            categories = categorieMetier.lister();
            return ERROR;
        }
        return SUCCESS;
    }

    public List<Categorie> getCategories() { return categories; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
}
