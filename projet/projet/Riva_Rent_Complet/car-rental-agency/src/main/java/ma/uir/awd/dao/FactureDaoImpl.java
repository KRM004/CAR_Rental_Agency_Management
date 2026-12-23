package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
import ma.uir.awd.util.HibernateUtil;
public final class FactureDaoImpl extends HibernateDao<Facture> implements IFactureDao {
    public FactureDaoImpl(){super(Facture.class);}
private static final String BASE="select f from Facture f join fetch f.location l join fetch l.reservation r join fetch r.client join fetch r.vehicule v join fetch v.categorie join fetch l.agentDepart ad left join fetch l.agentRetour ar";
@Override public Facture findDetail(Integer id){return id==null?null:unique("select distinct f from Facture f join fetch f.location l join fetch l.reservation r join fetch r.client join fetch r.vehicule v join fetch v.categorie join fetch r.categorieSnapshot join fetch l.agentDepart left join fetch l.agentRetour left join fetch r.tarifsEquipements where f.id=:id",Map.of("id",id));}
@Override public Facture findByLocation(Integer id){return unique(BASE+" where l.id=:id",Map.of("id",id));}
@Override public List<Facture> findAll(PageRequest page){return liste(BASE+" order by f.dateEmission desc,f.id desc",Map.of(),page);}
@Override public List<Facture> findByClient(Integer id,PageRequest page){return liste(BASE+" where r.client.id=:id order by f.dateEmission desc,f.id desc",Map.of("id",id),page);}
@Override public List<Facture> findByAgent(Integer id,PageRequest page){return liste(BASE+" where ad.id=:id or ar.id=:id order by f.dateEmission desc,f.id desc",Map.of("id",id),page);}
@Override public List<RevenuMois> revenusParMois(LocalDateTime d,LocalDateTime f){return HibernateUtil.session(s->s.createQuery("select new ma.uir.awd.model.RevenuMois(year(x.dateEmission),month(x.dateEmission),sum(x.montantHt)) from Facture x where x.dateEmission>=:d and x.dateEmission<:f group by year(x.dateEmission),month(x.dateEmission) order by year(x.dateEmission),month(x.dateEmission)",RevenuMois.class).setParameter("d",d).setParameter("f",f).getResultList());}
@Override public List<RevenuCategorie> revenusParCategorie(LocalDateTime d,LocalDateTime f){return HibernateUtil.session(s->s.createQuery("select new ma.uir.awd.model.RevenuCategorie(c.id,c.nom,sum(x.montantHt)) from Facture x join x.location l join l.reservation r join r.categorieSnapshot c where x.dateEmission>=:d and x.dateEmission<:f group by c.id,c.nom order by c.nom",RevenuCategorie.class).setParameter("d",d).setParameter("f",f).getResultList());}
}
