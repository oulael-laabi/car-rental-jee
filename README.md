# Car Rental Agency Management

Application web de gestion d'une agence de location de voitures, réalisée dans le cadre du projet semestriel *Advanced Web Development (JEE)*, 4e année, Université Internationale de Rabat (UIR), 2026/2027.

## Fonctionnalités

- **Authentification** sécurisée (mots de passe hachés avec BCrypt, sessions)
- **Trois rôles** : Administrateur, Agent (guichet) et Client
- **Gestion de flotte** : catalogue, statuts, maintenance, équipements, recherche avancée
- **Cycle de location** : réservation avec détection de conflits, départ, retour, facturation (TVA et pénalités)
- **Composant de machine learning** intégré à la couche métier, entraîné sur l'historique des locations

## Technologies

- JDK 17
- Maven
- Apache Tomcat 9
- MySQL
- Hibernate 5.6 (ORM)
- Struts 2 (6.4) avec JSP, JSTL et balises Struts
- Weka 3.8 (ML, exécuté dans la couche métier)

## Architecture

```
ma.uir.awd.web      Contrôleurs et vues (JSP, JSTL)
ma.uir.awd.metier   Interfaces et implémentations métier, dont le ML
ma.uir.awd.dao      Accès aux données (Hibernate)
ma.uir.awd.model    Entités
```

Chaque couche ne dépend que de l'interface de la couche inférieure.

## Prérequis

- JDK 17
- Maven 3.8 ou plus récent
- Apache Tomcat 9
- MySQL 8

## Installation

1. Copier le fichier de configuration et renseigner vos identifiants MySQL :

   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   ```

2. Créer la base et importer le schéma puis les données de test :

   ```bash
   mysql -u <utilisateur> -p < sql/schema.sql
   mysql -u <utilisateur> -p < sql/comptes-demo.sql
   mysql -u <utilisateur> -p car_rental < sql/seed.sql
   ```

   Photos des véhicules : les 36 images (Wikimedia Commons, crédits dans `sql/photos/CREDITS.md`) sont dans
   `sql/photos/` et `deploy.bat` les copie dans `%USERPROFILE%\car-rental-uploads`. Base déjà importée
   avant leur ajout : `mysql -u <utilisateur> -p < sql/photos-vehicules.sql` (sans relancer le seed).

3. Compiler le projet :

   ```bash
   mvn clean package
   ```

4. Déployer le fichier `target/car-rental-jee.war` dans Tomcat, puis ouvrir `http://localhost:8080/car-rental-jee` (adapter le port à votre Tomcat).

> **Base créée avant le Bloc C ?** Exécutez une fois `sql/maj-bloc-c.sql` (colonnes de métriques ML),
> ou ré-importez `sql/schema.sql` puis les données.

## Composant ML : risque de retard

- **Tâche** : classification. Probabilité qu'une réservation se termine par un retour en retard, affichée à l'agent au départ (page *Départs / retours*), toujours étiquetée « Prédiction ».
- **Données** : locations clôturées lues dans MySQL par le DAO (`ILocationDao.findClotureesPourApprentissage`), aucun fichier CSV.
- **Variables** (connues au départ) : âge et ancienneté du permis (valeur et logarithme), durée prévue, nombre d'équipements, tarif journalier, catégorie.
- **Évaluation** : découpage chronologique 80/20, AUC (métrique principale) et F1 de la classe « retard », comparés à la baseline « jamais en retard » (AUC 0,5, F1 0).
- **Persistance** : le modèle est enregistré dans `~/car-rental-ml/risque-retard.model` (ou `ml.dir` dans `db.properties`) et rechargé au démarrage. S'il n'existe pas, il est entraîné une fois, automatiquement, au démarrage de l'application (en arrière-plan). Une page agent n'entraîne jamais le modèle.
- **Administration** : page *Modèle ML* : métriques, vérification des motifs injectés par `sql/generate_seed.py`, coefficients, bouton « Ré-entraîner ».

## Comptes de démonstration

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@car-rental.ma | Admin123! |
| Agent | agent@car-rental.ma | Agent123! |
| Client | client@car-rental.ma | Client123! |

## Équipe

- OULA EL-LAABI
- DINA EL KETTANI
- RAYANE FITAH

## Organisation du dépôt

- `src/` : code source
- `sql/` : schéma et script de génération des données
- `docs/` : rapport technique, diagrammes et [guide de l'équipe](docs/GUIDE-EQUIPE.md)
