-- Mise à jour d'une base car_rental créée AVANT le Bloc C (inutile si schema.sql vient d'être importé).
-- Ajoute les colonnes de métriques du modèle ML à la table entrainement_ml.
USE car_rental;
ALTER TABLE entrainement_ml
    MODIFY metrique VARCHAR(30) NOT NULL,
    ADD COLUMN f1_modele        DECIMAL(8,4) NULL AFTER score_baseline,
    ADD COLUMN f1_baseline      DECIMAL(8,4) NULL AFTER f1_modele,
    ADD COLUMN precision_modele DECIMAL(8,4) NULL AFTER f1_baseline,
    ADD COLUMN rappel_modele    DECIMAL(8,4) NULL AFTER precision_modele,
    ADD COLUMN seuil            DECIMAL(8,4) NULL AFTER rappel_modele,
    ADD COLUMN taux_retard_test DECIMAL(8,4) NULL AFTER seuil,
    ADD COLUMN decoupage        VARCHAR(150) NULL AFTER taux_retard_test;
