# Guide de l'équipe

## Ce qui est en place

| Élément | Fichier(s) |
|---|---|
| Build Maven → `car-rental-jee.war` | `pom.xml` (Struts 6.4, Hibernate 5.6, MySQL, JSTL, jBCrypt, JUnit 5) |
| Configuration Hibernate | `src/main/resources/hibernate.cfg.xml` + `dao/HibernateUtil.java` (lit `db.properties`) |
| Une transaction par requête HTTP | `web/filter/HibernateSessionFilter.java` |
| Struts : packages par rôle | `src/main/resources/struts.xml` (`/`, `/admin`, `/agent`, `/client`) |
| Contrôle d'accès par rôle | `web/interceptor/AuthInterceptor.java` |
| Connexion / déconnexion (BCrypt + session) | `LoginAction`, `UtilisateurMetierImpl`, `views/auth/login.jsp` |
| Mise en page commune + CSS | `views/commun/header.jspf`, `footer.jspf`, `css/style.css` |
| Comptes de démo | `sql/comptes-demo.sql` (voir README) |
| **Exemple complet à copier** | CRUD des catégories (voir ci-dessous) |

## Démarrer

1. `cp src/main/resources/db.properties.example src/main/resources/db.properties` puis mettre vos identifiants.
2. Importer `sql/schema.sql` puis `sql/comptes-demo.sql`.
3. `mvn clean package`, déployer `target/car-rental-jee.war`.
4. Se connecter avec `admin@car-rental.ma` / `Admin123!` → menu « Catégories ».

## Ajouter une fonctionnalité : suivez le modèle « Catégorie »

| Couche | Exemple | Ce que vous créez |
|---|---|---|
| model | `model/Categorie.java` | `Vehicule.java` (+ ligne `<mapping class=...>` dans `hibernate.cfg.xml`) |
| dao | `ICategorieDao` / `CategorieDaoImpl` | `IVehiculeDao extends IGenericDao<Vehicule>` / `VehiculeDaoImpl extends GenericDaoImpl<Vehicule>` |
| metier | `ICategorieMetier` / `CategorieMetierImpl` | `IVehiculeMetier` / `VehiculeMetierImpl` |
| web | `web/action/admin/CategorieAction` | `web/action/agent/VehiculeAction` |
| vue | `views/admin/categories.jsp`, `categorie-form.jsp` | `views/agent/vehicules.jsp`... |
| config | actions `categories`, `categorieSave`... dans `struts.xml` | vos actions dans le package de votre rôle |

`IGenericDao` fournit déjà `findById`, `findAll`, `save`, `update`, `delete`. N'ajoutez que les requêtes spécifiques.

## Règles (vérifiées en soutenance)

- **Requêtes paramétrées uniquement** : `.setParameter("x", valeur)`, jamais `"... where x = '" + saisie + "'"`.
- **Règles métier dans `metier` uniquement** (conflits, facture, statuts, ML). L'action valide les saisies et appelle l'interface métier, rien d'autre.
- Une règle violée → `throw new MetierException("message pour l'utilisateur")` ; l'action fait `addActionError(e.getMessage())`.
- **Modification : ne changez pas l'entité chargée avant l'appel métier.** Dans `save()`, construisez un objet neuf (`new Xxx()` + `setId(id)` + les champs saisis) et passez-le à l'interface métier. Si l'action modifie l'entité chargée puis que le métier refuse (doublon...), Hibernate enregistre quand même la modification à la fin de la requête et l'utilisateur voit une erreur 500. Voir `CategorieAction.save()` et `VehiculeMetierImpl.enregistrer()`.
- **Validation serveur** de chaque formulaire : méthode `validateXxx()` dans l'action (ex. `validateSave()`), + un résultat `input` dans `struts.xml`.
- **Pas de scriptlet** (`<% ... %>`) dans les JSP : JSTL (`c:forEach`, `c:if`, `c:out`) et balises Struts (`s:form`, `s:fielderror`).
- Les DAO ne font **ni `beginTransaction` ni `commit`** : le filtre s'en charge. Toute la requête est annulée si une exception remonte.
- Classes CSS prêtes à l'emploi : `statut statut-DISPONIBLE|LOUE|MAINTENANCE`, `tr.en-retard`, `.prediction`.
- Une branche par fonctionnalité, PR vers `main` avec le modèle de PR.

## Bloc B : réutiliser la règle de disponibilité (déjà écrite)

La détection de conflits existe déjà dans `IVehiculeMetier` : `estDisponible(idVehicule, debut, fin)` renvoie `false` si le véhicule
est supprimé, en maintenance, ou déjà réservé ou loué un seul jour de la période (jours inclus ; réservations annulées ignorées ;
un retard prolonge l'occupation ; une location en cours occupe le véhicule au moins jusqu'à aujourd'hui).
Dans `ReservationMetierImpl`, appelez-la avant d'enregistrer : `if (!vehiculeMetier.estDisponible(...)) throw new MetierException(...)`.
La page de recherche (`/recherche`, `RechercheAction`) a un emplacement prévu pour le bouton « Réserver » dans `recherche.jsp`.
Quand l'entité `Reservation` sera mappée, remplacer le SQL natif de `VehiculeDaoImpl.SQL_OCCUPES` par du HQL.

## Associations Hibernate à mapper (schéma `sql/schema.sql`)

- `Vehicule` → `@ManyToOne Categorie` (colonne `id_categorie`) ; `@OneToMany(mappedBy) List<Maintenance>`
- `Maintenance` → `@ManyToOne Vehicule`
- `Reservation` → `@ManyToOne Utilisateur client`, `@ManyToOne Vehicule`
- `Reservation` ↔ `Equipement` : table `reservation_equipement` avec une colonne `prix_applique`.
  Une colonne en plus de deux clés → **entité d'association** `ReservationEquipement` (clé composite `@EmbeddedId`) plutôt qu'un simple `@ManyToMany`.
  Si vous voulez un `@ManyToMany` « pur » pour le barème, gardez le prix dans `Equipement` et retirez `prix_applique` : à décider ensemble.
- `Location` → `@OneToOne Reservation`, `@ManyToOne Utilisateur agent`
- `Facture` → `@OneToOne Location`
- Colonnes ENUM MySQL → `@Enumerated(EnumType.STRING)` ; dates → `LocalDate` / `LocalDateTime`.

## Changements du schéma (7 nov.)

- `utilisateur` : `date_naissance`, `date_permis` (features ML), `actif`
- `vehicule.actif` : suppression logique (un véhicule loué par le passé ne peut pas être supprimé physiquement)
- `reservation.date_annulation`
- nouvelle table `entrainement_ml` (métriques affichées à l'administrateur)
