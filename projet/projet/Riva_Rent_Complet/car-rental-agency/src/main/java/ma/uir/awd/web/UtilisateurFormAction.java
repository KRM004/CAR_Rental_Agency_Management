package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class UtilisateurFormAction extends BaseAction {
    private String nom;
    public String getNom(){return nom;}
    @StrutsParameter public void setNom(String value){nom=value;}
    private String email;
    public String getEmail(){return email;}
    @StrutsParameter public void setEmail(String value){email=value;}
    private String motDePasse;
    public String getMotDePasse(){return motDePasse;}
    @StrutsParameter public void setMotDePasse(String value){motDePasse=value;}
    private String roleChoisi;
    public String getRoleChoisi(){return roleChoisi;}
    @StrutsParameter public void setRoleChoisi(String value){roleChoisi=value;}

    public List<String> getRoles(){return List.of("ADMIN","AGENT","CLIENT");}
    private Role role(){try{return Role.valueOf(roleChoisi);}catch(RuntimeException e){throw ErreurMetier.invalide("roleChoisi","error.role.invalid");}}
    @Override public String input(){return afficher(()->{
        roleChoisi="CLIENT";
        if(getId()!=null){Compte c=s().utilisateurs().consulter(acteur(),identifiant());nom=c.nom();email=c.email();roleChoisi=c.role().name();}
        return INPUT;
    });}
    @Override protected void validationFormulaire(){
        Regles.texte(nom,100,"nom");Regles.email(email);role();
        if(getId()==null||motDePasse!=null&&!motDePasse.isEmpty())Regles.motDePasse(motDePasse);
    }
    @Override public String execute(){return mutation(()->{s().utilisateurs().enregistrer(acteur(),getId(),nom,email,motDePasse,role());motDePasse=null;flash("success.enregistrement");return SUCCESS;},true);}

}
