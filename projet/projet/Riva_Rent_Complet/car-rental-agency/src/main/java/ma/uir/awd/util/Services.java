package ma.uir.awd.util;
import ma.uir.awd.dao.*;
import ma.uir.awd.metier.*;
import java.time.Clock;
import java.time.ZoneId;
/** Composition unique : les Actions ne verront que les interfaces métier. */
public final class Services {
    private static final Services INSTANCE=new Services();
    public static Services get(){return INSTANCE;}
    private final IUtilisateurMetier utilisateurs;
    private final ICategorieMetier categories;
    private final IEquipementMetier equipements;
    private final IVehiculeMetier vehicules;
    private final IReservationMetier reservations;
    private final ILocationMetier locations;
    private final IMaintenanceMetier maintenances;
    private final IFactureMetier factures;
    private final IParametresMetier parametres;
    private final IDashboardMetier dashboard;
    private final IMLMetier ml;
    private Services(){
        Clock clock=Clock.system(ZoneId.of("Africa/Casablanca"));
        ITransactionDao tx=new TransactionDaoImpl();
        IUtilisateurDao u=new UtilisateurDaoImpl();ICategorieDao c=new CategorieDaoImpl();
        IEquipementDao e=new EquipementDaoImpl();IVehiculeDao v=new VehiculeDaoImpl();
        IReservationDao r=new ReservationDaoImpl();ILocationDao l=new LocationDaoImpl();
        IMaintenanceDao m=new MaintenanceDaoImpl();IFactureDao f=new FactureDaoImpl();
        IParametresDao p=new ParametresDaoImpl();IModeleMLDao mod=new ModeleMLDaoImpl();
        utilisateurs=new UtilisateurMetierImpl(u,tx);
        categories=new CategorieMetierImpl(c,v,u,tx);equipements=new EquipementMetierImpl(e);
        vehicules=new VehiculeMetierImpl(v,c,r,l,m,u,tx,clock);
        reservations=new ReservationMetierImpl(r,v,l,m,e,p,u,tx,clock);
        factures=new FactureMetierImpl(f,l,v,u,tx,clock);
        locations=new LocationMetierImpl(l,r,v,m,factures,u,tx,clock);
        maintenances=new MaintenanceMetierImpl(m,v,r,l,u,tx,clock);
        parametres=new ParametresMetierImpl(p,u,tx);dashboard=new DashboardMetierImpl(v,l,f,u,tx,clock);
        ml=new MLMetierImpl(mod,l,r,u,tx,clock);
    }
    public IUtilisateurMetier utilisateurs(){return utilisateurs;}
    public ICategorieMetier categories(){return categories;}
    public IEquipementMetier equipements(){return equipements;}
    public IVehiculeMetier vehicules(){return vehicules;}
    public IReservationMetier reservations(){return reservations;}
    public ILocationMetier locations(){return locations;}
    public IMaintenanceMetier maintenances(){return maintenances;}
    public IFactureMetier factures(){return factures;}
    public IParametresMetier parametres(){return parametres;}
    public IDashboardMetier dashboard(){return dashboard;}
    public IMLMetier ml(){return ml;}
}
