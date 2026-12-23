package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import ma.uir.awd.dao.*;
import java.util.*;
import java.time.*;
public final class VehiculeMetierImpl implements IVehiculeMetier {
    private final IVehiculeDao dao; private final ICategorieDao categories; private final IReservationDao reservations;
    private final ILocationDao locations;private final IMaintenanceDao maintenances;private final ITransactionDao tx;private final Acces acces;private final Clock clock;
    public VehiculeMetierImpl(IVehiculeDao dao,ICategorieDao categories,IReservationDao reservations,ILocationDao locations,IMaintenanceDao maintenances,IUtilisateurDao u,ITransactionDao tx,Clock clock){
        this.dao=dao;this.categories=categories;this.reservations=reservations;this.locations=locations;this.maintenances=maintenances;this.tx=tx;this.clock=clock;acces=new Acces(u);}
    @Override public List<Vehicule> rechercher(VehiculeFiltre f,PageRequest page){
        Objects.requireNonNull(f);
        if(f.debut()!=null||f.fin()!=null)Regles.periodeFuture(f.debut(),f.fin(),LocalDate.now(clock));
        if(f.prixMin()!=null)Regles.montant(f.prixMin(),"prixMin");
        if(f.prixMax()!=null)Regles.montant(f.prixMax(),"prixMax");
        if(f.prixMin()!=null&&f.prixMax()!=null&&f.prixMin().compareTo(f.prixMax())>0)throw ErreurMetier.invalide("prixMax","error.price.range");
        return dao.rechercher(f,LocalDate.now(clock),page);
    }
    @Override public Vehicule detailPublic(Integer id){
        Vehicule v=Regles.requis(dao.findById(id),"error.vehicle.notfound");
        if(!v.isActif()||!v.getCategorie().isActif())throw ErreurMetier.absent("error.vehicle.notfound");return v;
    }
    @Override public List<Vehicule> lister(Integer agent,PageRequest p){acces.exiger(agent,Role.AGENT);return dao.findAll(p);}
    @Override public Vehicule consulter(Integer agent,Integer id){acces.exiger(agent,Role.AGENT);return Regles.requis(dao.findById(id),"error.vehicle.notfound");}
    @Override public Vehicule enregistrer(Integer agent,Integer id,VehiculeDemande d){return tx.dansTransaction(()->{
        acces.exiger(agent,Role.AGENT);Objects.requireNonNull(d);
        Vehicule v=id==null?new Vehicule():Regles.requis(dao.lock(id),"error.vehicle.notfound");
        if(id!=null&&(v.getStatut()!=StatutVehicule.DISPONIBLE||!v.isActif()))throw ErreurMetier.conflit("error.vehicle.edit.status");
        Categorie c=Regles.requis(categories.lock(d.categorieId()),"error.category.notfound");
        if(!c.isActif())throw ErreurMetier.invalide("categorieId","error.category.inactive");
        String immat=Regles.immatriculation(d.immatriculation());
        Vehicule autre=dao.findByImmatriculation(immat);
        if(autre!=null&&!Objects.equals(autre.getId(),id))throw ErreurMetier.conflit("error.vehicle.plate.duplicate");
        int km=Regles.entier(d.kilometrage(),id==null?0:v.getKilometrage(),Integer.MAX_VALUE,"kilometrage");
        if(id!=null&&reservations.countConfirmationsFutures(id,LocalDate.now(clock))>0&&
           (!v.getCategorie().getId().equals(c.getId())||!v.getImmatriculation().equals(immat)))
            throw ErreurMetier.conflit("error.vehicle.booked");
        v.setCategorie(c);v.setMarque(Regles.texte(d.marque(),100,"marque"));v.setModele(Regles.texte(d.modele(),100,"modele"));
        v.setImmatriculation(immat);v.setCarburant(Regles.option(d.carburant(),"carburant"));v.setBoite(Regles.option(d.boite(),"boite"));
        v.setNombrePlaces(Regles.entier(d.nombrePlaces(),1,Integer.MAX_VALUE,"nombrePlaces"));
        v.setTarifJournalier(Regles.montant(d.tarifJournalier(),"tarifJournalier"));v.setKilometrage(km);
        if(d.clePhotoServeur()!=null)v.setPhoto(Regles.photo(d.clePhotoServeur()));
        Vehicule resultat=id==null?dao.save(v):dao.update(v);
        return dao.findById(resultat.getId());
    });}
    @Override public void desactiver(Integer agent,Integer id){tx.dansTransaction(()->{
        acces.exiger(agent,Role.AGENT);Vehicule v=Regles.requis(dao.lock(id),"error.vehicle.notfound");
        if(v.getStatut()!=StatutVehicule.DISPONIBLE||locations.countEnCours(id)>0||maintenances.countOuvertes(id)>0||reservations.countConfirmationsFutures(id,LocalDate.now(clock))>0)
            throw ErreurMetier.conflit("error.vehicle.used");
        v.setActif(false);dao.update(v);return null;
    });}
}
