# Rapport technique — Car Rental Agency Management
**Riva Rent | Université Internationale de Rabat | 4A Advanced Web Development (JEE) | 2026–2027**

Auteur : Saad Kaddoum (compléter les autres membres le cas échéant).
Version : projet phases 1 à 5 ; rapport à finaliser après la démonstration réelle.

## 1. Objectif et périmètre
Application de gestion d'une agence de location : catalogue public, comptes
et réservation client, remise/retour et flotte agent, supervision admin.
Un classificateur prédit le risque de retour tardif au moment de la remise.
Les données de formation sont les locations historiques de la base.

| Phase | Livraison |
|---|---|
| 1 — Conception | MVC, couches, règles et modèle de données |
| 2 — Persistance et métier | Entités JPA, DAO Hibernate, métier, transaction, validation |
| 3 — Web | Actions Struts, contrôles d'accès, JSP, CSS, JS, photos |
| 4 — ML | CART/Tribuo, seed, entrainement, évaluation, persistance et prédiction |
| 5 — Bonus | Portage flotte Spring Boot + Spring Data JPA, distinct du WAR |

## 2. Choix techniques et architecture
JDK 17, Maven, Struts 2 6.10.0, Hibernate 5.6.15.Final, JDBC MySQL, Tomcat 9,
BCrypt, Tribuo 4.3.2, Chart.js, JSP et tags Struts. Le prototype est nommé Riva Rent.
La couche MVC gère les requêtes : le filtre Struts intercepte une URL et exécute
l'Action déclarée dans struts.xml. L'Action valide les entrées et appelle une
interface métier. Le métier applique les règles et appelle des interfaces DAO.
Le DAO implémente la persistance Hibernate et HQL paramétré. JSP lit le ValueStack ;
aucun scriptlet, aucune requête SQL dans la vue. Services assemble les dépendances
au démarrage ; les DTO évitent l'affectation arbitraire des entités.

```mermaid
flowchart TD
    A[Browser HTML CSS JS] --> B[StrutsPrepareAndExecuteFilter]
    B --> C[AccesInterceptor + Action]
    C --> D[Interface Métier]
    D --> E[Implémentation Métier]
    E --> F[Interface DAO]
    F --> G[DAO Hibernate / HQL]
    G --> H[(MySQL)]
    E --> I[Tribuo CART]
    C --> J[JSP / tags Struts]
    J --> A
```

### Diagramme UML des couches (extrait représentatif)
```mermaid
classDiagram
    class IVehiculeMetier {<<interface>>}
    class IVehiculeDao {<<interface>>}
    class IReservationMetier {<<interface>>}
    class IReservationDao {<<interface>>}
    class ILocationMetier {<<interface>>}
    class ILocationDao {<<interface>>}
    class IFactureDao {<<interface>>}
    class IMLMetier {<<interface>>}
    class IModeleMLDao {<<interface>>}
    BaseAction <|-- CatalogueAction
    BaseAction <|-- ReservationAction
    BaseAction <|-- RetourAction
    BaseAction <|-- DepartAction
    CatalogueAction ..> IVehiculeMetier
    ReservationAction ..> IReservationMetier
    RetourAction ..> ILocationMetier
    DepartAction ..> IMLMetier
    IVehiculeMetier <|.. VehiculeMetierImpl
    IReservationMetier <|.. ReservationMetierImpl
    ILocationMetier <|.. LocationMetierImpl
    IMLMetier <|.. MLMetierImpl
    VehiculeMetierImpl --> IVehiculeDao
    ReservationMetierImpl --> IReservationDao
    ReservationMetierImpl --> IVehiculeDao
    LocationMetierImpl --> ILocationDao
    LocationMetierImpl --> IFactureDao
    MLMetierImpl --> ILocationDao
    MLMetierImpl --> IModeleMLDao
    IVehiculeDao <|.. VehiculeDaoImpl
    IReservationDao <|.. ReservationDaoImpl
    ILocationDao <|.. LocationDaoImpl
    IFactureDao <|.. FactureDaoImpl
    IModeleMLDao <|.. ModeleMLDaoImpl
    VehiculeDaoImpl --> Vehicule
    ReservationDaoImpl --> Reservation
    LocationDaoImpl --> Location
    FactureDaoImpl --> Facture
    ModeleMLDaoImpl --> ModeleML
```

