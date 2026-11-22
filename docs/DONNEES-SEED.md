# Données de test (seed) : historique de l'agence

Le sujet exige un historique d'au moins **2 ans et 1 000 locations**, construit avec des motifs volontaires
(saisonnalité, week-ends, profils de clients) et expliqué dans le rapport. Ce document donne le contenu,
la façon de l'importer, les motifs plantés et les contrôles effectués. Il peut être repris dans le rapport.

## Importer

> **Attention** : `seed.sql` REMPLACE toutes les données (catégories, véhicules, équipements, réservations,
> locations, factures, maintenance **et utilisateurs**). Les 3 comptes de démonstration sont recréés (id 1, 2, 3).

- phpMyAdmin : base `car_rental` → onglet **Importer** → `sql/seed.sql` (jeu de caractères utf-8).
- Ligne de commande : `mysql -u <utilisateur> -p car_rental < sql/seed.sql`

L'import prend moins d'une seconde et peut être refait autant de fois que nécessaire (même résultat).
Mots de passe : tous les agents ont `Agent123!` et tous les clients `Client123!`.

## Contenu

| Élément | Quantité |
|---|---|
| Période | 2 ans (730 jours) qui se terminent à la date de génération |
| Locations | **1 549** (1 537 terminées avec facture, 12 en cours dont 3 en retard) |
| Réservations | 1 729 (144 annulées, 36 à venir, le reste converti en location) |
| Véhicules | 36 dans 6 catégories (Citadine, Économique, Berline, SUV, Utilitaire, Luxe), 12 loués et 2 en maintenance à la date de fin |
| Clients | 281 (dont le compte de démo `client@car-rental.ma`, avec 22 locations), agents : 3 |
| Équipements | 5 (GPS, siège enfant, conducteur supplémentaire, siège rehausseur, Wi-Fi 4G), prix figés dans `reservation_equipement` |
| Maintenance | 299 opérations réparties sur la flotte |

## Formule de facture (identique à celle du métier)

```
jours        = max(1, date_fin - date_debut)
montant_ht   = jours × tarif_journalier + somme(prix_applique × jours)
jours_retard = max(0, jour du retour réel - date_retour_prevue)
penalites    = jours_retard × TAUX_PENALITE_RETARD × tarif_journalier
tva          = TAUX_TVA × (montant_ht + penalites)
total        = montant_ht + penalites + tva           (arrondis à 2 décimales)
```

## Motifs plantés et comment les retrouver

Chaque motif se vérifie avec une requête de `sql/verif-seed.sql` (section 3). Résultats pour le fichier fourni :

| Motif | Comment il est planté | Résultat observé |
|---|---|---|
| **Saisonnalité** | Facteur par mois : pic juillet-août, bosse en décembre, creux en hiver ; creux pendant le Ramadan, pics autour de l'Aïd et du Nouvel An | Locations par mois (janvier à décembre) : 85, 84, 67, 100, 139, 154, **223, 230**, 106, 112, 105, 144 |
| **Week-ends** | Facteur par jour de départ : vendredi et samedi fortement favorisés | Vendredi 316 et samedi 285 contre 156 à 210 les autres jours : 38,8 % des départs (28,6 % si c'était uniforme) |
| **Retards selon l'âge** | Probabilité de retard de 6 % ; +20 points sous 25 ans, +6 points de 25 à 29 ans | Moins de 25 ans : **32,8 %** ; 25 à 29 ans : 11,2 % ; 30 ans et plus : 9,1 % |
| **Retards selon le permis** | +12 points si le permis a moins de 2 ans | Moins de 2 ans : **30,6 %** ; 2 ans et plus : 11,1 % |
| **Retards selon la durée** | +6 points si la location dure 8 jours ou plus | À âge et permis comparables (30 ans et plus, permis de 2 ans et plus) : 13,5 % contre 7,3 % |
| **Catégories saisonnières** | SUV et luxe plus demandés en été et en décembre, utilitaires moins en août | Part des locations faites en été : Luxe 48,0 %, SUV 43,8 %, Citadine 41,2 %, Économique 37,6 %, Berline 34,5 %, Utilitaire 28,9 % |
| **Profils de clients** | 4 profils (JEUNE, FAMILLE, PRO, TOURISTE) avec leurs catégories, durées, jours de départ, saisons et équipements | Jeunes : citadines, 1 à 5 jours, week-ends ; familles : SUV, 3 à 14 jours, été ; professionnels : berlines et utilitaires, en semaine ; touristes : SUV et luxe, 5 à 21 jours, été |
| **Annulations** | 3 % + 0,2 point par jour d'avance (plafond 20 %) + 5 points chez les jeunes | Moins de 7 jours d'avance : 6,2 % ; 7 à 29 jours : 7,8 % ; 30 jours et plus : **12,9 %** |
| **Anomalies** | 1,2 % des locations ont un kilométrage de 550 à 900 km par jour (la normale est de 80 à 300) | 21 locations sur 1 537 dépassent 450 km par jour |

Le taux de retard global est de **14,0 %** (215 locations sur 1 537) : la classe « en retard » est minoritaire,
donc la précision seule est trompeuse pour le modèle de risque, il faut regarder le F1 ou l'AUC.

**Point à expliquer dans le rapport (effet de confusion).** Pris tel quel, le taux de retard des locations de 8 jours et plus
n'est pas plus élevé que celui des courtes, parce que les longues locations sont surtout faites par des familles et des touristes
de plus de 30 ans, rarement en retard. L'effet de la durée n'apparaît qu'à âge et permis comparables : un simple tableau
croisé le masque, un modèle ML peut l'isoler.

## Contrôles effectués

`sql/verif-seed.sql` (section 2) lance 19 contrôles d'intégrité : tous donnent **0 violation** sur le fichier fourni.
Principaux contrôles : aucun chevauchement de périodes sur un même véhicule (retards compris), aucune maintenance pendant une
location, chaque facture recalculée avec la formule ci-dessus, statuts des véhicules et des réservations cohérents avec les
locations en cours, clients majeurs avec un permis obtenu avant le départ, kilométrage qui ne recule jamais.

**Contrôle rapide que le motif est apprenable** (variables connues au départ : âge, ancienneté du permis, durée, mois, jour,
catégorie, tarif, nombre d'équipements ; découpe chronologique 80 % / 20 %, donc test sur des locations jamais vues) :

| Modèle | AUC | F1 (seuil 0,25) |
|---|---|---|
| Baseline « jamais en retard » | n/a | 0,00 |
| Régression logistique | 0,65 | 0,18 |
| Gradient boosting | **0,73** | **0,41** |

Les variables les plus importantes sont l'ancienneté du permis (0,36) et l'âge (0,28), c'est-à-dire les motifs plantés.
Ces chiffres viennent d'un essai rapide : le vrai modèle de l'équipe peut les améliorer et ses résultats sont à reporter
dans la table `entrainement_ml`.

## Régénérer

```
python sql/generate_seed.py                    # histoire qui se termine aujourd'hui
python sql/generate_seed.py --today 2026-11-22 # date fixe
python sql/generate_seed.py --base 2.2         # plus de demande (1,9 par défaut)
```

Python 3.8 ou plus, aucune bibliothèque à installer. La graine est fixée : même date, même fichier. Pour changer un motif
(probabilité de retard, profils, facteurs de saisonnalité), modifier les constantes en haut de `sql/generate_seed.py`
puis relancer. **Ne modifiez jamais `seed.sql` à la main.**
