package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import java.time.*;import java.math.BigDecimal;import java.util.*;
public final class MaintenanceMetierImpl implements IMaintenanceMetier {
    private final IMaintenanceDao dao;private final IVehiculeDao vehicules;private final IReservationDao reservations;private final ILocationDao locations;
    private final ITransactionDao tx;private final Acces acces;private final Clock clock;
    public MaintenanceMetierImpl(IMaintenanceDao dao,IVehiculeDao v,IReservationDao r,ILocationDao l,IUtilisateurDao u,ITransactionDao tx,Clock clock){
        this.dao=dao;vehicules=v;reservations=r;locations=l;acces=new Acces(u);this.tx=tx;this.clock=clock;}
    @Override public List<Maintenance> lister(Integer id,PageRequest p){acces.exiger(id,Role.AGENT);return dao.findAll(p);}
    @Override public List<Maintenance> historiqueVehicule(Integer aid,Integer vid,PageRequest p){acces.exiger(aid,Role.AGENT);Regles.requis(vehicules.findById(vid),"error.vehicle.notfound");return dao.findByVehicule(vid,p);}
    @Override public Maintenance consulter(Integer aid,Integer mid){return tx.dansTransaction(()->{
        acces.exiger(aid,Role.AGENT);Maintenance m=Regles.requis(dao.findById(mid),"error.maintenance.notfound");
        m.getVehicule().getMarque();m.getVehicule().getCategorie().getNom();return m;
    });}
    @Override public Maintenance ouvrir(Integer aid,Integer vid,String type,Integer km){return tx.dansTransaction(()->{
        acces.exiger(aid,Role.AGENT);Vehicule v=Regles.requis(vehicules.lock(vid),"error.vehicle.notfound");
        LocalDateTime now=LocalDateTime.now(clock);
        // Maintenance de durée indéterminée : refuse une réservation confirmée couvrant aujourd'hui ou l'avenir.
        if(!v.isActif()||v.getStatut()!=StatutVehicule.DISPONIBLE||dao.countOuvertes(vid)>0||locations.countEnCours(vid)>0||reservations.countConfirmationsFutures(vid,now.toLocalDate())>0)
            throw ErreurMetier.conflit("error.maintenance.conflict");
        int k=Regles.entier(km,v.getKilometrage(),Integer.MAX_VALUE,"kilometrage");
        Maintenance m=new Maintenance();m.setVehicule(v);m.setDateDebut(now);m.setType(Regles.texte(type,100,"type"));m.setKilometrage(k);
        v.setKilometrage(k);v.setStatut(StatutVehicule.MAINTENANCE);vehicules.update(v);dao.save(m);
        return consulter(aid,m.getId());
    });}
    @Override public Maintenance cloturer(Integer aid,Integer mid,BigDecimal cout,Integer km){return tx.dansTransaction(()->{
        acces.exiger(aid,Role.AGENT);Integer vid=Regles.requis(dao.vehiculeId(mid),"error.maintenance.notfound");
        Vehicule v=Regles.requis(vehicules.lock(vid),"error.vehicle.notfound");
        Maintenance m=Regles.requis(dao.lock(mid),"error.maintenance.notfound");
        if(m.getDateFin()!=null||v.getStatut()!=StatutVehicule.MAINTENANCE)throw ErreurMetier.conflit("error.maintenance.closed");
        LocalDateTime now=LocalDateTime.now(clock);
        if(now.isBefore(m.getDateDebut()))throw ErreurMetier.conflit("error.maintenance.date");
        m.setDateFin(now);m.setCout(Regles.montant(cout,"cout"));
        v.setKilometrage(Regles.entier(km,m.getKilometrage(),Integer.MAX_VALUE,"kilometrage"));
        v.setStatut(StatutVehicule.DISPONIBLE);dao.update(m);vehicules.update(v);return consulter(aid,mid);
    });}
}
