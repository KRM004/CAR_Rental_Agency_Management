package ma.uir.awd.bonus;
import ma.uir.awd.metier.*;
import ma.uir.awd.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import javax.persistence.criteria.*;
import java.util.*;
import java.time.*;

/** Portage de la flotte : même interface métier et mêmes entités, DAO remplacés par Spring Data JPA. */
@Service
@Transactional(readOnly=true)
public class VehiculeSpringMetier implements IVehiculeMetier {
    private final VehiculeRepository vehicules;private final CategorieRepository categories;private final UtilisateurRepository utilisateurs;
    private final ReservationRepository reservations;private final LocationRepository locations;private final MaintenanceRepository maintenances;
    public VehiculeSpringMetier(VehiculeRepository v,CategorieRepository c,UtilisateurRepository u,
       ReservationRepository r,LocationRepository l,MaintenanceRepository m){vehicules=v;categories=c;utilisateurs=u;reservations=r;locations=l;maintenances=m;}
    private LocalDate today(){return LocalDate.now(ZoneId.of("Africa/Casablanca"));}
    private void agent(Integer id){
        Utilisateur u=id==null?null:utilisateurs.findById(id).orElse(null);
        if(u==null||!u.isActif()||u.getRole()!=Role.AGENT)throw ErreurMetier.interdit();
    }
    private Pageable pageable(ma.uir.awd.model.PageRequest p){
        if(p.offset()%p.limite()!=0)throw ErreurMetier.invalide("page","error.page");
        return org.springframework.data.domain.PageRequest.of(p.offset()/p.limite(),p.limite(),Sort.by("tarifJournalier","id"));
    }
    private Vehicule init(Vehicule v){v.getCategorie().getNom();return v;}
    @Override public List<Vehicule> rechercher(VehiculeFiltre f,ma.uir.awd.model.PageRequest page){
        if(f.debut()!=null||f.fin()!=null)Regles.periodeFuture(f.debut(),f.fin(),today());
        if(f.prixMin()!=null)Regles.montant(f.prixMin(),"prixMin");if(f.prixMax()!=null)Regles.montant(f.prixMax(),"prixMax");
        if(f.prixMin()!=null&&f.prixMax()!=null&&f.prixMin().compareTo(f.prixMax())>0)throw ErreurMetier.invalide("prixMax","error.price.range");
        Specification<Vehicule> spec=(v,q,b)->{
            List<Predicate> p=new ArrayList<>();p.add(b.isTrue(v.get("actif")));p.add(b.isTrue(v.get("categorie").get("actif")));
            p.add(b.notEqual(v.get("statut"),StatutVehicule.MAINTENANCE));
            if(f.categorieId()!=null)p.add(b.equal(v.get("categorie").get("id"),f.categorieId()));
            if(f.carburant()!=null&&!f.carburant().isBlank())p.add(b.equal(v.get("carburant"),f.carburant()));
            if(f.boite()!=null&&!f.boite().isBlank())p.add(b.equal(v.get("boite"),f.boite()));
            if(f.prixMin()!=null)p.add(b.ge(v.get("tarifJournalier"),f.prixMin()));
            if(f.prixMax()!=null)p.add(b.le(v.get("tarifJournalier"),f.prixMax()));
            if(f.debut()!=null&&f.fin()!=null){
                Subquery<Integer> rs=q.subquery(Integer.class);Root<Reservation> r=rs.from(Reservation.class);
                rs.select(r.get("id")).where(b.equal(r.get("vehicule"),v),b.equal(r.get("statut"),StatutReservation.CONFIRMEE),
                    b.lessThan(r.<LocalDate>get("dateDebut"),f.fin()),b.greaterThan(r.<LocalDate>get("dateFin"),f.debut()));
                p.add(b.not(b.exists(rs)));
                Subquery<Integer> ls=q.subquery(Integer.class);Root<Location> l=ls.from(Location.class);Path<Reservation> lr=l.get("reservation");
                ls.select(l.get("id")).where(b.equal(lr.get("vehicule"),v),b.equal(l.get("statut"),StatutLocation.EN_COURS),
                    b.or(b.and(b.lessThan(lr.<LocalDate>get("dateDebut"),f.fin()),b.greaterThan(lr.<LocalDate>get("dateFin"),f.debut())),b.lessThan(lr.<LocalDate>get("dateFin"),today())));
                p.add(b.not(b.exists(ls)));
                Subquery<Integer> ms=q.subquery(Integer.class);Root<Maintenance> m=ms.from(Maintenance.class);
                ms.select(m.get("id")).where(b.equal(m.get("vehicule"),v),b.isNull(m.get("dateFin")));p.add(b.not(b.exists(ms)));
            }
            return b.and(p.toArray(Predicate[]::new));
        };
        return vehicules.findAll(spec,pageable(page)).getContent().stream().map(this::init).toList();
    }
    @Override public Vehicule detailPublic(Integer id){Vehicule v=vehicules.findById(id).orElseThrow(()->ErreurMetier.absent("error.vehicle.notfound"));
        if(!v.isActif()||!v.getCategorie().isActif())throw ErreurMetier.absent("error.vehicle.notfound");return init(v);}
    @Override public List<Vehicule> lister(Integer a,ma.uir.awd.model.PageRequest p){agent(a);return vehicules.findAll(pageable(p)).getContent().stream().map(this::init).toList();}
    @Override public Vehicule consulter(Integer a,Integer id){agent(a);return init(vehicules.findById(id).orElseThrow(()->ErreurMetier.absent("error.vehicle.notfound")));}
    @Override @Transactional public Vehicule enregistrer(Integer a,Integer id,VehiculeDemande d){
        agent(a);Vehicule v=id==null?new Vehicule():vehicules.lock(id).orElseThrow(()->ErreurMetier.absent("error.vehicle.notfound"));
        if(id!=null&&(!v.isActif()||v.getStatut()!=StatutVehicule.DISPONIBLE))throw ErreurMetier.conflit("error.vehicle.edit.status");
        Categorie c=categories.lock(d.categorieId()).orElseThrow(()->ErreurMetier.absent("error.category.notfound"));
        if(!c.isActif())throw ErreurMetier.invalide("categorieId","error.category.inactive");
        String immat=Regles.immatriculation(d.immatriculation());
        if(vehicules.findByImmatriculation(immat).filter(x->!Objects.equals(x.getId(),id)).isPresent())throw ErreurMetier.conflit("error.vehicle.plate.duplicate");
        if(id!=null&&reservations.countFutures(id,StatutReservation.CONFIRMEE,today())>0&&(!v.getCategorie().getId().equals(c.getId())||!v.getImmatriculation().equals(immat)))throw ErreurMetier.conflit("error.vehicle.booked");
        v.setCategorie(c);v.setMarque(Regles.texte(d.marque(),100,"marque"));v.setModele(Regles.texte(d.modele(),100,"modele"));v.setImmatriculation(immat);
        v.setCarburant(Regles.option(d.carburant(),"carburant"));v.setBoite(Regles.option(d.boite(),"boite"));v.setNombrePlaces(Regles.entier(d.nombrePlaces(),1,Integer.MAX_VALUE,"nombrePlaces"));
        v.setKilometrage(Regles.entier(d.kilometrage(),id==null?0:v.getKilometrage(),Integer.MAX_VALUE,"kilometrage"));v.setTarifJournalier(Regles.montant(d.tarifJournalier(),"tarifJournalier"));
        if(d.clePhotoServeur()!=null)v.setPhoto(Regles.photo(d.clePhotoServeur()));return init(vehicules.save(v));
    }
    @Override @Transactional public void desactiver(Integer a,Integer id){
        agent(a);Vehicule v=vehicules.lock(id).orElseThrow(()->ErreurMetier.absent("error.vehicle.notfound"));
        if(v.getStatut()!=StatutVehicule.DISPONIBLE||locations.countEnCours(id,StatutLocation.EN_COURS)>0||maintenances.countOuvertes(id)>0||reservations.countFutures(id,StatutReservation.CONFIRMEE,today())>0)
            throw ErreurMetier.conflit("error.vehicle.used");
        v.setActif(false);vehicules.save(v);
    }
}
