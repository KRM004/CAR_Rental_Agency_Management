package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class ModeleMLDaoImpl extends HibernateDao<ModeleML> implements IModeleMLDao {
    public ModeleMLDaoImpl(){super(ModeleML.class);}
@Override public ModeleML dernier(){return HibernateUtil.session(s->s.createQuery("from ModeleML m order by m.version desc",ModeleML.class).setMaxResults(1).uniqueResult());}
@Override public int prochaineVersion(){return HibernateUtil.session(s->s.createQuery("select coalesce(max(m.version),0) from ModeleML m",Integer.class).uniqueResult()+1);}
}
