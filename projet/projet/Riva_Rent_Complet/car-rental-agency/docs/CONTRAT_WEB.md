> Document de conception initial ; l’implémentation finale se trouve dans src/main et est décrite dans README.md.

# Contrat web

| Namespace | HTTP | Action URL | Classe | Méthode | Résultat principal |
|---|---|---|---|---|---|
| / | GET | catalogue.action | CatalogueAction | execute | catalogue |
| / | GET | vehicule.action | VehiculeDetailAction | execute | vehicule |
| / | GET | login.action | LoginAction | input | login |
| / | POST | connexion.action | LoginAction | execute | /admin/dashboard.action |
| / | GET | inscription.action | InscriptionAction | input | inscription |
| / | POST | inscrire.action | InscriptionAction | execute | /login.action |
| / | POST | deconnexion.action | LogoutAction | execute | /catalogue.action |
| /admin | GET | dashboard.action | DashboardAction | execute | admin/dashboard |
| /admin | GET | utilisateurs.action | UtilisateursAction | execute | admin/utilisateurs |
| /admin | GET | utilisateur-nouveau.action | UtilisateurFormAction | input | admin/utilisateur-form |
| /admin | GET | utilisateur-modifier.action | UtilisateurFormAction | input | admin/utilisateur-form |
| /admin | POST | utilisateur-enregistrer.action | UtilisateurFormAction | execute | /admin/utilisateurs.action |
| /admin | POST | utilisateur-supprimer.action | UtilisateurSupprimerAction | execute | /admin/utilisateurs.action |
| /admin | GET | categories.action | CategoriesAction | execute | admin/categories |
| /admin | GET | categorie-nouvelle.action | CategorieFormAction | input | admin/categorie-form |
| /admin | GET | categorie-modifier.action | CategorieFormAction | input | admin/categorie-form |
| /admin | POST | categorie-enregistrer.action | CategorieFormAction | execute | /admin/categories.action |
| /admin | POST | categorie-supprimer.action | CategorieSupprimerAction | execute | /admin/categories.action |
| /admin | GET | parametres.action | ParametresAction | input | admin/parametres |
| /admin | POST | parametres-enregistrer.action | ParametresAction | execute | /admin/parametres.action |
| /admin | GET | reservations.action | ReservationsAdminAction | execute | admin/reservations |
| /admin | GET | locations.action | LocationsAdminAction | execute | admin/locations |
| /admin | GET | factures.action | FacturesAdminAction | execute | admin/factures |
| /admin | GET | facture.action | FactureAction | execute | common/facture |
| /admin | GET | ml.action | MLAction | execute | admin/ml |
| /admin | POST | ml-entrainer.action | EntrainementMLAction | execute | /admin/ml.action |
| /agent | GET | vehicules.action | VehiculesAction | execute | agent/vehicules |
| /agent | GET | vehicule-nouveau.action | VehiculeFormAction | input | agent/vehicule-form |
| /agent | GET | vehicule-modifier.action | VehiculeFormAction | input | agent/vehicule-form |
| /agent | POST | vehicule-enregistrer.action | VehiculeFormAction | execute | /agent/vehicules.action |
| /agent | POST | vehicule-supprimer.action | VehiculeSupprimerAction | execute | /agent/vehicules.action |
| /agent | GET | maintenances.action | MaintenancesAction | execute | agent/maintenances |
| /agent | GET | maintenance-nouvelle.action | MaintenanceAction | input | agent/maintenance-form |
| /agent | POST | maintenance-ouvrir.action | MaintenanceAction | execute | /agent/maintenances.action |
| /agent | GET | maintenance-fin.action | MaintenanceClotureAction | input | agent/maintenance-fin |
| /agent | POST | maintenance-cloturer.action | MaintenanceClotureAction | execute | /agent/maintenances.action |
| /agent | GET | reservations.action | ReservationsAgentAction | execute | agent/reservations |
| /agent | GET | depart.action | DepartAction | input | agent/depart |
| /agent | POST | confirmer-depart.action | DepartAction | execute | /agent/locations-en-cours.action |
| /agent | GET | locations-en-cours.action | LocationsEnCoursAction | execute | agent/locations-en-cours |
| /agent | GET | retour.action | RetourAction | input | agent/retour |
| /agent | POST | confirmer-retour.action | RetourAction | execute | /agent/facture.action?id=${factureId} |
| /agent | GET | historique.action | HistoriqueAgentAction | execute | agent/historique |
| /agent | GET | factures.action | FacturesAgentAction | execute | agent/factures |
| /agent | GET | facture.action | FactureAction | execute | common/facture |
| /client | GET | reservation.action | ReservationAction | input | client/reservation |
| /client | POST | reserver.action | ReservationAction | execute | /client/reservations.action |
| /client | POST | annuler.action | AnnulationAction | execute | /client/reservations.action |
| /client | GET | reservations.action | MesReservationsAction | execute | client/reservations |
| /client | GET | factures.action | MesFacturesAction | execute | client/factures |
| /client | GET | facture.action | FactureAction | execute | common/facture |
