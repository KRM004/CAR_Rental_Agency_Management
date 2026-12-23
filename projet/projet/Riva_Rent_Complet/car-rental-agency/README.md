# Riva Rent — Gestion d’une agence de location automobile

Université Internationale de Rabat · Advanced Web Development (JEE) · 2026/2027  
Projet de Saad Kaddoum · Phases 1 à 5

L’application gère le catalogue, les réservations, la remise des véhicules, les retours et la facturation. Un arbre de décision CART estime le risque de retour tardif. Le module Spring Boot expose une API de gestion de flotte. La démonstration utilise des données synthétiques en local.

## Ouvrir le projet complet

Tous les compléments sont intégrés. Ouvrir ce dossier dans IntelliJ avec son fichier `pom.xml`. Le fichier `target/car-rental-agency.war` est prêt pour Tomcat 9. Maven peut le reconstruire à partir des sources.

- Sur un nouveau poste, suivre [Première installation](#première-installation-sur-un-nouveau-poste), puis installer les photos.
- Si la base existe déjà, passer directement aux photos. Conserver les réservations et le modèle existants.
- Le rapport principal est [le rapport final de validation](docs/Rapport_Riva_Rent_Final_Validation_UIR_2026-2027.pdf). Les [sources Overleaf](docs/Riva_Rent_Overleaf.zip), les [captures](docs/Riva_Rent_Screenshots_Validation.pdf), les [diagrammes](docs/Diagrammes_Riva_Rent.pdf) et les [résultats de tests](docs/VERIFICATION.md) se trouvent dans le dossier docs. Le guide et le rapport technique initial sont des documents de référence.

Les scripts SQL reconstruisent la base de démonstration. Les données locales créées après l’import et le modèle entraîné sur un autre ordinateur nécessitent une sauvegarde de cette base. Sur une base neuve, entraîner le modèle dans le menu ML du compte administrateur.

### Photos du catalogue

Le dossier [photos](photos/) contient 12 photographies, une par modèle. Les [crédits et licences](photos/CREDITS.md) accompagnent les JPEG. Les 39 véhicules de démonstration reçoivent chacun un nom de fichier distinct, compatible avec `StockagePhotos`.

**1. Copier les images.** Depuis le terminal PowerShell d’IntelliJ ouvert dans le dossier de `pom.xml`, lancer la commande suivante.

```powershell
.\Ajouter_Photos.ps1
```

Le script lit d’abord `AWD_PHOTO_DIR`, puis cherche `data/car-rental-photos` sous `CATALINA_BASE` ou `CATALINA_HOME`. À défaut, il recherche Tomcat 9.0.123 dans le dossier Téléchargements. Pour une autre installation, indiquer le véritable répertoire des photos de Tomcat.

```powershell
.\Ajouter_Photos.ps1 -PhotoDir 'C:\apache-tomcat-9\data\car-rental-photos'
```

Vérifier le chemin affiché et la présence de 39 fichiers vérifiés avant de continuer. Le script contrôle les copies par SHA-256 et s’arrête en cas de fichier différent sous le même nom.

**2. Relier les images aux véhicules.** Dans [phpMyAdmin](http://localhost/phpmyadmin/), sélectionner la base **awd_car_rental**, puis **Importer**. Choisir [sql/Ajouter_Photos.sql](sql/Ajouter_Photos.sql) et lancer l’import. Actualiser le catalogue. Les photos déjà renseignées sont conservées.

Pour vérifier le dossier sans le modifier, exécuter `.\Completer_Photos.ps1 -VerifierSeulement`. Pour restaurer les copies manquantes, exécuter `.\Completer_Photos.ps1`. Si les identifiants numériques ont changé, [sql/Completer_Photos.sql](sql/Completer_Photos.sql) retrouve les véhicules par plaque, marque et modèle. Conserver le même paramètre `-PhotoDir` si nécessaire.

Pour transférer les photos ajoutées ensuite par les agents, sauvegarder aussi le dossier de stockage de Tomcat avec l’export de la base. Les fichiers téléversés restent hors du WAR.

## Première installation sur un nouveau poste

### 1. Préparer l’environnement

- Installer le JDK **17**, Maven 3.8+ ou le Maven fourni avec IntelliJ, et Apache Tomcat **9**. Le projet utilise les API Java EE `javax`.
- Prévoir MySQL 8 ou MariaDB 10.3+ (XAMPP). Configurer JDK 17 dans le projet et dans le lanceur Maven.
- Ouvrir le dossier du projet complet contenant `pom.xml` et `src/main` dans IntelliJ. Les commandes ci-dessous partent de ce dossier.

### 2. Initialiser une base neuve

Démarrer Apache et MySQL dans XAMPP. Dans phpMyAdmin, au niveau serveur, importer **une seule fois** `sql/installation.sql` en UTF-8. Il contient déjà `schema.sql` et `seed.sql`. Le jeu initial comporte 12 tables, 39 véhicules, 123 utilisateurs, 1 251 locations et 1 250 factures.

Sauvegarder une base existante avant toute intervention. Pour une ancienne base contenant uniquement le schéma et ses données initiales, vérifier la compatibilité avant d’importer uniquement `seed.sql`.

Par défaut, la démonstration utilise MariaDB sur `localhost:3306`, la base `awd_car_rental` et le compte local XAMPP `root` sans mot de passe. Les variables `AWD_DB_URL`, `AWD_DB_USER` et `AWD_DB_PASSWORD` permettent d’adapter la connexion avant le démarrage de Tomcat et du bonus. Avec MySQL 8, définir également le dialecte.

```powershell
$env:AWD_DB_DIALECT = 'org.hibernate.dialect.MySQL8Dialect'
```

L’URL par défaut est `jdbc:mysql://localhost:3306/awd_car_rental?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&preserveInstants=false`. Garder les secrets hors du dépôt.

### 3. Compiler et déployer

Dans IntelliJ, ouvrir **Maven → car-rental-agency → Lifecycle → package**. Avec Maven dans le PATH, la commande équivalente après nettoyage est `mvn clean package`. Vérifier la mention `BUILD SUCCESS`.

Adapter le chemin au dossier Tomcat 9 extrait, vérifier `JAVA_HOME` et arrêter l’ancienne instance avant le déploiement. Le terminal de lancement reste ouvert pendant la démonstration.

```powershell
$env:CATALINA_HOME = "$HOME\Downloads\apache-tomcat-9.0.123-windows-x64\apache-tomcat-9.0.123"
$env:CATALINA_BASE = $env:CATALINA_HOME
Copy-Item '.\target\car-rental-agency.war' "$env:CATALINA_BASE\webapps\"
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

Ouvrir [le catalogue](http://localhost:8080/car-rental-agency/). Installer les photos selon la procédure en haut de cette page.

### 4. Parcours de démonstration

| Rôle | Compte | Parcours |
|---|---|---|
| Administrateur | admin@awd.local | Ouvrir **ML**, entraîner le modèle, comparer CART à la règle majoritaire et consulter les statistiques. |
| Client | client@awd.local | Filtrer le catalogue, réserver un véhicule avec équipement, consulter ses réservations et ses factures. |
| Agent | agent@awd.local | Vérifier la prédiction à la remise, saisir kilométrage et carburant, enregistrer le retour, vérifier la facture et gérer la maintenance. |

Le mot de passe commun du laboratoire est `ChangeMe-AWD-2026!`. Les comptes historiques sont inactifs. Réserver cet environnement au poste local.

La réservation 20001 commence le jour de l’import. Créer une réservation aux dates du jour si nécessaire. La location 20003 permet de tester un retour en retard. Au retour, saisir un kilométrage au moins égal au départ et un niveau de carburant entre 0 et 100. Un agent peut téléverser un JPEG ou PNG de 5 Mio maximum.

## Bonus Spring Boot

Dans IntelliJ, exécuter **Lifecycle → install** sur le projet principal. Ajouter `bonus-spring-boot/pom.xml` comme projet Maven, puis lancer **bonus-fleet-spring → Plugins → spring-boot → spring-boot:run**. Avec Maven disponible dans PowerShell, utiliser les commandes suivantes.

```powershell
mvn clean install
mvn -f bonus-spring-boot/pom.xml spring-boot:run
```

Le bonus réutilise les entités et la couche métier du projet principal avec des dépôts Spring Data JPA. Son port par défaut est 8081. Tester l’accès public et l’accès protégé dans un deuxième terminal. La dernière commande demande le mot de passe de l’agent.

```powershell
curl.exe -i 'http://127.0.0.1:8081/api/catalogue?size=2'
curl.exe -i 'http://127.0.0.1:8081/api/fleet?size=2'
curl.exe -i -u 'agent@awd.local' 'http://127.0.0.1:8081/api/fleet?size=2'
```

Les statuts attendus sont 200, 401 et 200. Pour créer, modifier ou désactiver un véhicule, demander `GET /csrf`, conserver le cookie et envoyer le jeton dans l’en-tête indiqué avec l’authentification agent. Voir [le journal REST](logs/08_Spring_Boot_REST.log).

## Repères

- [Vérifications et reproduction des tests](docs/VERIFICATION.md)
- [Rapport technique](docs/Rapport_technique.md) et [contrat web](docs/CONTRAT_WEB.md)
- `tools/test-local.sh` pour les contrôles rapides avec un JDK complet sous Git Bash ou Linux
- `src/main/java/ma/uir/awd/seed/SeedGenerator.java` pour le jeu synthétique. Pour comparer une régénération sans écraser le jeu livré, exécuter `java -cp target/classes ma.uir.awd.seed.SeedGenerator target/seed-comparaison.sql`.
