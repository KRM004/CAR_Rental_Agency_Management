package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class ReservationDaoImpl extends HibernateDao<Reservation> implements IReservationDao {
    public ReservationDaoImpl(){super(Reservation.class);}
private static final String BASE="select r from Reservation r join fetch r.client join fetch r.vehicule v join fetch v.categorie join fetch r.categorieSnapshot";
@Override public Integer vehiculeId(Integer id){return idScalaire("select r.vehicule.id from Reservation r where r.id=:id",id);}
@Override public Reservation lock(Integer id){return verrouiller(id);}
@Override public Reservation findDetail(Integer id){
    return id==null?null:unique("select distinct r from Reservation r join fetch r.client join fetch r.vehicule v join fetch v.categorie join fetch r.categorieSnapshot left join fetch r.equipements left join fetch r.tarifsEquipements where r.id=:id",Map.of("id",id));
}
@Override public List<Reservation> findAll(PageRequest page){return liste(BASE+" order by r.dateCreation desc,r.id desc",Map.of(),page);}
@Override public long countConflicts(Integer vid,LocalDate debut,LocalDate fin){return compter("select count(r.id) from Reservation r where r.vehicule.id=:id and r.statut=:statut and r.dateDebut<:fin and r.dateFin>:debut",Map.of("id",vid,"statut",StatutReservation.CONFIRMEE,"debut",debut,"fin",fin));}
@Override public long countConfirmationsFutures(Integer vid,LocalDate date){return compter("select count(r.id) from Reservation r where r.vehicule.id=:id and r.statut=:statut and r.dateFin>:date",Map.of("id",vid,"statut",StatutReservation.CONFIRMEE,"date",date));}
@Override public List<Reservation> findByClient(Integer cid,PageRequest page){return liste(BASE+" where r.client.id=:id order by r.dateCreation desc,r.id desc",Map.of("id",cid),page);}
@Override public List<Reservation> findConfirmations(LocalDate date,PageRequest page){return liste(BASE+" where r.statut=:statut and r.dateFin>:date order by r.dateDebut,r.id",Map.of("statut",StatutReservation.CONFIRMEE,"date",date),page);}
}
