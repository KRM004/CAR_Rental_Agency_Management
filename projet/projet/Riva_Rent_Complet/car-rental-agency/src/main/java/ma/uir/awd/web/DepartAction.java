package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class DepartAction extends BaseAction {
    private Integer kmDepart;
    public Integer getKmDepart(){return kmDepart;}
    @StrutsParameter public void setKmDepart(Integer value){kmDepart=value;}
    private Integer carburantDepart;
    public Integer getCarburantDepart(){return carburantDepart;}
    @StrutsParameter public void setCarburantDepart(Integer value){carburantDepart=value;}

    private Reservation reservation;private PredictionRetard prediction;
    public Reservation getReservation(){return reservation;}
    public String getPredictionTexte(){return prediction==null?"":prediction.message();}
    public boolean isPredictionRisque(){return prediction!=null&&Boolean.TRUE.equals(prediction.risqueRetard());}
    private void charger(){reservation=s().reservations().consulter(acteur(),identifiant());if(reservation.getStatut()==StatutReservation.CONFIRMEE)prediction=s().ml().predire(acteur(),identifiant());}
    @Override public String input(){return afficher(()->{charger();kmDepart=reservation.getVehicule().getKilometrage();carburantDepart=100;return INPUT;});}
    @Override protected void validationFormulaire(){charger();Regles.entier(kmDepart,0,Integer.MAX_VALUE,"kmDepart");Regles.entier(carburantDepart,0,100,"carburantDepart");}
    @Override public String execute(){return mutation(()->{s().locations().remettre(acteur(),identifiant(),kmDepart,carburantDepart);flash("success.depart");return SUCCESS;},true);}

}
