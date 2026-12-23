package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class VehiculeDetailAction extends BaseAction {

    private Vehicule vehicule;public Vehicule getVehicule(){return vehicule;}
    @Override public String execute(){return afficher(()->{vehicule=s().vehicules().detailPublic(identifiant());return SUCCESS;});}

}
