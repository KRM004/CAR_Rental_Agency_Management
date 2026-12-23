package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class MaintenanceClotureAction extends BaseAction {
    private String cout;
    public String getCout(){return cout;}
    @StrutsParameter public void setCout(String value){cout=value;}
    private Integer kilometrage;
    public Integer getKilometrage(){return kilometrage;}
    @StrutsParameter public void setKilometrage(Integer value){kilometrage=value;}

    private Maintenance maintenance;public Maintenance getMaintenance(){return maintenance;}
    private void charger(){maintenance=s().maintenances().consulter(acteur(),identifiant());}
    @Override public String input(){return afficher(()->{charger();kilometrage=maintenance.getVehicule().getKilometrage();return INPUT;});}
    @Override protected void validationFormulaire(){charger();decimal(cout,"cout",true);Regles.entier(kilometrage,0,Integer.MAX_VALUE,"kilometrage");}
    @Override public String execute(){return mutation(()->{s().maintenances().cloturer(acteur(),identifiant(),decimal(cout,"cout",true),kilometrage);flash("success.operation");return SUCCESS;},true);}

}
