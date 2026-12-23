package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import java.util.*;
public final class CategorieMetierImpl implements ICategorieMetier {
    private final ICategorieDao dao;private final IVehiculeDao vehicules;private final ITransactionDao tx;private final Acces acces;
    public CategorieMetierImpl(ICategorieDao dao,IVehiculeDao vehicules,IUtilisateurDao u,ITransactionDao tx){this.dao=dao;this.vehicules=vehicules;this.tx=tx;acces=new Acces(u);}
    @Override public List<Categorie> actives(){return dao.findActives();}
    @Override public List<Categorie> lister(Integer admin,PageRequest page){acces.exiger(admin,Role.ADMIN);return dao.findAll(page);}
    @Override public Categorie consulter(Integer admin,Integer id){acces.exiger(admin,Role.ADMIN);return Regles.requis(dao.findById(id),"error.category.notfound");}
    @Override public Categorie enregistrer(Integer admin,Integer id,String nom){return tx.dansTransaction(()->{
        acces.exiger(admin,Role.ADMIN);String n=Regles.texte(nom,100,"nom");
        Categorie c=id==null?new Categorie():Regles.requis(dao.lock(id),"error.category.notfound");
        Categorie autre=dao.findByNom(n);
        if(autre!=null&&!Objects.equals(autre.getId(),id))throw ErreurMetier.conflit("error.category.duplicate");
        c.setNom(n);return id==null?dao.save(c):dao.update(c);
    });}
    @Override public void desactiver(Integer admin,Integer id){tx.dansTransaction(()->{
        acces.exiger(admin,Role.ADMIN);Categorie c=Regles.requis(dao.lock(id),"error.category.notfound");
        if(vehicules.compterActifsCategorie(id)>0)throw ErreurMetier.conflit("error.category.used");
        c.setActif(false);dao.update(c);return null;
    });}
}
