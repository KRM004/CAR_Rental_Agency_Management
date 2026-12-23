# Riva Rent — Vérifications du 23 décembre 2026

Ces journaux proviennent d’une nouvelle exécution sur une copie isolée du projet. Les captures du rapport du 22 décembre restent des preuves distinctes. La base de démonstration de l’équipe est restée intacte.

## Environnement et résultats

Les sources du projet et du bonus ont été compilées sous Linux avec OpenJDK 21.0.13.1, options `-source 17 -target 17`. Les contrôles utilisent les dépendances Java réelles, JUnit Platform Console 1.11.4, MariaDB 10.11.18 sur le port 33077 et Spring Boot 2.7.18 sur le port 18081. Les scripts ont été testés avec PowerShell 7. Les heures locales des journaux sont celles de Paris, avec les instants UTC identifiés par le suffixe Z.

| Contrôle | Résultat observé | Journal |
|---|---|---|
| Tests unitaires, données de référence et intégration | 12 tests locaux et 2 tests MariaDB réussis. Aucun échec, aucun test ignoré. | [06 — Intégration](../logs/06_Integration_MariaDB.log) |
| Modèle après arrêt et relance de MariaDB | Deux JVM distinctes ont retrouvé la même version, la même empreinte SHA-256, les mêmes métriques et la même prédiction. | [07 — Redémarrage](../logs/07_Persistance_Redemarrage.log) |
| API REST du bonus | Neuf réponses conformes, dont un refus de modification sans jeton CSRF. | [08 — API](../logs/08_Spring_Boot_REST.log) |

Les numéros identifient les thèmes. Le test REST a précédé le test d’intégration. Le véhicule créé puis désactivé par l’API explique la présence de 40 lignes au début du journal 06.

### CART sur les données livrées

[ValidationCARTTest.java](../src/test/java/ma/uir/awd/metier/ValidationCARTTest.java) lit les 1 250 locations terminées de `sql/seed.sql`. La coupure du 5 mai 2026 à 09 h donne 995 observations d’entraînement et 250 de test. Cinq locations en cours à la coupure sont exclues. La classe positive est le retard.

| Modèle | Exactitude | Précision | Rappel | F1 | VP | FP | VN | FN |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| CART | 66,40 % | 47,62 % | 37,04 % | 41,67 % | 30 | 33 | 136 | 51 |
| Toujours à l’heure | 67,60 % | 0 % | 0 % | 0 % | 0 | 0 | 169 | 81 |

La règle majoritaire obtient une meilleure exactitude globale et manque les 81 retards. CART en identifie 30 et déclenche 33 fausses alertes. Le test compare les 250 classes et scores avant et après écriture puis relecture d’un fichier Tribuo. Les 250 paires sont identiques.

Le journal détaille quatre sous-groupes et cinq simulations appariées. Pour comparer les proportions 0 et 0,75, chaque profil simulé conserve quatre locations antérieures. Ces comparaisons décrivent les réactions du modèle sans établir de causalité.

### Intégration et redémarrage

[ParcoursMySqlTest](../src/test/java/ma/uir/awd/integration/ParcoursMySqlTest.java) vérifie deux réservations concurrentes, les droits du client, la maintenance, les tarifs figés, la remise, le retour, la facture et la désactivation. Ce scénario ajoute une location terminée. Le test de persistance dispose donc de 251 exemples de test et son exactitude passe à 66,53 %.

[MLPersistanceMySqlTest.java](../src/test/java/ma/uir/awd/integration/MLPersistanceMySqlTest.java) entraîne et sauvegarde le modèle. Il ferme la fabrique de sessions Hibernate et en crée une autre. Il compare ensuite les métadonnées, les octets du modèle par empreinte et la prédiction sur la réservation 20002. Deux contrôles supplémentaires en lecture seule encadrent un véritable arrêt et redémarrage de MariaDB. La version 1 renvoie un risque faible dans les deux JVM. La date de prédiction est maintenue identique pour comparer les mêmes entrées.

### REST et photographies

- Le catalogue public répond 200. La flotte répond 401 en accès anonyme et 200 avec l’agent. Un POST sans jeton répond 403.
- Après récupération du jeton, la création répond 201 et la modification du tarif de 250 à 275 MAD répond 200. La désactivation répond 204. Le véhicule 1039 devient invisible dans le catalogue public (404). Sa ligne reste en base avec `actif = 0`.
- Les 39 noms enregistrés par SQL pointent vers des fichiers identiques aux JPEG attendus, octet par octet. La classe `StockagePhotos` et ImageIO ont ouvert les 39 images. Un deuxième import a créé zéro nouvelle association. Les essais ont couvert la restauration d’une copie manquante et la conservation d’une photo personnalisée. Voir [les crédits](../photos/CREDITS.md).

## Refaire les tests depuis IntelliJ

1. Ouvrir le projet complet dans IntelliJ, à la racine de `pom.xml`. Pour le test hors ligne, ouvrir `ValidationCARTTest.java` et utiliser le triangle vert de la classe. Le répertoire de travail doit contenir `sql/seed.sql`.
2. Pour les tests MariaDB, créer une **copie** de `sql/installation.sql` et y remplacer toutes les occurrences du nom `awd_car_rental` par `awd_car_rental_test`. Importer cette copie une seule fois sur une instance de test neuve. Garder la réservation 20002 confirmée. Les tests d’intégration écrivent des données.
3. Dans les configurations JUnit des deux tests d’intégration, renseigner la variable d’environnement `AWD_IT_DB_URL` avec l’URL ci-dessous. Adapter le port. Ajouter `AWD_DB_USER` et `AWD_DB_PASSWORD` si nécessaire. Sans URL de test, les deux tests d’intégration sont normalement ignorés.
4. Exécuter `ParcoursMySqlTest`, puis `MLPersistanceMySqlTest`. Le second écrit sa référence dans `target/ml-reference.txt`. Pour relire, ajouter l’option de JVM `-Dawd.ml.relecture=true` à sa configuration et relancer ce seul test. Redémarrer l’instance MariaDB de test et relancer le même test en relecture. Préserver la référence dans `target` entre les exécutions.

Lorsque Maven est disponible dans PowerShell, les mêmes tests peuvent être lancés depuis la racine avec les commandes suivantes.

```powershell
mvn '-Dtest=ValidationCARTTest' test
$env:AWD_IT_DB_URL='jdbc:mysql://127.0.0.1:3306/awd_car_rental_test?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&preserveInstants=false'
mvn '-Dtest=ParcoursMySqlTest' test
mvn '-Dtest=MLPersistanceMySqlTest' test
mvn '-Dtest=MLPersistanceMySqlTest' '-Dawd.ml.relecture=true' test
# Redémarrer uniquement l’instance MariaDB de test, puis relancer la lecture.
mvn '-Dtest=MLPersistanceMySqlTest' '-Dawd.ml.relecture=true' test
```

Pour le bonus, utiliser [la procédure du README](../README.md). Pour reproduire les écritures REST, configurer `AWD_DB_URL` avec l’URL de la base de test dans le processus du bonus et choisir une immatriculation libre.

## Portée des contrôles

Les journaux consignent une compilation directe, des tests JUnit, une relance de MariaDB et des requêtes HTTP locales. Les vérifications sur le poste Windows de présentation restent le déploiement du WAR dans Tomcat 9, l’affichage des photos dans le navigateur et la relecture visuelle du modèle après relance de Tomcat. Les résultats sur données synthétiques décrivent ce jeu de démonstration.
