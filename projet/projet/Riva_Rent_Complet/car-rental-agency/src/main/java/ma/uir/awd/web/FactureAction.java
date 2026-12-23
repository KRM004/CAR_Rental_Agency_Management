package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class FactureAction extends BaseAction {

    private Facture facture;public Facture getFacture(){return facture;}
    public java.util.Date getEmission(){return facture==null?null:java.util.Date.from(facture.getDateEmission().atZone(ZoneId.of("Africa/Casablanca")).toInstant());}
    @Override public String execute(){return afficher(()->{facture=s().factures().consulter(acteur(),identifiant());return SUCCESS;});}

}
