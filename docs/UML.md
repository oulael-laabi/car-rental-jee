# Diagrammes UML

Le sujet demande un diagramme de classes avec **les entités, la couche DAO et la couche métier**. Ce dossier en contient quatre,
générés à partir du code réel du projet (`src/main/java/ma/uir/awd`). Les fichiers sont dans `docs/uml/` :
chaque diagramme existe en `.puml` (source modifiable), `.png` (pour le rapport) et `.svg` (qui reste net à n'importe quelle taille).

| Fichier | Contenu |
|---|---|
| `00-architecture` | Vue d'ensemble : les 4 packages (web, metier, dao, model) et qui appelle qui |
| `01-entites` | Les entités, leurs attributs, les associations avec leurs multiplicités, les énumérations |
| `02-dao` | `IGenericDao<T>`, les interfaces `I...Dao`, les implémentations `...DaoImpl`, `GenericDaoImpl<T>`, `HibernateUtil` |
| `03-metier` | Les interfaces `I...Metier`, les implémentations `...MetierImpl` avec les DAO dont elles dépendent, `MetierException` |

![Architecture](uml/00-architecture.png)

## Comment lire les couleurs

- **Classe pleine** : déjà écrite dans le code.
- **Classe grise** : à écrire (bloc B : `Reservation`, `Location`, `Facture` et leurs DAO et services ; composant ML). Elle est dessinée
  d'après `sql/schema.sql` et le guide de l'équipe, pour que le diagramme montre l'application complète.
- **Texte vert** (diagramme des entités) : colonne ajoutée au schéma le 7 novembre (`utilisateur.date_naissance`, `date_permis`, `actif`,
  `vehicule.actif`, `reservation.date_annulation`). La bordure verte de `EntrainementMl` signale la table ajoutée.

![Entités](uml/01-entites.png)

## Points à connaître pour la soutenance

- **Many-to-many** : `Reservation` et `Equipement` sont reliées par la classe d'association `ReservationEquipement`, qui porte
  `prixApplique` (le prix figé au moment de la réservation). Si le groupe choisit un `@ManyToMany` « pur » sans cette colonne, ce
  diagramme est à ajuster (voir le guide de l'équipe).
- **One-to-many / many-to-one** : `Categorie` 1 → * `Vehicule`, `Vehicule` 1 → * `Maintenance`, `Vehicule` 1 → * `Reservation`.
- **Une couche ne voit que l'interface de la couche du dessous** : les actions Struts appellent `IVehiculeMetier`, jamais
  `VehiculeMetierImpl` ; les services appellent `IVehiculeDao`. L'implémentation est créée par le constructeur par défaut (voir la note
  du diagramme d'architecture), et un second constructeur accepte une interface, ce qui permet de tester un service avec un faux DAO.
- **Règles de gestion uniquement dans `metier`** : conflits de réservation (`estDisponible`), statuts des véhicules, validations,
  facture, ML. Les actions valident la saisie et affichent les `MetierException`.
- **Pas de transaction dans les DAO** : `HibernateSessionFilter` ouvre une transaction par requête HTTP.

![DAO](uml/02-dao.png)

![Métier](uml/03-metier.png)

## Dans le rapport

Insérer les images `.png` (de préférence sur une page en paysage, en pleine largeur) ou les `.svg` si votre traitement de texte les accepte.
Le diagramme `01-entites` sert de « diagramme de classes des entités » et les deux autres répondent à « DAO » et « couche métier ».
Pour le **schéma de la base de données**, la vue *Designer* de phpMyAdmin (base `car_rental`, onglet *More*, puis *Designer*) en donne une
capture exacte des 11 tables.

## Mettre à jour les diagrammes

Quand les classes du bloc B et du ML seront écrites :

1. Dans les fichiers `.puml`, retirer `<<aVenir>>` des classes concernées (elles deviennent pleines) et corriger les attributs ou les méthodes
   si le code final diffère du schéma.
2. Régénérer les images, avec Java (le JDK 17 du projet convient) et le fichier `plantuml-<version>.jar` téléchargé sur
   <https://github.com/plantuml/plantuml/releases> (nécessite aussi Graphviz) :

   ```
   java -jar plantuml.jar -tpng docs/uml/*.puml
   java -jar plantuml.jar -tsvg docs/uml/*.puml
   ```

   Autre possibilité sans rien installer : coller le contenu d'un `.puml` sur <https://www.plantuml.com/plantuml> et télécharger l'image,
   ou utiliser l'extension « PlantUML » de VS Code.
3. Si votre diagramme fait en cours est différent (autre notation, autre outil), gardez-le et reportez-y : les couches DAO et métier,
   les colonnes vertes, et les classes ajoutées depuis.
