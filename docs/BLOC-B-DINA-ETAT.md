# Bloc B – Travail de Dina (état de l'implémentation)

Cette copie du projet contient l'implémentation des parcours B1 à B6. Elle n'est pas encore déclarée validée : le build Maven complet et les tests d'intégration MySQL/Tomcat restent à exécuter dans l'environnement du groupe.

## B1 – Inscription client
- Ajout de `InscriptionAction` et de la JSP `auth/inscription.jsp`.
- Routes Struts `inscription` et `inscrire`, lien depuis la page de connexion.
- Le rôle `CLIENT` est attribué côté serveur ; le formulaire ne permet pas de choisir un rôle.
- Validation métier : nom, prénom, e-mail, mot de passe d'au moins 8 caractères, date de naissance, date du permis, âge minimum de 18 ans et cohérence des dates.
- Mot de passe haché avec BCrypt ; vérification de l'e-mail déjà utilisé.

## B2 – Entités, DAO et métier
- Entités `Reservation`, `Location`, `Facture`, `ReservationEquipement`, `ReservationEquipementId`, `StatutReservation` et `Parametre`.
- Mappings ajoutés dans `hibernate.cfg.xml`.
- DAO et interfaces métier pour réservation, location, facture, détail d'équipement et paramètres.
- La réservation vérifie la disponibilité par `vehiculeMetier.estDisponible(...)`, vérifie le compte client et fige le prix journalier des équipements dans `prix_applique`.
- Requêtes SQL natives remplacées par HQL dans `VehiculeDaoImpl` et `EquipementDaoImpl`.
- La détection d'occupation bloque également une location qui n'a pas encore été retournée, même si la date de retour prévue est dépassée.

## B3 – Réservation en ligne
- Ajout du formulaire de réservation dans les cartes du catalogue.
- Le client peut sélectionner plusieurs équipements optionnels.
- Création de réservation avec contrôle de disponibilité dans la couche métier.
- Annulation d'une réservation confirmée par son propriétaire uniquement ; statut `ANNULEE` et date d'annulation renseignée.

## B4 – Départ du véhicule
- Action agent et formulaire de départ depuis les réservations confirmées.
- Contrôle de la période, du statut de réservation, du kilométrage et du carburant.
- Création de la location avec l'agent connecté, le kilométrage et le carburant au départ.
- Passage de la réservation à `CONVERTIE` et du véhicule à `LOUE`.

## B5 – Retour et facturation
- Formulaire de retour avec validation du kilométrage et du carburant.
- Enregistrement de la date réelle de retour et mise à jour du kilométrage du véhicule.
- Passage du véhicule à `DISPONIBLE`.
- Calcul de la facture à partir des tarifs enregistrés et des taux `TAUX_TVA` et `TAUX_PENALITE_RETARD` lus dans `parametre`.
- Calcul : jours facturés × (tarif véhicule + tarifs des équipements), pénalités de retard, TVA sur HT + pénalités, puis total arrondi à deux décimales.
- Une facture par location ; un agent ne peut clôturer que ses propres locations (l'administrateur peut intervenir).

## B6 – Historiques
- Le client consulte ses propres réservations et factures.
- L'agent consulte les locations qu'il a prises en charge.
- L'administrateur consulte les locations et réservations globales.
- Les locations non retournées après la date prévue sont mises en évidence en rouge.

## Décision de mapping importante
La table `reservation_equipement` contient `prix_applique`. Un `@ManyToMany` simple ne peut pas porter cette colonne supplémentaire. Le mapping utilise donc une entité d'association `ReservationEquipement` (deux `@ManyToOne` avec clé composite) pour écrire le prix historique. Une collection `@ManyToMany` en lecture seule est aussi exposée dans `Reservation` pour représenter directement la relation demandée. Ce mapping doit être vérifié avec MySQL réel avant validation finale.

## Vérifications déjà effectuées
- Compilation `javac` de toutes les classes Java du projet sauf le filtre Servlet (la dépendance Servlet est fournie par Tomcat et n'est pas embarquée dans le WAR) : réussie avec les bibliothèques présentes dans le WAR.
- Parsing XML de `struts.xml`, `hibernate.cfg.xml` et `web.xml` : réussi.
- Test manuel isolé du calcul de facture : résultat `360.00` HT, `20.00` pénalités, `76.00` TVA, `456.00` total pour le jeu d'essai.
- Un test JUnit `FactureMetierImplTest` a été ajouté.
- Le démarrage Hibernate/MySQL n'a pas pu être validé dans cet environnement : aucun serveur MySQL n'était accessible.
- Maven n'est pas installé dans cet environnement ; `mvn test` et `mvn package` restent à exécuter localement.

## Reste à faire
- Tests d'intégration complets sur MySQL et Tomcat 9, y compris le mapping `@ManyToMany` et toutes les requêtes HQL.
- Vérifier visuellement les formulaires et les historiques dans le navigateur.
- B7 : captures d'écran et rapport final après validation des tests.
- ML : à intégrer par le groupe selon le choix de tâche et les exigences du sujet.
