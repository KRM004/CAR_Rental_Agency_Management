-- Importer dans phpMyAdmin sur une base neuve (MySQL 8 / MariaDB 10.3+).
-- Pas de DROP : ne pas effacer une base qui contient déjà des locations.
CREATE DATABASE IF NOT EXISTS awd_car_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE awd_car_rental;
CREATE TABLE utilisateur (
 id INT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(100) NOT NULL, email VARCHAR(191) NOT NULL UNIQUE,
 password_hash VARCHAR(60) NOT NULL, role VARCHAR(20) NOT NULL, actif BOOLEAN NOT NULL DEFAULT TRUE,
 CHECK (role IN ('ADMIN','AGENT','CLIENT'))
) ENGINE=InnoDB;
CREATE TABLE categorie (
 id INT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(100) NOT NULL UNIQUE, actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;
CREATE TABLE vehicule (
 id INT AUTO_INCREMENT PRIMARY KEY, categorie_id INT NOT NULL,
 marque VARCHAR(100) NOT NULL, modele VARCHAR(100) NOT NULL, immatriculation VARCHAR(30) NOT NULL UNIQUE,
 carburant VARCHAR(30) NOT NULL, boite VARCHAR(30) NOT NULL, nombre_places INT NOT NULL,
 tarif_journalier DECIMAL(10,2) NOT NULL, kilometrage INT NOT NULL, photo VARCHAR(255),
 statut VARCHAR(20) NOT NULL, actif BOOLEAN NOT NULL DEFAULT TRUE,
 FOREIGN KEY (categorie_id) REFERENCES categorie(id),
 CHECK (nombre_places>0 AND tarif_journalier>=0 AND kilometrage>=0),
 CHECK (statut IN ('DISPONIBLE','LOUE','MAINTENANCE')),
 INDEX ix_vehicule_filtre (categorie_id, statut, actif)
) ENGINE=InnoDB;
CREATE TABLE equipement (
 id INT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(100) NOT NULL UNIQUE,
 prix_journalier DECIMAL(10,2) NOT NULL, CHECK (prix_journalier>=0)
) ENGINE=InnoDB;
CREATE TABLE parametres (
 id INT AUTO_INCREMENT PRIMARY KEY, taux_tva DECIMAL(5,2) NOT NULL, taux_penalite DECIMAL(5,2) NOT NULL,
 CHECK (taux_tva BETWEEN 0 AND 100 AND taux_penalite BETWEEN 0 AND 100)
) ENGINE=InnoDB;
CREATE TABLE reservation (
 id INT AUTO_INCREMENT PRIMARY KEY, client_id INT NOT NULL, vehicule_id INT NOT NULL,
 categorie_snapshot_id INT NOT NULL, date_debut DATE NOT NULL, date_fin DATE NOT NULL,
 date_creation DATETIME(6) NOT NULL, statut VARCHAR(20) NOT NULL,
 tarif_journalier_snapshot DECIMAL(10,2) NOT NULL, taux_tva_snapshot DECIMAL(5,2) NOT NULL,
 taux_penalite_snapshot DECIMAL(5,2) NOT NULL,
 FOREIGN KEY (client_id) REFERENCES utilisateur(id), FOREIGN KEY (vehicule_id) REFERENCES vehicule(id),
 FOREIGN KEY (categorie_snapshot_id) REFERENCES categorie(id),
 CHECK (date_fin>date_debut AND tarif_journalier_snapshot>=0),
 CHECK (taux_tva_snapshot BETWEEN 0 AND 100 AND taux_penalite_snapshot BETWEEN 0 AND 100),
 CHECK (statut IN ('CONFIRMEE','ANNULEE','TRANSFORMEE')),
 INDEX ix_reservation_periode (vehicule_id,statut,date_debut,date_fin),
 INDEX ix_reservation_client (client_id,date_creation)
) ENGINE=InnoDB;
CREATE TABLE reservation_equipement (
 reservation_id INT NOT NULL, equipement_id INT NOT NULL, PRIMARY KEY(reservation_id,equipement_id),
 FOREIGN KEY (reservation_id) REFERENCES reservation(id), FOREIGN KEY (equipement_id) REFERENCES equipement(id)
) ENGINE=InnoDB;
CREATE TABLE reservation_tarif_equipement (
 reservation_id INT NOT NULL, equipement_id INT NOT NULL, nom_snapshot VARCHAR(100) NOT NULL,
 tarif_journalier_snapshot DECIMAL(10,2) NOT NULL, PRIMARY KEY(reservation_id,equipement_id),
 FOREIGN KEY (reservation_id) REFERENCES reservation(id), FOREIGN KEY (equipement_id) REFERENCES equipement(id),
 CHECK (tarif_journalier_snapshot>=0)
) ENGINE=InnoDB;
CREATE TABLE location (
 id INT AUTO_INCREMENT PRIMARY KEY, reservation_id INT NOT NULL UNIQUE, agent_depart_id INT NOT NULL,
 agent_retour_id INT, date_depart DATETIME(6) NOT NULL, date_retour DATETIME(6),
 km_depart INT NOT NULL, km_retour INT, carburant_depart INT NOT NULL, carburant_retour INT,
 statut VARCHAR(20) NOT NULL, FOREIGN KEY (reservation_id) REFERENCES reservation(id),
 FOREIGN KEY (agent_depart_id) REFERENCES utilisateur(id), FOREIGN KEY (agent_retour_id) REFERENCES utilisateur(id),
 CHECK (km_depart>=0 AND (km_retour IS NULL OR km_retour>=km_depart)),
 CHECK (carburant_depart BETWEEN 0 AND 100 AND (carburant_retour IS NULL OR carburant_retour BETWEEN 0 AND 100)),
 CHECK (date_retour IS NULL OR date_retour>=date_depart),
 CHECK ((statut='EN_COURS' AND date_retour IS NULL AND agent_retour_id IS NULL AND km_retour IS NULL AND carburant_retour IS NULL)
     OR (statut='TERMINEE' AND date_retour IS NOT NULL AND agent_retour_id IS NOT NULL AND km_retour IS NOT NULL AND carburant_retour IS NOT NULL)),
 INDEX ix_location_statut (statut,date_depart)
) ENGINE=InnoDB;
CREATE TABLE maintenance (
 id INT AUTO_INCREMENT PRIMARY KEY, vehicule_id INT NOT NULL, date_debut DATETIME(6) NOT NULL,
 date_fin DATETIME(6), type VARCHAR(100) NOT NULL, cout DECIMAL(10,2), kilometrage INT NOT NULL,
 FOREIGN KEY (vehicule_id) REFERENCES vehicule(id),
 CHECK (kilometrage>=0 AND (date_fin IS NULL OR date_fin>=date_debut)),
 CHECK ((date_fin IS NULL AND cout IS NULL) OR (date_fin IS NOT NULL AND cout IS NOT NULL AND cout>=0)),
 INDEX ix_maintenance_periode (vehicule_id,date_debut,date_fin)
) ENGINE=InnoDB;
CREATE TABLE facture (
 id INT AUTO_INCREMENT PRIMARY KEY, location_id INT NOT NULL UNIQUE, date_emission DATETIME(6) NOT NULL,
 nombre_jours INT NOT NULL, jours_retard INT NOT NULL, tarif_journalier_snapshot DECIMAL(10,2) NOT NULL,
 tarif_equipements_jour_snapshot DECIMAL(10,2) NOT NULL, taux_tva_snapshot DECIMAL(5,2) NOT NULL,
 taux_penalite_snapshot DECIMAL(5,2) NOT NULL, montant_location DECIMAL(10,2) NOT NULL,
 montant_equipements DECIMAL(10,2) NOT NULL, penalite DECIMAL(10,2) NOT NULL,
 montant_ht DECIMAL(10,2) NOT NULL, montant_tva DECIMAL(10,2) NOT NULL, montant_total DECIMAL(10,2) NOT NULL,
 FOREIGN KEY (location_id) REFERENCES location(id),
 CHECK (nombre_jours>0 AND jours_retard>=0 AND montant_location>=0 AND montant_equipements>=0 AND penalite>=0 AND montant_tva>=0),
 CHECK (montant_ht=montant_location+montant_equipements+penalite AND montant_total=montant_ht+montant_tva),
 INDEX ix_facture_emission (date_emission)
) ENGINE=InnoDB;
CREATE TABLE ml_modele (
 id INT AUTO_INCREMENT PRIMARY KEY, version INT NOT NULL UNIQUE, date_entrainement DATETIME(6) NOT NULL,
 modele MEDIUMBLOB NOT NULL, metriques TEXT NOT NULL
) ENGINE=InnoDB;
-- Valeurs de démonstration, modifiables dans l'administration.
INSERT INTO parametres(id,taux_tva,taux_penalite) VALUES (1,20.00,10.00);
INSERT INTO equipement(nom,prix_journalier) VALUES ('GPS',30.00),('Siège enfant',25.00),('Conducteur supplémentaire',50.00);
INSERT INTO categorie(nom,actif) VALUES ('Citadine',TRUE),('Berline',TRUE),('SUV',TRUE);
-- Compte initial de démonstration : modifier le secret dès la première connexion.
INSERT INTO utilisateur(nom,email,password_hash,role,actif) VALUES
 ('Administrateur','admin@awd.local','$2a$12$TksYt1yAsEww1kWu6gI2xurB8oy.mMwiL2lmfJcQxCficix0q8moC','ADMIN',TRUE);
