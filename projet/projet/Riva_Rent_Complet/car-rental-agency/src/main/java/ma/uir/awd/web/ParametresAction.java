package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class ParametresAction extends BaseAction {
    private String tva;
    public String getTva(){return tva;}
    @StrutsParameter public void setTva(String value){tva=value;}
    private String penalite;
    public String getPenalite(){return penalite;}
    @StrutsParameter public void setPenalite(String value){penalite=value;}

    @Override public String input(){return afficher(()->{Parametres p=s().parametres().consulter(acteur());tva=p.getTauxTva().toPlainString();penalite=p.getTauxPenalite().toPlainString();return INPUT;});}
    @Override protected void validationFormulaire(){Regles.taux(decimal(tva,"tva",true),"tva");Regles.taux(decimal(penalite,"penalite",true),"penalite");}
    @Override public String execute(){return mutation(()->{s().parametres().enregistrer(acteur(),decimal(tva,"tva",true),decimal(penalite,"penalite",true));flash("success.enregistrement");return SUCCESS;},true);}

}
