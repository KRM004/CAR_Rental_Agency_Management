package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class MesReservationsAction extends BaseAction {

    private List<Reservation> reservations=List.of();
    public List<Reservation> getReservations(){return reservations;}
    private Set<Integer> annulables=Set.of(); public Set<Integer> getAnnulables(){return annulables;}
    @Override public String execute(){return afficher(()->{reservations=paginer(s().reservations().mesReservations(acteur(),page()));annulables=reservations.stream().filter(s().reservations()::annulable).map(Reservation::getId).collect(java.util.stream.Collectors.toSet());return SUCCESS;});}

}
