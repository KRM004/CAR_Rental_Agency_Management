package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class VehiculesAction extends BaseAction {

    private List<Vehicule> vehicules=List.of();
    public List<Vehicule> getVehicules(){return vehicules;}
    @Override public String execute(){return afficher(()->{vehicules=paginer(s().vehicules().lister(acteur(),page()));return SUCCESS;});}

}