### Diagramme UML des entités
```mermaid
classDiagram
    Categorie "1" -- "0..*" Vehicule : classe
    Vehicule "1" -- "0..*" Reservation : réservations
    Vehicule "1" -- "0..*" Maintenance : historique
    Utilisateur "1" -- "0..*" Reservation : client
    Categorie "1" -- "0..*" Reservation : snapshot
    Reservation "0..*" -- "0..*" Equipement : options
    Reservation "1" *-- "0..*" TarifEquipementSnapshot : tarifs figés
    Reservation "1" -- "0..1" Location : transformation
    Utilisateur "1" -- "0..*" Location : agent départ
    Utilisateur "0..1" -- "0..*" Location : agent retour
    Location "1" -- "0..1" Facture : clôture
    class Utilisateur {
      Integer id
      String email
      String passwordHash
      Role role
      boolean actif
    }
    class Vehicule {
      Integer id
      String immatriculation
      BigDecimal tarifJournalier
      Integer kilometrage
      StatutVehicule statut
    }
    class Reservation {
      Integer id
      LocalDate dateDebut
      LocalDate dateFin
      StatutReservation statut
      BigDecimal tarifJournalierSnapshot
    }
    class Location {
      Integer id
      LocalDateTime dateDepart
      LocalDateTime dateRetour
      Integer kmDepart
      Integer kmRetour
      StatutLocation statut
    }
    class Facture {
      Integer id
      BigDecimal montantHt
      BigDecimal montantTva
      BigDecimal montantTotal
    }
    class Parametres {
      BigDecimal tauxTva
      BigDecimal tauxPenalite
    }
    class ModeleML {
      Integer version
      byte[] modele
      String metriques
    }
```
Les annotations @ManyToOne, @OneToMany(mappedBy), @ManyToMany et @OneToOne
se trouvent dans ma.uir.awd.model. Les identifiants proviennent de BaseEntite.
La collection tarifaire utilise @ElementCollection.

## 3. Schéma relationnel
PK = clé primaire ; FK = clé étrangère ; UQ = unicité. Le détail complet
des colonnes et contraintes se trouve dans sql/schema.sql.

| Table | Clés et contenu essentiel |
|---|---|
| utilisateur | id PK, email UQ, password_hash, role, actif |
| categorie | id PK, nom UQ, actif |
| vehicule | id PK, categorie_id FK, immatriculation UQ, tarif, km, statut, photo |
| equipement | id PK, nom UQ, prix_journalier |
| parametres | id PK, taux_tva, taux_penalite |
| reservation | id PK, client_id FK, vehicule_id FK, categorie_snapshot_id FK, dates, statut, taux/prix figés |
| reservation_equipement | PK composée (reservation_id FK, equipement_id FK) |
| reservation_tarif_equipement | PK composée (reservation_id FK, equipement_id FK), nom et prix figés |
| location | id PK, reservation_id FK UQ, agents FK, départ/retour, km, carburant, statut |
| maintenance | id PK, vehicule_id FK, dates, type, coût, km |
| facture | id PK, location_id FK UQ, jours, retard, montants et taux figés |
| ml_modele | id PK, version UQ, date, modele MEDIUMBLOB, metriques TEXT |

Les clés uniques garantissent une location par réservation et une facture par
location. Des indices accélèrent les filtrages période/statut, client et
facturation. Hibernate utilise validate : le SQL d'installation est la référence.

