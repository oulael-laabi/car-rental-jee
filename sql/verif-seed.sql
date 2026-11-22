-- ============================================================================
-- verif-seed.sql : vérifie que seed.sql respecte les règles du projet et montre les motifs plantés.
-- Lecture seule (aucune modification). Compatible MySQL 8 et MariaDB 10.2+.
-- Dans phpMyAdmin, exécutez les requêtes une par une (le résultat de la dernière s'affiche).
-- ============================================================================
USE car_rental;

-- ----------------------------------------------------------------------------
-- 1. VOLUMES (le sujet demande au moins 2 ans et 1 000 locations)
-- ----------------------------------------------------------------------------
SELECT (SELECT COUNT(*) FROM location)                                  AS locations,
       (SELECT COUNT(*) FROM location WHERE date_retour_reelle IS NOT NULL) AS terminees,
       (SELECT COUNT(*) FROM facture)                                   AS factures,
       (SELECT COUNT(*) FROM reservation)                               AS reservations,
       (SELECT COUNT(*) FROM vehicule)                                  AS vehicules,
       (SELECT COUNT(*) FROM utilisateur WHERE role = 'CLIENT')         AS clients,
       DATEDIFF((SELECT MAX(DATE(date_depart)) FROM location),
                (SELECT MIN(DATE(date_depart)) FROM location))          AS jours_d_historique;

-- ----------------------------------------------------------------------------
-- 2. CONTRÔLES D'INTÉGRITÉ : chaque ligne doit afficher 0 violation
-- ----------------------------------------------------------------------------
WITH periode AS (
    -- Période réellement occupée par chaque réservation non annulée (le retard prolonge l'occupation)
    SELECT r.id, r.id_vehicule, r.date_debut AS d0,
           GREATEST(r.date_fin, COALESCE(DATE(l.date_retour_reelle), r.date_fin)) AS d1
    FROM reservation r
    LEFT JOIN location l ON l.id_reservation = r.id
    WHERE r.statut <> 'ANNULEE'
),
calcul AS (
    SELECT f.id AS id_facture, f.montant_ht, f.tva, f.penalites, f.total,
           GREATEST(1, DATEDIFF(r.date_fin, r.date_debut)) AS jours,
           v.tarif_journalier AS tarif,
           GREATEST(0, DATEDIFF(DATE(l.date_retour_reelle), l.date_retour_prevue)) AS retard,
           COALESCE((SELECT SUM(re.prix_applique) FROM reservation_equipement re WHERE re.id_reservation = r.id), 0) AS prix_equip_jour
    FROM facture f
    JOIN location l    ON l.id = f.id_location
    JOIN reservation r ON r.id = l.id_reservation
    JOIN vehicule v    ON v.id = r.id_vehicule
),
attendu AS (
    SELECT c.*,
           ROUND(c.jours * c.tarif + c.jours * c.prix_equip_jour, 2) AS ht_att,
           ROUND(c.retard * (SELECT CAST(valeur AS DECIMAL(6,4)) FROM parametre WHERE cle = 'TAUX_PENALITE_RETARD') * c.tarif, 2) AS pen_att
    FROM calcul c
)
SELECT 'chevauchement de réservations sur un même véhicule' AS controle, COUNT(*) AS violations
FROM periode a JOIN periode b ON a.id_vehicule = b.id_vehicule AND a.id < b.id AND a.d0 <= b.d1 AND b.d0 <= a.d1
UNION ALL
SELECT 'maintenance pendant une location', COUNT(*)
FROM maintenance m JOIN periode p ON p.id_vehicule = m.id_vehicule AND m.date_operation BETWEEN p.d0 AND p.d1
UNION ALL
SELECT 'facture différente de la formule (HT, pénalités, TVA ou total)', COUNT(*)
FROM attendu a
WHERE ABS(a.montant_ht - a.ht_att) > 0.011
   OR ABS(a.penalites - a.pen_att) > 0.011
   OR ABS(a.tva - ROUND((SELECT CAST(valeur AS DECIMAL(6,4)) FROM parametre WHERE cle = 'TAUX_TVA') * (a.ht_att + a.pen_att), 2)) > 0.011
   OR ABS(a.total - (a.montant_ht + a.penalites + a.tva)) > 0.011
UNION ALL
SELECT 'location terminée sans facture', COUNT(*)
FROM location l LEFT JOIN facture f ON f.id_location = l.id
WHERE l.date_retour_reelle IS NOT NULL AND f.id IS NULL
UNION ALL
SELECT 'facture pour une location non terminée', COUNT(*)
FROM facture f JOIN location l ON l.id = f.id_location WHERE l.date_retour_reelle IS NULL
UNION ALL
SELECT 'véhicule LOUE sans location en cours', COUNT(*)
FROM vehicule v WHERE v.statut = 'LOUE' AND NOT EXISTS (
    SELECT 1 FROM location l JOIN reservation r ON r.id = l.id_reservation
    WHERE r.id_vehicule = v.id AND l.date_retour_reelle IS NULL)
UNION ALL
SELECT 'location en cours sur un véhicule non LOUE', COUNT(*)
FROM location l JOIN reservation r ON r.id = l.id_reservation JOIN vehicule v ON v.id = r.id_vehicule
WHERE l.date_retour_reelle IS NULL AND v.statut <> 'LOUE'
UNION ALL
SELECT 'réservation CONVERTIE sans location', COUNT(*)
FROM reservation r LEFT JOIN location l ON l.id_reservation = r.id WHERE r.statut = 'CONVERTIE' AND l.id IS NULL
UNION ALL
SELECT 'location dont la réservation n''est pas CONVERTIE', COUNT(*)
FROM location l JOIN reservation r ON r.id = l.id_reservation WHERE r.statut <> 'CONVERTIE'
UNION ALL
SELECT 'réservation CONFIRMEE déjà passée (jamais retirée ni annulée)', COUNT(*)
FROM reservation r WHERE r.statut = 'CONFIRMEE' AND r.date_debut <= (SELECT MAX(DATE(date_depart)) FROM location)
UNION ALL
SELECT 'ANNULEE sans date d''annulation (ou l''inverse)', COUNT(*)
FROM reservation WHERE (statut = 'ANNULEE') <> (date_annulation IS NOT NULL)
UNION ALL
SELECT 'client de moins de 18 ans au départ', COUNT(*)
FROM location l JOIN reservation r ON r.id = l.id_reservation JOIN utilisateur u ON u.id = r.id_client
WHERE TIMESTAMPDIFF(YEAR, u.date_naissance, l.date_depart) < 18
UNION ALL
SELECT 'permis obtenu après le départ, ou avant les 18 ans', COUNT(*)
FROM location l JOIN reservation r ON r.id = l.id_reservation JOIN utilisateur u ON u.id = r.id_client
WHERE u.date_permis > DATE(l.date_depart) OR u.date_permis < DATE_ADD(u.date_naissance, INTERVAL 18 YEAR)
UNION ALL
SELECT 'réservation créée avant le compte client', COUNT(*)
FROM reservation r JOIN utilisateur u ON u.id = r.id_client WHERE r.date_creation < u.date_creation
UNION ALL
SELECT 'départ avant la création de la réservation', COUNT(*)
FROM location l JOIN reservation r ON r.id = l.id_reservation WHERE l.date_depart < r.date_creation
UNION ALL
SELECT 'retour avant le départ, ou kilométrage qui recule', COUNT(*)
FROM location WHERE date_retour_reelle < date_depart OR km_retour < km_depart
UNION ALL
SELECT 'dates de réservation incohérentes (fin avant début)', COUNT(*)
FROM reservation WHERE date_fin < date_debut
UNION ALL
SELECT 'véhicule en maintenance avec une location en cours', COUNT(*)
FROM vehicule v JOIN reservation r ON r.id_vehicule = v.id JOIN location l ON l.id_reservation = r.id
WHERE v.statut = 'MAINTENANCE' AND l.date_retour_reelle IS NULL
UNION ALL
SELECT 'location sans agent de rôle AGENT', COUNT(*)
FROM location l JOIN utilisateur u ON u.id = l.id_agent WHERE u.role <> 'AGENT';

-- ----------------------------------------------------------------------------
-- 3. MOTIFS PLANTÉS (à expliquer dans le rapport, puis à retrouver avec le modèle ML)
-- ----------------------------------------------------------------------------

-- 3.1 Saisonnalité : locations par mois (pic en juillet-août, creux en hiver)
SELECT MONTH(l.date_depart) AS mois, COUNT(*) AS locations,
       REPEAT('#', ROUND(COUNT(*) / 10)) AS graphique
FROM location l GROUP BY MONTH(l.date_depart) ORDER BY mois;

-- 3.2 Week-ends : départs par jour de la semaine (vendredi et samedi dominants)
SELECT ELT(WEEKDAY(l.date_depart) + 1, 'lundi','mardi','mercredi','jeudi','vendredi','samedi','dimanche') AS jour_depart,
       COUNT(*) AS locations, REPEAT('#', ROUND(COUNT(*) / 10)) AS graphique
FROM location l GROUP BY WEEKDAY(l.date_depart) ORDER BY WEEKDAY(l.date_depart);

-- 3.3 Retards selon l'âge du conducteur au départ (le motif principal du modèle de risque)
SELECT CASE WHEN TIMESTAMPDIFF(YEAR, u.date_naissance, l.date_depart) < 25 THEN '1. moins de 25 ans'
            WHEN TIMESTAMPDIFF(YEAR, u.date_naissance, l.date_depart) < 30 THEN '2. 25 à 29 ans'
            ELSE '3. 30 ans et plus' END AS age,
       COUNT(*) AS locations,
       SUM(DATE(l.date_retour_reelle) > l.date_retour_prevue) AS en_retard,
       ROUND(100 * AVG(DATE(l.date_retour_reelle) > l.date_retour_prevue), 1) AS pct_retard
FROM location l JOIN reservation r ON r.id = l.id_reservation JOIN utilisateur u ON u.id = r.id_client
WHERE l.date_retour_reelle IS NOT NULL
GROUP BY age ORDER BY age;

-- 3.4 Retards selon l'ancienneté du permis
SELECT CASE WHEN TIMESTAMPDIFF(YEAR, u.date_permis, l.date_depart) < 2 THEN 'permis de moins de 2 ans'
            ELSE 'permis de 2 ans et plus' END AS anciennete_permis,
       COUNT(*) AS locations,
       ROUND(100 * AVG(DATE(l.date_retour_reelle) > l.date_retour_prevue), 1) AS pct_retard
FROM location l JOIN reservation r ON r.id = l.id_reservation JOIN utilisateur u ON u.id = r.id_client
WHERE l.date_retour_reelle IS NOT NULL
GROUP BY anciennete_permis;

-- 3.5 Retards selon la durée prévue, À ÂGE ET PERMIS COMPARABLES (conducteurs de 30 ans et plus, permis de 2 ans et plus).
-- Attention : sans cette restriction l'effet de la durée est masqué, car les longues locations sont surtout
-- faites par des familles et des touristes de plus de 30 ans, qui sont peu en retard. Un modèle ML doit isoler
-- cet effet ; un simple tableau croisé le cache (effet de confusion, ou paradoxe de Simpson).
SELECT CASE WHEN DATEDIFF(r.date_fin, r.date_debut) >= 8 THEN '8 jours et plus' ELSE 'moins de 8 jours' END AS duree,
       COUNT(*) AS locations,
       ROUND(100 * AVG(DATE(l.date_retour_reelle) > l.date_retour_prevue), 1) AS pct_retard
FROM location l JOIN reservation r ON r.id = l.id_reservation JOIN utilisateur u ON u.id = r.id_client
WHERE l.date_retour_reelle IS NOT NULL
  AND TIMESTAMPDIFF(YEAR, u.date_naissance, l.date_depart) >= 30
  AND TIMESTAMPDIFF(YEAR, u.date_permis, l.date_depart) >= 2
GROUP BY duree;

-- 3.6 Part des locations faites en été (juin à août), par catégorie. Pour comparaison : toutes catégories confondues ≈ 39 %.
-- Les SUV et le luxe montent en été, les utilitaires (clientèle professionnelle) baissent.
SELECT c.libelle AS categorie,
       SUM(MONTH(l.date_depart) IN (6,7,8))     AS ete,
       SUM(MONTH(l.date_depart) NOT IN (6,7,8)) AS hors_ete,
       ROUND(100 * AVG(MONTH(l.date_depart) IN (6,7,8)), 1) AS pct_en_ete
FROM location l JOIN reservation r ON r.id = l.id_reservation JOIN vehicule v ON v.id = r.id_vehicule
JOIN categorie c ON c.id = v.id_categorie
GROUP BY c.libelle ORDER BY pct_en_ete DESC;

-- 3.7 Annulations selon le délai de réservation
SELECT CASE WHEN DATEDIFF(r.date_debut, DATE(r.date_creation)) < 7  THEN '1. moins de 7 jours à l''avance'
            WHEN DATEDIFF(r.date_debut, DATE(r.date_creation)) < 30 THEN '2. 7 à 29 jours à l''avance'
            ELSE '3. 30 jours et plus à l''avance' END AS delai,
       COUNT(*) AS reservations,
       ROUND(100 * AVG(r.statut = 'ANNULEE'), 1) AS pct_annulees
FROM reservation r GROUP BY delai ORDER BY delai;

-- 3.8 Anomalies de kilométrage : kilomètres par jour de location (quelques valeurs aberrantes)
SELECT SUM((l.km_retour - l.km_depart) / GREATEST(1, DATEDIFF(DATE(l.date_retour_reelle), DATE(l.date_depart))) > 450) AS locations_anormales,
       COUNT(*) AS locations_terminees,
       ROUND(AVG((l.km_retour - l.km_depart) / GREATEST(1, DATEDIFF(DATE(l.date_retour_reelle), DATE(l.date_depart)))), 0) AS km_par_jour_moyen
FROM location l WHERE l.date_retour_reelle IS NOT NULL;
