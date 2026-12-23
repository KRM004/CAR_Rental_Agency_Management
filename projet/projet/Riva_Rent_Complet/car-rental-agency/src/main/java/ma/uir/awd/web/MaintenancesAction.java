package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class MaintenancesAction extends BaseAction {

    private List<Maintenance> maintenances=List.of();
    public List<Maintenance> getMaintenances(){return maintenances;}
    @Override public String execute(){return afficher(()->{maintenances=paginer(getId()==null?s().maintenances().lister(acteur(),page()):s().maintenances().historiqueVehicule(acteur(),identifiant(),page()));return SUCCESS;});}

}
