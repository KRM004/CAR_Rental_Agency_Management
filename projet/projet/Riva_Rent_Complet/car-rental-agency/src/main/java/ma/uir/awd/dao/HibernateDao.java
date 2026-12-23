package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import ma.uir.awd.util.HibernateUtil;
import org.hibernate.*;
import org.hibernate.query.Query;
import java.util.*;
abstract class HibernateDao<T extends BaseEntite> implements ICrudDao<T> {
    private final Class<T> type;
    protected HibernateDao(Class<T> type){this.type=type;}
    @Override public T findById(Integer id){return id==null?null:HibernateUtil.session(s->s.get(type,id));}
    protected T verrouiller(Integer id){
        if(id==null)return null;
        return HibernateUtil.sessionTransactionnelle().get(type,id,LockMode.PESSIMISTIC_WRITE);
    }
    @Override public List<T> findAll(PageRequest page){
        return liste("from "+type.getSimpleName()+" e order by e.id",Map.of(),page);
    }
    @Override public T save(T entite){
        if(entite.getId()!=null) throw new IllegalArgumentException("Entité déjà persistée");
        return HibernateUtil.session(s->{s.persist(entite);return entite;});
    }
    @Override public T update(T entite){
        if(entite.getId()==null) throw new IllegalArgumentException("Identifiant requis");
        return HibernateUtil.session(s->type.cast(s.merge(entite)));
    }
    @Override public void delete(Integer id){
        if(id==null)return;
        HibernateUtil.session(s->{T e=s.get(type,id);if(e!=null)s.remove(e);return null;});
    }
    protected List<T> liste(String hql,Map<String,?> params,PageRequest page) {
        return HibernateUtil.session(s->{
            Query<T> q=s.createQuery(hql,type);
            params.forEach(q::setParameter);
            if(page!=null) q.setFirstResult(page.offset()).setMaxResults(page.limite());
            return q.getResultList();
        });
    }
    protected T unique(String hql,Map<String,?> params){
        return HibernateUtil.session(s->{
            Query<T> q=s.createQuery(hql,type); params.forEach(q::setParameter);
            return q.uniqueResult();
        });
    }
    protected long compter(String hql,Map<String,?> params){
        return HibernateUtil.session(s->{Query<Long> q=s.createQuery(hql,Long.class);params.forEach(q::setParameter);return q.uniqueResult();});
    }
    protected Integer idScalaire(String hql,Integer id){
        if(id==null)return null;
        return HibernateUtil.session(s->s.createQuery(hql,Integer.class).setParameter("id",id).uniqueResult());
    }
}
