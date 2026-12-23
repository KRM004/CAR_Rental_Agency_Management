package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class ParametresDaoImpl extends HibernateDao<Parametres> implements IParametresDao {
    public ParametresDaoImpl(){super(Parametres.class);}
@Override public Parametres lockConfiguration(){return verrouiller(1);}
}
