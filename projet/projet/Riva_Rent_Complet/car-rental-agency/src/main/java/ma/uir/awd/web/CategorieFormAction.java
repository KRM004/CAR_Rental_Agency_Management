package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class CategorieFormAction extends BaseAction {
    private String nom;
    public String getNom(){return nom;}
    @StrutsParameter public void setNom(String value){nom=value;}

    @Override public String input(){return afficher(()->{if(getId()!=null)nom=s().categories().consulter(acteur(),identifiant()).getNom();return INPUT;});}
    @Override protected void validationFormulaire(){Regles.texte(nom,100,"nom");}
    @Override public String execute(){return mutation(()->{s().categories().enregistrer(acteur(),getId(),nom);flash("success.enregistrement");return SUCCESS;},true);}

}
