package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class ReservationsAgentAction extends BaseAction {

    private List<Reservation> reservations=List.of();
    public List<Reservation> getReservations(){return reservations;}
    @Override public String execute(){return afficher(()->{reservations=paginer(s().reservations().aRemettre(acteur(),page()));return SUCCESS;});}

}
