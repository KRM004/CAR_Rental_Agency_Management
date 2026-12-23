package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import org.mindrot.jbcrypt.BCrypt;
import java.util.*;
public final class UtilisateurMetierImpl implements IUtilisateurMetier {
    private static final String HASH_FACTICE="$2a$12$TksYt1yAsEww1kWu6gI2xurB8oy.mMwiL2lmfJcQxCficix0q8moC";
    private final IUtilisateurDao dao; private final ITransactionDao tx; private final Acces acces;
    public UtilisateurMetierImpl(IUtilisateurDao dao,ITransactionDao tx){this.dao=dao;this.tx=tx;acces=new Acces(dao);}
    @Override public Compte connecter(String email,String motDePasse){
        if(email==null||motDePasse==null||motDePasse.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
            throw ErreurMetier.invalide("email","error.login");
        Utilisateur u=dao.findByEmail(email.strip().toLowerCase(Locale.ROOT));
        boolean ok=BCrypt.checkpw(motDePasse,u==null?HASH_FACTICE:u.getPasswordHash());
        if(u==null||!u.isActif()||!ok) throw ErreurMetier.invalide("email","error.login");
        return Compte.de(u);
    }
    @Override public Compte inscrire(String nom,String email,String mdp){
        return tx.dansTransaction(()->enregistrerInterne(null,nom,email,mdp,Role.CLIENT));
    }
    @Override public Compte session(Integer id){return Compte.de(acces.authentifie(id));}
    @Override public List<Compte> lister(Integer adminId,PageRequest page){
        acces.exiger(adminId,Role.ADMIN);return dao.findAll(page).stream().map(Compte::de).toList();
    }
    @Override public Compte consulter(Integer adminId,Integer id){
        acces.exiger(adminId,Role.ADMIN);return Compte.de(Regles.requis(dao.findById(id),"error.user.notfound"));
    }
    @Override public Compte enregistrer(Integer adminId,Integer id,String nom,String email,String mdp,Role role){
        return tx.dansTransaction(()->{
            dao.lockAdministrateurs();
            acces.exiger(adminId,Role.ADMIN);
            if(role==null)throw ErreurMetier.invalide("roleChoisi","error.role.invalid");
            if(Objects.equals(adminId,id)&&role!=Role.ADMIN)throw ErreurMetier.conflit("error.admin.self");
            return enregistrerInterne(id,nom,email,mdp,role);
        });
    }
    private Compte enregistrerInterne(Integer id,String nom,String email,String mdp,Role role){
        String n=Regles.texte(nom,100,"nom"),e=Regles.email(email);
        Utilisateur u=id==null?new Utilisateur():Regles.requis(dao.lock(id),"error.user.notfound");
        Utilisateur existant=dao.findByEmail(e);
        if(existant!=null&&!Objects.equals(existant.getId(),id))throw ErreurMetier.conflit("error.email.duplicate");
        if(id!=null&&u.getRole()==Role.ADMIN&&u.isActif()&&role!=Role.ADMIN&&dao.countActifsAdmin()<=1)
            throw ErreurMetier.conflit("error.admin.last");
        u.setNom(n);u.setEmail(e);u.setRole(role);
        if(id==null||mdp!=null&&!mdp.isEmpty()){Regles.motDePasse(mdp);u.setPasswordHash(BCrypt.hashpw(mdp,BCrypt.gensalt(12)));}
        return Compte.de(id==null?dao.save(u):dao.update(u));
    }
    @Override public void desactiver(Integer adminId,Integer id){
        tx.dansTransaction(()->{
            dao.lockAdministrateurs();acces.exiger(adminId,Role.ADMIN);
            if(Objects.equals(adminId,id))throw ErreurMetier.conflit("error.admin.self");
            Utilisateur u=Regles.requis(dao.lock(id),"error.user.notfound");
            if(u.isActif()&&u.getRole()==Role.ADMIN&&dao.countActifsAdmin()<=1)throw ErreurMetier.conflit("error.admin.last");
            u.setActif(false);dao.update(u);return null;
        });
    }
}
