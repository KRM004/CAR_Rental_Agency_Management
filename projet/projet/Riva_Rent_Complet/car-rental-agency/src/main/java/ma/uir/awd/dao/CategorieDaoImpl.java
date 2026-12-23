package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class CategorieDaoImpl extends HibernateDao<Categorie> implements ICategorieDao {
    public CategorieDaoImpl(){super(Categorie.class);}
@Override public Categorie findByNom(String nom){return unique("from Categorie c where c.nom=:nom",Map.of("nom",nom));}
@Override public Categorie lock(Integer id){return verrouiller(id);}
@Override public List<Categorie> findActives(){return liste("from Categorie c where c.actif=true order by c.nom",Map.of(),null);}
}
