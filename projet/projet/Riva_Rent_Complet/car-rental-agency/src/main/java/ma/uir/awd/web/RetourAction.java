package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class RetourAction extends BaseAction {
    private Integer kmRetour;
    public Integer getKmRetour(){return kmRetour;}
    @StrutsParameter public void setKmRetour(Integer value){kmRetour=value;}
    private Integer carburantRetour;
    public Integer getCarburantRetour(){return carburantRetour;}
    @StrutsParameter public void setCarburantRetour(Integer value){carburantRetour=value;}

    private Location location;private Integer factureId;
    public Location getLocation(){return location;}public Integer getFactureId(){return factureId;}
    private void charger(){location=s().locations().consulter(acteur(),identifiant());}
    @Override public String input(){return afficher(()->{charger();kmRetour=location.getKmDepart();carburantRetour=location.getCarburantDepart();return INPUT;});}
    @Override protected void validationFormulaire(){charger();Regles.entier(kmRetour,0,Integer.MAX_VALUE,"kmRetour");Regles.entier(carburantRetour,0,100,"carburantRetour");}
    @Override public String execute(){return mutation(()->{Facture f=s().locations().retourner(acteur(),identifiant(),kmRetour,carburantRetour);factureId=f.getId();flash("success.retour");return SUCCESS;},true);}

}
