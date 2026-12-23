package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class MaintenanceDaoImpl extends HibernateDao<Maintenance> implements IMaintenanceDao {
    public MaintenanceDaoImpl(){super(Maintenance.class);}
@Override public Integer vehiculeId(Integer id){return idScalaire("select m.vehicule.id from Maintenance m where m.id=:id",id);}
@Override public Maintenance lock(Integer id){return verrouiller(id);}
@Override public long countOuvertes(Integer id){return compter("select count(m.id) from Maintenance m where m.vehicule.id=:id and m.dateFin is null",Map.of("id",id));}
@Override public List<Maintenance> findAll(PageRequest page){return liste("select m from Maintenance m join fetch m.vehicule v join fetch v.categorie order by m.dateDebut desc,m.id desc",Map.of(),page);}
@Override public List<Maintenance> findByVehicule(Integer id,PageRequest page){return liste("select m from Maintenance m join fetch m.vehicule v join fetch v.categorie where v.id=:id order by m.dateDebut desc,m.id desc",Map.of("id",id),page);}
}
