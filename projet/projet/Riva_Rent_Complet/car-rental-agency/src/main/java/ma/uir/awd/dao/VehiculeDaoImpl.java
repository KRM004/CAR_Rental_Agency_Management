package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class VehiculeDaoImpl extends HibernateDao<Vehicule> implements IVehiculeDao {
    public VehiculeDaoImpl(){super(Vehicule.class);}
@Override public Vehicule lock(Integer id){return verrouiller(id);}
@Override public Vehicule findById(Integer id){return id==null?null:unique("select v from Vehicule v join fetch v.categorie where v.id=:id",Map.of("id",id));}
@Override public Vehicule findByImmatriculation(String immatriculation){return unique("from Vehicule v where v.immatriculation=:immat",Map.of("immat",immatriculation));}
@Override public List<Vehicule> findAll(PageRequest page){return liste("select v from Vehicule v join fetch v.categorie order by v.id",Map.of(),page);}
@Override public List<Vehicule> rechercher(VehiculeFiltre f,LocalDate aujourdHui,PageRequest page) {
    StringBuilder hql=new StringBuilder("select v from Vehicule v join fetch v.categorie c where v.actif=true and c.actif=true and v.statut<>:maintenance");
    Map<String,Object> p=new HashMap<>();p.put("maintenance",StatutVehicule.MAINTENANCE);
    if(f.categorieId()!=null){hql.append(" and c.id=:categorie");p.put("categorie",f.categorieId());}
    if(f.carburant()!=null&&!f.carburant().isBlank()){hql.append(" and v.carburant=:carburant");p.put("carburant",f.carburant());}
    if(f.boite()!=null&&!f.boite().isBlank()){hql.append(" and v.boite=:boite");p.put("boite",f.boite());}
    if(f.prixMin()!=null){hql.append(" and v.tarifJournalier>=:min");p.put("min",f.prixMin());}
    if(f.prixMax()!=null){hql.append(" and v.tarifJournalier<=:max");p.put("max",f.prixMax());}
    if(f.debut()!=null&&f.fin()!=null){
        hql.append(" and not exists (select r.id from Reservation r where r.vehicule=v and r.statut=:confirmee and r.dateDebut<:fin and r.dateFin>:debut)")
           .append(" and not exists (select l.id from Location l where l.reservation.vehicule=v and l.statut=:encours and ((l.reservation.dateDebut<:fin and l.reservation.dateFin>:debut) or l.reservation.dateFin<:aujourdhui))")
           .append(" and not exists (select m.id from Maintenance m where m.vehicule=v and m.dateFin is null)");
        p.put("confirmee",StatutReservation.CONFIRMEE);p.put("encours",StatutLocation.EN_COURS);p.put("debut",f.debut());p.put("fin",f.fin());p.put("aujourdhui",aujourdHui);
    }
    hql.append(" order by v.tarifJournalier,v.id");
    return liste(hql.toString(),p,page);
}
@Override public long compterActifs(StatutVehicule statut){return compter("select count(v.id) from Vehicule v where v.actif=true and v.statut=:statut",Map.of("statut",statut));}
@Override public long compterActifsCategorie(Integer id){return compter("select count(v.id) from Vehicule v where v.actif=true and v.categorie.id=:id",Map.of("id",id));}
}
