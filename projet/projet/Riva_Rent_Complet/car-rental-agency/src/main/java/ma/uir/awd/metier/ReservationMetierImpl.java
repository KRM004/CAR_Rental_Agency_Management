package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import java.time.*;
import java.util.*;
public final class ReservationMetierImpl implements IReservationMetier {
    private final IReservationDao reservations;private final IVehiculeDao vehicules;private final ILocationDao locations;
    private final IMaintenanceDao maintenances;private final IEquipementDao equipements;
    private final IParametresDao parametres;private final ITransactionDao tx;private final Acces acces;private final Clock clock;
    public ReservationMetierImpl(IReservationDao r,IVehiculeDao v,ILocationDao l,IMaintenanceDao m,IEquipementDao e,IParametresDao p,IUtilisateurDao u,ITransactionDao tx,Clock clock){
        reservations=r;vehicules=v;locations=l;maintenances=m;equipements=e;parametres=p;acces=new Acces(u);this.tx=tx;this.clock=clock;}
    private boolean compatible(Vehicule v,LocalDate debut,LocalDate fin,LocalDate today){
        return v!=null&&v.isActif()&&v.getCategorie().isActif()&&v.getStatut()!=StatutVehicule.MAINTENANCE
             &&maintenances.countOuvertes(v.getId())==0
             &&reservations.countConflicts(v.getId(),debut,fin)==0
             &&locations.countConflicts(v.getId(),debut,fin,today)==0;
    }
    @Override public boolean disponible(Integer id,LocalDate debut,LocalDate fin){
        LocalDate today=LocalDate.now(clock);Regles.periodeFuture(debut,fin,today);
        return tx.dansTransaction(()->compatible(vehicules.findById(id),debut,fin,today));
    }
    @Override public Reservation reserver(Integer cid,ReservationDemande d){return tx.dansTransaction(()->{
        Objects.requireNonNull(d);Utilisateur client=acces.exiger(cid,Role.CLIENT);
        LocalDateTime creation=LocalDateTime.now(clock);LocalDate today=creation.toLocalDate();
        Regles.periodeFuture(d.dateDebut(),d.dateFin(),today);
        // TOUS les changements de disponibilité prennent d'abord ce verrou.
        Vehicule v=Regles.requis(vehicules.lock(d.vehiculeId()),"error.vehicle.notfound");
        // READ_COMMITTED + vérification après le verrou sur le véhicule.
        if(!compatible(v,d.dateDebut(),d.dateFin(),today))throw ErreurMetier.conflit("error.reservation.conflict");
        List<Equipement> choisis=equipements.findByIds(d.equipementIds());
        if(choisis.size()!=d.equipementIds().size())throw ErreurMetier.invalide("equipementIds","error.equipment.invalid");
        Parametres p=Regles.requis(parametres.findById(1),"error.settings.missing");
        Reservation r=new Reservation();r.setClient(client);r.setVehicule(v);r.setCategorieSnapshot(v.getCategorie());
        r.setDateDebut(d.dateDebut());r.setDateFin(d.dateFin());r.setDateCreation(creation);
        r.setStatut(StatutReservation.CONFIRMEE);r.setTarifJournalierSnapshot(v.getTarifJournalier());
        r.setTauxTvaSnapshot(p.getTauxTva());r.setTauxPenaliteSnapshot(p.getTauxPenalite());
        for(Equipement e:choisis){r.getEquipements().add(e);r.getTarifsEquipements().add(new TarifEquipementSnapshot(e.getId(),e.getNom(),e.getPrixJournalier()));}
        reservations.save(r);
        return reservations.findDetail(r.getId());
    });}
    @Override public boolean annulable(Reservation r){return r!=null&&r.getStatut()==StatutReservation.CONFIRMEE&&LocalDate.now(clock).isBefore(r.getDateDebut());}
    @Override public void annuler(Integer cid,Integer rid){tx.dansTransaction(()->{
        acces.exiger(cid,Role.CLIENT);
        Integer vid=Regles.requis(reservations.vehiculeId(rid),"error.reservation.notfound");
        Regles.requis(vehicules.lock(vid),"error.vehicle.notfound");
        Reservation r=Regles.requis(reservations.lock(rid),"error.reservation.notfound");
        if(!Objects.equals(r.getClient().getId(),cid))throw ErreurMetier.interdit();
        if(r.getStatut()!=StatutReservation.CONFIRMEE||!LocalDate.now(clock).isBefore(r.getDateDebut()))
            throw ErreurMetier.conflit("error.reservation.cannot.cancel");
        r.setStatut(StatutReservation.ANNULEE);reservations.update(r);return null;
    });}
    @Override public Reservation consulter(Integer acteur,Integer rid){
        Utilisateur u=acces.authentifie(acteur);Reservation r=Regles.requis(reservations.findDetail(rid),"error.reservation.notfound");
        if(u.getRole()==Role.CLIENT&&!Objects.equals(r.getClient().getId(),acteur))throw ErreurMetier.interdit();
        if(u.getRole()==Role.AGENT&&r.getStatut()!=StatutReservation.CONFIRMEE){
            Location l=locations.findByReservation(rid);
            if(l==null||!Objects.equals(l.getAgentDepart().getId(),acteur)&&
                      (l.getAgentRetour()==null||!Objects.equals(l.getAgentRetour().getId(),acteur)))throw ErreurMetier.interdit();
        }
        return r;
    }
    @Override public List<Reservation> mesReservations(Integer cid,PageRequest p){acces.exiger(cid,Role.CLIENT);return reservations.findByClient(cid,p);}
    @Override public List<Reservation> aRemettre(Integer aid,PageRequest p){acces.exiger(aid,Role.AGENT);return reservations.findConfirmations(LocalDate.now(clock),p);}
    @Override public List<Reservation> toutes(Integer aid,PageRequest p){acces.exiger(aid,Role.ADMIN);return reservations.findAll(p);}
}
