package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class LocationDaoImpl extends HibernateDao<Location> implements ILocationDao {
    public LocationDaoImpl(){super(Location.class);}
private static final String BASE="select l from Location l join fetch l.reservation r join fetch r.client join fetch r.vehicule v join fetch v.categorie join fetch l.agentDepart ad left join fetch l.agentRetour ar";
private static final String HIST="select new ma.uir.awd.model.HistoriqueLocation(r.client.id,r.categorieSnapshot.id,l.dateDepart,l.dateRetour,r.dateDebut,r.dateFin,size(r.equipements)) from Location l join l.reservation r where l.statut=:terminee";
@Override public Integer vehiculeId(Integer id){return idScalaire("select l.reservation.vehicule.id from Location l where l.id=:id",id);}
@Override public Location lock(Integer id){return verrouiller(id);}
@Override public Location findDetail(Integer id){return id==null?null:unique("select distinct l from Location l join fetch l.reservation r join fetch r.client join fetch r.vehicule v join fetch v.categorie join fetch r.categorieSnapshot join fetch l.agentDepart left join fetch l.agentRetour left join fetch r.tarifsEquipements where l.id=:id",Map.of("id",id));}
@Override public Location findByReservation(Integer rid){return unique(BASE+" where r.id=:id",Map.of("id",rid));}
@Override public List<Location> findAll(PageRequest page){return liste(BASE+" order by l.dateDepart desc,l.id desc",Map.of(),page);}
@Override public long countConflicts(Integer vid,LocalDate debut,LocalDate fin,LocalDate today){return compter("select count(l.id) from Location l where l.reservation.vehicule.id=:id and l.statut=:statut and ((l.reservation.dateDebut<:fin and l.reservation.dateFin>:debut) or l.reservation.dateFin<:today)",Map.of("id",vid,"statut",StatutLocation.EN_COURS,"debut",debut,"fin",fin,"today",today));}
@Override public long countEnCours(Integer vid){return compter("select count(l.id) from Location l where l.reservation.vehicule.id=:id and l.statut=:statut",Map.of("id",vid,"statut",StatutLocation.EN_COURS));}
@Override public long countRetards(LocalDate today){return compter("select count(l.id) from Location l where l.statut=:statut and l.reservation.dateFin<:today",Map.of("statut",StatutLocation.EN_COURS,"today",today));}
@Override public List<Location> findEnCours(PageRequest page){return liste(BASE+" where l.statut=:statut order by r.dateFin,l.id",Map.of("statut",StatutLocation.EN_COURS),page);}
@Override public List<Location> findByAgent(Integer aid,PageRequest page){return liste(BASE+" where ad.id=:id or ar.id=:id order by l.dateDepart desc,l.id desc",Map.of("id",aid),page);}
@Override public List<HistoriqueLocation> findHistorique(){return HibernateUtil.session(s->s.createQuery(HIST+" order by l.dateDepart,l.id",HistoriqueLocation.class).setParameter("terminee",StatutLocation.TERMINEE).getResultList());}
@Override public List<HistoriqueLocation> findHistoriqueClient(Integer cid,LocalDateTime avant){return HibernateUtil.session(s->s.createQuery(HIST+" and r.client.id=:cid and l.dateRetour<:avant order by l.dateDepart,l.id",HistoriqueLocation.class).setParameter("terminee",StatutLocation.TERMINEE).setParameter("cid",cid).setParameter("avant",avant).getResultList());}
}
