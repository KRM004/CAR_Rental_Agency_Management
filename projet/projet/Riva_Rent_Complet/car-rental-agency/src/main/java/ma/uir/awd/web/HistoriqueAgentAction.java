package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class HistoriqueAgentAction extends BaseAction {

    private List<Location> locations=List.of();
    public List<Location> getLocations(){return locations;}
    private Set<Integer> enRetard=Set.of(); public Set<Integer> getEnRetard(){return enRetard;}
    @Override public String execute(){return afficher(()->{locations=paginer(s().locations().historiqueAgent(acteur(),page()));enRetard=locations.stream().filter(s().locations()::estEnRetard).map(Location::getId).collect(java.util.stream.Collectors.toSet());return SUCCESS;});}

}