## 4. Règles métier
- Intervalle de réservation semi-ouvert [début, fin[. Conflit si
  débutExistant < finDemandée et finExistante > débutDemandé.
- Période future valide, véhicule/catégorie actifs, aucune maintenance ouverte.
  Une location en retard bloque de nouvelles réservations jusqu'à retour.
- Verrou PESSIMISTIC_WRITE sur le véhicule dans les transactions d'écriture ;
  nouvelle vérification du conflit avant sauvegarde.
- Client : annulation uniquement de sa réservation confirmée avant le début.
  Agent : remise pendant la période réservée, sauf si véhicule indisponible.
  Retour réel horodaté côté serveur (Africa/Casablanca), km non décroissant,
  carburant 0–100. Les statuts évoluent automatiquement.
- Maintenance ouverte uniquement sur véhicule libre sans réservation confirmée
  non échue. Coût et kilométrage à la clôture. Suppression logique pour préserver
  l'historique. Paramètres et prix historiques figés lors de la réservation.
- Facturation : minimum un jour réel ; pénalité par jour de retard sur tarif
  véhicule ; TVA appliquée au HT total. BigDecimal / HALF_UP à 2 décimales.

Exemple : 3 jours utilisés, 300 MAD/j, GPS 30 MAD/j, 1 jour de retard,
10 % de pénalité, TVA 20 %. Location 900 ; équipement 90 ; pénalité 30 ;
HT 1 020 ; TVA 204 ; TTC 1 224 MAD. Une facture est enregistrée à la clôture.

## 5. Sécurité
BCrypt (coût 12) ; données d'authentification en session serveur, rotation de
session lors de la connexion, expiration 30 min, déconnexion POST. Intercepteur
par namespace et rôle ; métier revérifie chaque acteur, le propriétaire des
réservations/factures et agent des historiques. Toutes les mutations Struts
utilisent POST et token CSRF. Les setters bindables sont annotés explicitement ;
le DMI est interdit. Messages d'erreur sans SQL ni stacktrace. Les tags Struts
échappent les valeurs, l'en-tête CSP limite les sources.
Upload JPEG/PNG (5 Mio, 12 M pixels), type réel vérifié, réencodage, nom UUID
et stockage hors WAR. Servlet ne sert que des noms UUID validés.
Les comptes démo et root sans mot de passe sont exclusivement pour le local.
Les versions historiques imposées nécessiteraient une mise à jour/audit en
production. Le prototype ne fournit pas de paiement en ligne ni de HTTPS public.

## 6. Machine Learning : prédiction de retour tardif
**Tâche** : classification binaire. Classe positive RETARD si date réelle de
retour > date prévue ; sinon A_TEMPS. L'agent voit le risque avant la remise
et peut informer le client, sans décision automatique.
**Source** : ILocationDao.findHistorique() lit les locations terminées et
leurs réservations ; IMLMetier est l'unique contrat appelé par les Actions.

### Données
SeedGenerator.java, graine 42, aucune donnée personnelle réelle.
Résultats du fichier seed effectivement généré : 1 250 locations terminées,
392 retards (31,36 %), 39 véhicules, 120 profils historiques et client démo.
Du 2 janvier 2024 au 19 novembre 2026 pour les locations terminées.
Saisonnalité et week-ends surreprésentés dans les départs ; probabilité de
retard augmentée l'été, pour les longues locations, le week-end,
certains profils et les SUV. Les appels sont simulés sur plus de deux ans.
Affectation de véhicule disponible, km croissants et factures cohérentes.

| Pattern du seed | Retard si présent | Retard si absent |
|---|---:|---:|
| Juin–août | 43,76 % | 24,97 % |
| Vendredi–dimanche | 32,72 % | 29,85 % |
| Durée prévue ≥ 6 jours | 43,95 % | 26,67 % |
| SUV | 36,84 % | 26,76 % |

Il s'agit de statistiques observées sur les données générées, pas de métriques
du modèle. Elles permettent de vérifier que le jeu comporte des signaux.

### Features
- Durée prévue en jours, mois et jour de la semaine (one-hot).
- Catégorie de véhicule (one-hot), nombre d'équipements.
- Nombre de locations déjà terminées par le client et proportion de retards
  dans ce passé strictement antérieur à la remise.
Pas de retour effectif, km retour ou facture dans les features ; pas de fuite
du futur. Les profils latents de génération ne sont pas fournis au modèle.

### Entraînement et évaluation
CARTClassificationTrainer Tribuo : profondeur max 5, graine 42.
Partition chronologique 80/20 par date de départ, exclusion des locations
dont le résultat n'est pas connu à la coupure. Sur le seed initial : coupure
5 mai 2026 à 09:00 ; train 995 (310 retards), test 250 (81 retards), exclus 5.
Baseline classe majoritaire train (A_TEMPS). Accuracy = (TP+TN)/N, precision
= TP/(TP+FP), recall = TP/(TP+FN), F1 = moyenne harmonique precision/recall ;
0 si dénominateur nul. La classe positive est RETARD.

| Modèle | Accuracy | Precision | Recall | F1 | TP / FP / TN / FN |
|---|---:|---:|---:|---:|---|
| Baseline, calculée sur seed | 0,676 | 0 | 0 | 0 | 0 / 0 / 169 / 81 |
| CART | À relever | À relever | À relever | À relever | À relever |

**Ne pas inventer de résultats :** lancer l'entraînement admin sur le vrai
environnement ; recopier les valeurs CART affichées dans le tableau et
expliquer si F1/recall dépassent la baseline. Pour vérifier les patterns du
modèle, comparer des réservations de profils ou de durées différents et
rendre compte des résultats réels. Aucun succès de CART n'est présumé.

### Persistance du modèle
Sérialisation Protobuf du modèle Tribuo dans ml_modele, avec les métriques
et la version ; persistance avant exposition du modèle en mémoire. Au
démarrage relecture du dernier modèle, pas d'entraînement sur chaque requête.
Administrateur : bouton de réentraînement et métriques. Agent : drapeau
prédiction risque faible/élevé ; message explicite si modèle non entraîné.

## 7. Bonus Spring Boot
Module bonus-spring-boot, Spring Boot 2.7.18 pour maintenir javax.persistence
avec le WAR. Spring Data JPA, Specification pour filtre multicritère,
transactions et verrous JPA. FleetController expose le catalogue et CRUD
flotte JSON ; Spring Security vérifie BCrypt, rôle agent et CSRF. Même
IVehiculeMetier et mêmes entités (classifier classes). Le WAR n'en dépend pas.
Cette version Boot historique est choisie pour la compatibilité académique,
pas pour une production. Voir README pour les commandes.

## 8. Validation et soutenance
1. Importer installation.sql, construire le WAR, lancer Tomcat.
2. Admin : utilisateurs, catégories, paramètres, revenus mensuels/catégories,
   entraîner CART et relever les métriques. Redémarrer et vérifier le modèle.
3. Client : inscription, filtre dates/catégorie/prix, réservation + équipement,
   conflit refusé, annulation future ; facture du client seul.
4. Agent : CRUD flotte, upload, maintenance ouverte et clôturée ; départ
   réservation 20001 (ou nouvelle réservation du jour), risque ML puis remise.
   Retour 20003 en retard ; kilométrage, carburant, facture, historique.
5. Montrer le bonus GET /api/catalogue et GET /api/fleet authentifié.
6. Montrer le code : struts.xml, ReservationMetierImpl, ReservationDaoImpl,
   Reservation.java, CalculFacture, MLMetierImpl, Features, SeedGenerator.
7. Tester accès interdits, double submit et date inversée ; consulter docs/VERIFICATION.md.

## 9. Limites et conclusion
Les fichiers et contrôles statiques sont livrés. Aucun véritable build Maven,
démarrage Tomcat/MySQL ni entraînement Tribuo n'a été effectué dans le
générateur. Le modèle et ses résultats CART seront obtenus lors de la première
démonstration. Il faut valider les parcours puis compléter ce rapport avec
les métriques CART réellement observées et les captures du site en fonctionnement.
