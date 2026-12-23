package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class MaintenanceAction extends BaseAction {
    private String type;
    public String getType(){return type;}
    @StrutsParameter public void setType(String value){type=value;}
    private Integer kilometrage;
    public Integer getKilometrage(){return kilometrage;}
    @StrutsParameter public void setKilometrage(Integer value){kilometrage=value;}

    private Vehicule vehicule;public Vehicule getVehicule(){return vehicule;}
    private void charger(){vehicule=s().vehicules().consulter(acteur(),identifiant());}
    @Override public String input(){return afficher(()->{charger();kilometrage=vehicule.getKilometrage();return INPUT;});}
    @Override protected void validationFormulaire(){charger();Regles.texte(type,100,"type");Regles.entier(kilometrage,0,Integer.MAX_VALUE,"kilometrage");}
    @Override public String execute(){return mutation(()->{s().maintenances().ouvrir(acteur(),identifiant(),type,kilometrage);flash("success.operation");return SUCCESS;},true);}

}
