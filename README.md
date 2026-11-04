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
- Hibernate (ORM)
- Struts 2 ou Servlets/JSP avec JSTL
- Smile ou Weka (ML)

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
   mysql -u <utilisateur> -p car_rental < sql/seed.sql
   ```

3. Compiler le projet :

   ```bash
   mvn clean package
   ```

4. Déployer le fichier `target/car-rental-jee.war` dans Tomcat, puis ouvrir `http://localhost:8080/car-rental-jee`.

## Comptes de démonstration

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@car-rental.ma | à compléter |
| Agent | agent@car-rental.ma | à compléter |
| Client | client@car-rental.ma | à compléter |

## Équipe

- OULA EL-LAABI
- DINA EL KETTANI
- RAYANE FITAH

## Organisation du dépôt

- `src/` : code source
- `sql/` : schéma et script de génération des données
- `docs/` : rapport technique et diagrammes