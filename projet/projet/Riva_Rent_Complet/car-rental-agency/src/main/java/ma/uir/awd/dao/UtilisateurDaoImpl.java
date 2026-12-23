package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class UtilisateurDaoImpl extends HibernateDao<Utilisateur> implements IUtilisateurDao {
    public UtilisateurDaoImpl(){super(Utilisateur.class);}
@Override public Utilisateur findByEmail(String email){return unique("from Utilisateur u where u.email=:email",Map.of("email",email));}
@Override public Utilisateur lock(Integer id){return verrouiller(id);}
@Override public long countActifsAdmin(){return compter("select count(u.id) from Utilisateur u where u.actif=true and u.role=:role",Map.of("role",Role.ADMIN));}
@Override public List<Integer> lockAdministrateurs(){return HibernateUtil.session(s->{
    List<Utilisateur> users=s.createQuery("from Utilisateur u where u.role=:role order by u.id",Utilisateur.class)
         .setParameter("role",Role.ADMIN).setLockMode(javax.persistence.LockModeType.PESSIMISTIC_WRITE).getResultList();
    return users.stream().map(Utilisateur::getId).toList();
});}
}
