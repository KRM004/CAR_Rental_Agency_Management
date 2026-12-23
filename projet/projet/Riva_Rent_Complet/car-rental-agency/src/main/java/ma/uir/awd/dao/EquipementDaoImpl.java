package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class EquipementDaoImpl extends HibernateDao<Equipement> implements IEquipementDao {
    public EquipementDaoImpl(){super(Equipement.class);}
@Override public List<Equipement> findDisponibles(){return liste("from Equipement e order by e.nom",Map.of(),null);}
@Override public List<Equipement> findByIds(Set<Integer> ids){if(ids.isEmpty())return List.of();return HibernateUtil.session(s->s.createQuery("from Equipement e where e.id in (:ids) order by e.id",Equipement.class).setParameterList("ids",ids).getResultList());}
}
