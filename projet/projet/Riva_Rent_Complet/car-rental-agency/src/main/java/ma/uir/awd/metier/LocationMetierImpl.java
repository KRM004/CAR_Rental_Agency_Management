package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import java.time.*;
import java.util.*;
public final class LocationMetierImpl implements ILocationMetier {
    private final ILocationDao locations;private final IReservationDao reservations;private final IVehiculeDao vehicules;private final IMaintenanceDao maintenances;
    private final IFactureMetier factures;private final ITransactionDao tx;private final Acces acces;private final Clock clock;
    public LocationMetierImpl(ILocationDao l,IReservationDao r,IVehiculeDao v,IMaintenanceDao m,IFactureMetier f,IUtilisateurDao u,ITransactionDao tx,Clock clock){
        locations=l;reservations=r;vehicules=v;maintenances=m;factures=f;this.tx=tx;acces=new Acces(u);this.clock=clock;}
    @Override public Location remettre(Integer aid,Integer rid,Integer km,Integer carburant){return tx.dansTransaction(()->{
        Utilisateur agent=acces.exiger(aid,Role.AGENT);
        Integer vid=Regles.requis(reservations.vehiculeId(rid),"error.reservation.notfound");
        Vehicule v=Regles.requis(vehicules.lock(vid),"error.vehicle.notfound");
        Reservation r=Regles.requis(reservations.lock(rid),"error.reservation.notfound");
        LocalDateTime maintenant=LocalDateTime.now(clock);LocalDate today=maintenant.toLocalDate();
        if(r.getStatut()!=StatutReservation.CONFIRMEE||locations.findByReservation(rid)!=null)throw ErreurMetier.conflit("error.reservation.already.processed");
        if(today.isBefore(r.getDateDebut())||!today.isBefore(r.getDateFin()))throw ErreurMetier.conflit("error.pickup.period");
        if(!v.isActif()||v.getStatut()!=StatutVehicule.DISPONIBLE||locations.countEnCours(vid)>0||maintenances.countOuvertes(vid)>0)
            throw ErreurMetier.conflit("error.vehicle.unavailable");
        int k=Regles.entier(km,v.getKilometrage(),Integer.MAX_VALUE,"kmDepart");
        int c=Regles.entier(carburant,0,100,"carburantDepart");
        Location l=new Location();l.setReservation(r);l.setAgentDepart(agent);l.setDateDepart(maintenant);
        l.setKmDepart(k);l.setCarburantDepart(c);l.setStatut(StatutLocation.EN_COURS);
        r.setStatut(StatutReservation.TRANSFORMEE);v.setStatut(StatutVehicule.LOUE);v.setKilometrage(k);
        reservations.update(r);vehicules.update(v);locations.save(l);
        return locations.findDetail(l.getId());
    });}
    @Override public Facture retourner(Integer aid,Integer lid,Integer km,Integer carburant){return tx.dansTransaction(()->{
        Utilisateur agent=acces.exiger(aid,Role.AGENT);
        Integer vid=Regles.requis(locations.vehiculeId(lid),"error.location.notfound");
        Vehicule v=Regles.requis(vehicules.lock(vid),"error.vehicle.notfound");
        Location l=Regles.requis(locations.lock(lid),"error.location.notfound");
        if(l.getStatut()!=StatutLocation.EN_COURS||v.getStatut()!=StatutVehicule.LOUE)throw ErreurMetier.conflit("error.location.already.returned");
        int k=Regles.entier(km,Math.max(l.getKmDepart(),v.getKilometrage()),Integer.MAX_VALUE,"kmRetour");
        int c=Regles.entier(carburant,0,100,"carburantRetour");
        LocalDateTime retour=LocalDateTime.now(clock);
        if(retour.isBefore(l.getDateDepart()))throw ErreurMetier.invalide("dateRetour","error.return.date");
        l.setAgentRetour(agent);l.setDateRetour(retour);l.setKmRetour(k);l.setCarburantRetour(c);l.setStatut(StatutLocation.TERMINEE);
        v.setKilometrage(k);v.setStatut(StatutVehicule.DISPONIBLE);locations.update(l);vehicules.update(v);
        // Même transaction : une erreur de facture annule également le retour.
        return factures.emettrePourRetour(aid,lid);
    });}
    @Override public boolean estEnRetard(Location l){return l!=null&&l.getStatut()==StatutLocation.EN_COURS&&LocalDate.now(clock).isAfter(l.getReservation().getDateFin());}
    @Override public Location consulter(Integer acteur,Integer id){
        Utilisateur u=acces.authentifie(acteur);Location l=Regles.requis(locations.findDetail(id),"error.location.notfound");
        if(u.getRole()==Role.CLIENT&&!Objects.equals(l.getReservation().getClient().getId(),acteur))throw ErreurMetier.interdit();
        // Tout agent peut effectuer un retour en cours. Historique terminé : agent impliqué seulement.
        if(u.getRole()==Role.AGENT&&l.getStatut()==StatutLocation.TERMINEE&&!Objects.equals(l.getAgentDepart().getId(),acteur)&&
           (l.getAgentRetour()==null||!Objects.equals(l.getAgentRetour().getId(),acteur)))throw ErreurMetier.interdit();
        return l;
    }
    @Override public List<Location> enCours(Integer id,PageRequest p){acces.exiger(id,Role.AGENT);return locations.findEnCours(p);}
    @Override public List<Location> historiqueAgent(Integer id,PageRequest p){acces.exiger(id,Role.AGENT);return locations.findByAgent(id,p);}
    @Override public List<Location> toutes(Integer id,PageRequest p){acces.exiger(id,Role.ADMIN);return locations.findAll(p);}
}
