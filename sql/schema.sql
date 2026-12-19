-- Schéma de la base car_rental (MySQL 8, InnoDB, utf8mb4)
CREATE DATABASE IF NOT EXISTS car_rental
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE car_rental;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS facture;
DROP TABLE IF EXISTS location;
DROP TABLE IF EXISTS reservation_equipement;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS equipement;
DROP TABLE IF EXISTS maintenance;
DROP TABLE IF EXISTS vehicule;
DROP TABLE IF EXISTS categorie;
DROP TABLE IF EXISTS utilisateur;
DROP TABLE IF EXISTS parametre;
DROP TABLE IF EXISTS entrainement_ml;
SET FOREIGN_KEY_CHECKS = 1;

-- Utilisateurs (administrateur, agent, client)
CREATE TABLE utilisateur (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    prenom        VARCHAR(100) NOT NULL,
    email         VARCHAR(190) NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(100) NOT NULL,            -- hash BCrypt (60 caractères)
    role          ENUM('ADMIN', 'AGENT', 'CLIENT') NOT NULL,
    telephone     VARCHAR(30),
    date_naissance DATE NULL,                        -- clients : âge du conducteur (feature ML)
    date_permis    DATE NULL,                        -- clients : ancienneté du permis (feature ML)
    actif         BOOLEAN NOT NULL DEFAULT TRUE,     -- désactivation au lieu de suppression
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Catégories de véhicules
CREATE TABLE categorie (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Véhicules
CREATE TABLE vehicule (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_categorie     BIGINT NOT NULL,
    marque           VARCHAR(60) NOT NULL,
    modele           VARCHAR(60) NOT NULL,
    immatriculation  VARCHAR(20) NOT NULL UNIQUE,
    carburant        ENUM('ESSENCE', 'DIESEL', 'HYBRIDE', 'ELECTRIQUE') NOT NULL,
    boite            ENUM('MANUELLE', 'AUTOMATIQUE') NOT NULL,
    nb_places        TINYINT UNSIGNED NOT NULL,
    tarif_journalier DECIMAL(10,2) NOT NULL,
    kilometrage      INT UNSIGNED NOT NULL DEFAULT 0,
    photo            VARCHAR(255),
    statut           ENUM('DISPONIBLE', 'LOUE', 'MAINTENANCE') NOT NULL DEFAULT 'DISPONIBLE',
    actif            BOOLEAN NOT NULL DEFAULT TRUE,  -- suppression logique (le véhicule garde son historique)
    CONSTRAINT fk_vehicule_categorie FOREIGN KEY (id_categorie) REFERENCES categorie(id),
    CONSTRAINT ck_vehicule_tarif CHECK (tarif_journalier >= 0),
    CONSTRAINT ck_vehicule_places CHECK (nb_places BETWEEN 1 AND 9),
    INDEX idx_vehicule_statut (statut)
) ENGINE=InnoDB;

-- Historique de maintenance
CREATE TABLE maintenance (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_vehicule     BIGINT NOT NULL,
    date_operation  DATE NOT NULL,
    type_operation  VARCHAR(100) NOT NULL,
    cout            DECIMAL(10,2) NOT NULL DEFAULT 0,
    kilometrage     INT UNSIGNED NOT NULL,
    CONSTRAINT fk_maintenance_vehicule FOREIGN KEY (id_vehicule) REFERENCES vehicule(id),
    CONSTRAINT ck_maintenance_cout CHECK (cout >= 0),
    INDEX idx_maintenance_vehicule (id_vehicule, date_operation)
) ENGINE=InnoDB;

-- Équipements optionnels (GPS, siège enfant, conducteur supplémentaire...)
CREATE TABLE equipement (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    libelle         VARCHAR(100) NOT NULL UNIQUE,
    prix_journalier DECIMAL(10,2) NOT NULL,
    CONSTRAINT ck_equipement_prix CHECK (prix_journalier >= 0)
) ENGINE=InnoDB;

-- Réservations
CREATE TABLE reservation (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_client     BIGINT NOT NULL,
    id_vehicule   BIGINT NOT NULL,
    date_debut    DATE NOT NULL,
    date_fin      DATE NOT NULL,
    statut        ENUM('CONFIRMEE', 'ANNULEE', 'CONVERTIE') NOT NULL DEFAULT 'CONFIRMEE',
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    date_annulation DATETIME NULL,
    CONSTRAINT fk_reservation_client FOREIGN KEY (id_client) REFERENCES utilisateur(id),
    CONSTRAINT fk_reservation_vehicule FOREIGN KEY (id_vehicule) REFERENCES vehicule(id),
    CONSTRAINT ck_reservation_dates CHECK (date_fin >= date_debut),
    INDEX idx_reservation_periode (id_vehicule, date_debut, date_fin)
) ENGINE=InnoDB;

-- Association plusieurs-à-plusieurs réservation <-> équipement
CREATE TABLE reservation_equipement (
    id_reservation BIGINT NOT NULL,
    id_equipement  BIGINT NOT NULL,
    prix_applique  DECIMAL(10,2) NOT NULL,   -- prix figé au moment de la réservation
    PRIMARY KEY (id_reservation, id_equipement),
    CONSTRAINT fk_resequip_reservation FOREIGN KEY (id_reservation) REFERENCES reservation(id) ON DELETE CASCADE,
    CONSTRAINT fk_resequip_equipement FOREIGN KEY (id_equipement) REFERENCES equipement(id)
) ENGINE=InnoDB;

-- Locations (contrat créé au départ, complété au retour)
CREATE TABLE location (
    id                       BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_reservation           BIGINT NOT NULL UNIQUE,
    id_agent                 BIGINT NOT NULL,
    date_depart              DATETIME NOT NULL,
    date_retour_prevue       DATE NOT NULL,
    date_retour_reelle       DATETIME NULL,
    km_depart                INT UNSIGNED NOT NULL,
    km_retour                INT UNSIGNED NULL,
    niveau_carburant_depart  TINYINT UNSIGNED NOT NULL,   -- en pourcentage (0 à 100)
    niveau_carburant_retour  TINYINT UNSIGNED NULL,
    CONSTRAINT fk_location_reservation FOREIGN KEY (id_reservation) REFERENCES reservation(id),
    CONSTRAINT fk_location_agent FOREIGN KEY (id_agent) REFERENCES utilisateur(id),
    CONSTRAINT ck_location_carburant_depart CHECK (niveau_carburant_depart <= 100),
    CONSTRAINT ck_location_carburant_retour CHECK (niveau_carburant_retour IS NULL OR niveau_carburant_retour <= 100),
    INDEX idx_location_agent (id_agent),
    INDEX idx_location_retour (date_retour_prevue, date_retour_reelle)
) ENGINE=InnoDB;

-- Factures (une par location)
CREATE TABLE facture (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_location   BIGINT NOT NULL UNIQUE,
    montant_ht    DECIMAL(12,2) NOT NULL,
    tva           DECIMAL(12,2) NOT NULL,
    penalites     DECIMAL(12,2) NOT NULL DEFAULT 0,
    total         DECIMAL(12,2) NOT NULL,
    date_emission DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_facture_location FOREIGN KEY (id_location) REFERENCES location(id)
) ENGINE=InnoDB;

-- Paramètres globaux (modifiables par l'administrateur)
CREATE TABLE parametre (
    cle    VARCHAR(50) PRIMARY KEY,
    valeur VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

INSERT INTO parametre (cle, valeur) VALUES
    ('TAUX_TVA', '0.20'),
    ('TAUX_PENALITE_RETARD', '0.10');   -- pourcentage du tarif journalier par jour de retard

-- Historique des entraînements du modèle ML (affiché à l'administrateur)
CREATE TABLE entrainement_ml (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    date_execution  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tache           VARCHAR(100) NOT NULL,          -- ex. 'RISQUE_RETARD'
    algorithme      VARCHAR(100) NOT NULL,
    metrique        VARCHAR(30) NOT NULL,           -- métrique principale, ex. 'AUC'
    score_modele    DECIMAL(8,4) NOT NULL,
    score_baseline  DECIMAL(8,4) NOT NULL,
    f1_modele       DECIMAL(8,4) NULL,              -- F1 de la classe « retard » au seuil choisi
    f1_baseline     DECIMAL(8,4) NULL,
    precision_modele DECIMAL(8,4) NULL,
    rappel_modele   DECIMAL(8,4) NULL,
    seuil           DECIMAL(8,4) NULL,              -- probabilité à partir de laquelle le risque est « élevé »
    taux_retard_test DECIMAL(8,4) NULL,             -- part réelle des retards dans le jeu de test
    decoupage       VARCHAR(150) NULL,              -- description du découpage apprentissage / test
    nb_train        INT UNSIGNED NOT NULL,
    nb_test         INT UNSIGNED NOT NULL,
    chemin_modele   VARCHAR(255) NOT NULL
) ENGINE=InnoDB;
