# Plan de tests – Bloc B (Dina)

Les tests d'intégration seront exécutés sur MySQL et Tomcat après intégration des changements dans l'environnement du groupe.

## Préparation

1. Importer `sql/schema.sql`, puis `sql/seed.sql` dans MySQL.
2. Vérifier que `TAUX_TVA` et `TAUX_PENALITE_RETARD` existent dans `parametre`.
3. Configurer `db.properties` localement à partir de `db.properties.example`.
4. Démarrer Tomcat 9 et déployer le WAR construit avec JDK 17.
5. Utiliser un compte CLIENT, un compte AGENT et un compte ADMIN de la base de démonstration.

## B1 – Inscription

- Inscription valide d'un nouveau client de 18 ans ou plus.
- Refus d'un e-mail déjà utilisé.
- Refus d'un mot de passe de moins de 8 caractères ou d'une confirmation différente.
- Refus d'une date de naissance donnant moins de 18 ans.
- Refus d'une date de permis antérieure à la naissance ou dans le futur.
- Vérifier en base que le rôle est `CLIENT` et que le mot de passe est un hash BCrypt.

## B2/B3 – Réservation

- Rechercher des véhicules sur une période sans conflit.
- Créer une réservation sans équipement, puis avec plusieurs équipements.
- Vérifier les lignes `reservation` et `reservation_equipement`, y compris le prix historique `prix_applique`.
- Essayer de réserver le même véhicule sur une période qui chevauche une réservation confirmée : refus attendu.
- Essayer une période qui chevauche une location non encore retournée : refus attendu, même si la date de retour prévue est dépassée.
- Annuler une réservation confirmée : statut `ANNULEE` et date d'annulation renseignée.
- Vérifier qu'un client ne peut pas annuler la réservation d'un autre client ni une réservation déjà convertie.

## B4 – Départ

- Enregistrer le départ d'une réservation confirmée pendant sa période.
- Vérifier le contrat `location`, l'agent associé, le kilométrage et le carburant.
- Vérifier le passage de la réservation à `CONVERTIE` et du véhicule à `LOUE`.
- Vérifier le refus d'un carburant hors de 0–100, d'un kilométrage inférieur au dernier kilométrage connu, d'une réservation annulée ou déjà convertie.

## B5 – Retour et facture

- Enregistrer le retour avec un kilométrage supérieur ou égal au départ et un carburant entre 0 et 100.
- Vérifier la date réelle de retour, le kilométrage du véhicule et le statut `DISPONIBLE`.
- Vérifier le montant HT, les équipements, les pénalités, la TVA et le total.
- Tester un retour à l'heure et un retour en retard.
- Vérifier qu'une seconde facture ne peut pas être créée pour la même location.
- Vérifier qu'un agent ne peut pas clôturer une location affectée à un autre agent (l'administrateur peut intervenir).

## B6 – Historiques

- Le client ne voit que ses réservations et ses factures.
- L'agent ne voit que les locations qu'il a prises en charge.
- L'administrateur voit l'historique global et les réservations.
- Une location non retournée après la date prévue apparaît en rouge.

## Tests automatisés

`FactureMetierImplTest` couvre le calcul attendu : 3 jours × (100 MAD + 20 MAD d'équipement), 2 jours de retard à 10 %, puis 20 % de TVA, soit un total de 456,00 MAD. Le test d'intégration Hibernate/MySQL reste nécessaire pour valider les mappings et les requêtes HQL.
