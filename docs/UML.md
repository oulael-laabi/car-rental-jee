# Diagrammes UML

Le sujet demande un diagramme de classes avec **les entités, la couche DAO et la couche métier**. Ce dossier en contient cinq, plus le schéma de la base de données,
générés à partir du code réel du projet (`src/main/java/ma/uir/awd`). Les fichiers sont dans `docs/uml/` :
chaque diagramme existe en `.puml` (source modifiable), `.png` (pour le rapport) et `.svg` (qui reste net à n'importe quelle taille).

| Fichier | Contenu |
|---|---|
| `00-architecture` | Vue d'ensemble : les 4 packages (web, metier, dao, model) et qui appelle qui |
| `01-entites` | Les entités, leurs attributs, les associations avec leurs multiplicités, les énumérations |
| `02-dao` | `IGenericDao<T>`, les interfaces `I...Dao`, les implémentations `...DaoImpl`, `GenericDaoImpl<T>`, `HibernateUtil` |
| `03-metier` | Les interfaces `I...Metier`, les implémentations `...MetierImpl` avec les DAO dont elles dépendent, `MetierException` |
| `05-schema-bd` | Le schéma de la base MySQL `car_rental` : les 11 tables, leurs colonnes et types, clés primaires et étrangères (d'après `sql/schema.sql`) |
| `04-ml` | Le composant ML (risque de retard) : `IRisqueRetardMetier`, le package `metier.ml` (Weka), les DAO qu'il lit, le fichier du modèle et les actions qui l'appellent |

![Architecture](uml/00-architecture.png)

## État

Les diagrammes décrivent le code final (blocs A, B et C, mis à jour le 19 décembre 2026) : toutes les classes dessinées existent
dans `src/main/java/ma/uir/awd`, avec leurs vraies signatures. Les classes sont regroupées par domaine
(flotte ; réservations, locations, factures ; utilisateurs, paramètres, statistiques, ML).

![Entités](uml/01-entites.png)

## Points à connaître pour la soutenance

- **Many-to-many** : `Reservation.equipements` est un `@ManyToMany` sur la table `reservation_equipement` (colonnes de jointure en
  lecture seule). L'écriture passe par l'entité d'association `ReservationEquipement` (clé composite `@EmbeddedId`), qui fige le prix
  du jour dans `prixApplique` : la facture ne change pas si le prix de l'équipement change ensuite.
- **One-to-many / many-to-one** : `Categorie` 1 → * `Vehicule`, `Vehicule` 1 → * `Maintenance`, `Vehicule` 1 → * `Reservation`.
- **Une couche ne voit que l'interface de la couche du dessous** : les actions Struts appellent `IVehiculeMetier`, jamais
  `VehiculeMetierImpl` ; les services appellent `IVehiculeDao`. L'implémentation est créée par le constructeur par défaut (voir la note
  du diagramme d'architecture), et un second constructeur accepte une interface, ce qui permet de tester un service avec un faux DAO.
- **Règles de gestion uniquement dans `metier`** : conflits de réservation (`estDisponible`), statuts des véhicules, validations,
  facture, ML. Les actions valident la saisie et affichent les `MetierException`.
- **Pas de transaction dans les DAO** : `HibernateSessionFilter` ouvre une transaction par requête HTTP.

![DAO](uml/02-dao.png)

![Métier](uml/03-metier.png)

![ML](uml/04-ml.png)

![Schéma de la base](uml/05-schema-bd.png)

## Dans le rapport

Insérer les images `.png` (de préférence sur une page en paysage, en pleine largeur) ou les `.svg` si votre traitement de texte les accepte.
Le diagramme `01-entites` sert de « diagramme de classes des entités », `02-dao` et `03-metier` répondent à « DAO » et « couche métier », et `04-ml` illustre la section ML.
Le **schéma de la base de données** demandé par le sujet est `05-schema-bd` (tables MySQL), à distinguer de `01-entites` (classes Java).

## Mettre à jour les diagrammes

Si le code change, modifier le `.puml` concerné puis régénérer les images avec Java (le JDK 17 du projet convient) et
`plantuml.jar` (<https://github.com/plantuml/plantuml/releases>). L'option `-Playout=smetana` évite d'installer Graphviz :

```
java -jar plantuml.jar -Playout=smetana -tpng docs/uml/*.puml
java -jar plantuml.jar -Playout=smetana -tsvg docs/uml/*.puml
```

Autre possibilité : l'extension « PlantUML » de VS Code.
