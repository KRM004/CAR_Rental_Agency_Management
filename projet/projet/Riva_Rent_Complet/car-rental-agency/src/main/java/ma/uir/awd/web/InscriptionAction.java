package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class InscriptionAction extends BaseAction {
    private String nom;
    public String getNom(){return nom;}
    @StrutsParameter public void setNom(String value){nom=value;}
    private String email;
    public String getEmail(){return email;}
    @StrutsParameter public void setEmail(String value){email=value;}
    private String motDePasse;
    public String getMotDePasse(){return motDePasse;}
    @StrutsParameter public void setMotDePasse(String value){motDePasse=value;}

    @Override public String input(){return INPUT;}
    @Override protected void validationFormulaire(){Regles.texte(nom,100,"nom");Regles.email(email);Regles.motDePasse(motDePasse);}
    @Override public String execute(){return mutation(()->{
        s().utilisateurs().inscrire(nom,email,motDePasse);motDePasse=null;flash("success.inscription");return SUCCESS;
    },true);}

}
