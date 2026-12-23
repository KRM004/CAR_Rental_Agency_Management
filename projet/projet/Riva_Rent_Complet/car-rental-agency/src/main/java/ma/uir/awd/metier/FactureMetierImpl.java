package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
public final class FactureMetierImpl implements IFactureMetier {
    private final IFactureDao dao;private final ILocationDao locations;private final IVehiculeDao vehicules;
    private final ITransactionDao tx;private final Acces acces;private final Clock clock;
    public FactureMetierImpl(IFactureDao dao,ILocationDao l,IVehiculeDao v,IUtilisateurDao u,ITransactionDao tx,Clock clock){
        this.dao=dao;locations=l;vehicules=v;acces=new Acces(u);this.tx=tx;this.clock=clock;}
    @Override public Facture emettrePourRetour(Integer agent,Integer lid){return tx.dansTransaction(()->{
        acces.exiger(agent,Role.AGENT);
        Integer vid=Regles.requis(locations.vehiculeId(lid),"error.location.notfound");
        Regles.requis(vehicules.lock(vid),"error.vehicle.notfound");
        Location l=Regles.requis(locations.lock(lid),"error.location.notfound");
        if(l.getStatut()!=StatutLocation.TERMINEE||l.getDateRetour()==null)throw ErreurMetier.conflit("error.invoice.not.finished");
        if(l.getAgentRetour()==null||!Objects.equals(l.getAgentRetour().getId(),agent))throw ErreurMetier.interdit();
        Facture existante=dao.findByLocation(lid);
        if(existante!=null)return dao.findDetail(existante.getId());
        Reservation r=l.getReservation();
        BigDecimal equip=r.getTarifsEquipements().stream().map(TarifEquipementSnapshot::getTarifJournalier).reduce(BigDecimal.ZERO,BigDecimal::add);
        FactureCalcul c=CalculFacture.calculer(l.getDateDepart().toLocalDate(),l.getDateRetour().toLocalDate(),r.getDateFin(),
           r.getTarifJournalierSnapshot(),equip,r.getTauxTvaSnapshot(),r.getTauxPenaliteSnapshot());
        Facture f=new Facture();f.setLocation(l);f.setDateEmission(LocalDateTime.now(clock));f.setNombreJours(c.jours());f.setJoursRetard(c.retard());
        f.setTarifJournalierSnapshot(c.tarifVehicule());f.setTarifEquipementsJourSnapshot(c.tarifEquipements());
        f.setTauxTvaSnapshot(c.tauxTva());f.setTauxPenaliteSnapshot(c.tauxPenalite());f.setMontantLocation(c.location());
        f.setMontantEquipements(c.equipements());f.setPenalite(c.penalite());f.setMontantHt(c.ht());f.setMontantTva(c.tva());f.setMontantTotal(c.total());
        dao.save(f);return dao.findDetail(f.getId());
    });}
    @Override public Facture consulter(Integer acteur,Integer id){
        Utilisateur u=acces.authentifie(acteur);Facture f=Regles.requis(dao.findDetail(id),"error.invoice.notfound");Location l=f.getLocation();
        if(u.getRole()==Role.CLIENT&&!Objects.equals(l.getReservation().getClient().getId(),acteur))throw ErreurMetier.interdit();
        if(u.getRole()==Role.AGENT&&!Objects.equals(l.getAgentDepart().getId(),acteur)&&
            (l.getAgentRetour()==null||!Objects.equals(l.getAgentRetour().getId(),acteur)))throw ErreurMetier.interdit();
        return f;
    }
    @Override public List<Facture> mesFactures(Integer id,PageRequest p){acces.exiger(id,Role.CLIENT);return dao.findByClient(id,p);}
    @Override public List<Facture> facturesAgent(Integer id,PageRequest p){acces.exiger(id,Role.AGENT);return dao.findByAgent(id,p);}
    @Override public List<Facture> toutes(Integer id,PageRequest p){acces.exiger(id,Role.ADMIN);return dao.findAll(p);}
}
