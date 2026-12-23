package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class ReservationAction extends BaseAction implements Preparable {
    private String dateDebut;
    public String getDateDebut(){return dateDebut;}
    @StrutsParameter public void setDateDebut(String value){dateDebut=value;}
    private String dateFin;
    public String getDateFin(){return dateFin;}
    @StrutsParameter public void setDateFin(String value){dateFin=value;}
    private Integer[] equipementIds;
    public Integer[] getEquipementIds(){return equipementIds;}
    @StrutsParameter public void setEquipementIds(Integer[] value){equipementIds=value;}

    private Vehicule vehicule;private List<Equipement> equipements=List.of();
    public Vehicule getVehicule(){return vehicule;}public List<Equipement> getEquipements(){return equipements;}
    @Override public void prepare(){equipements=s().equipements().lister();}
    private void charger(){vehicule=s().vehicules().detailPublic(identifiant());}
    @Override public String input(){return afficher(()->{charger();if(dateDebut==null)dateDebut=aujourdHui().toString();if(dateFin==null)dateFin=aujourdHui().plusDays(1).toString();return INPUT;});}
    @Override protected void validationFormulaire(){charger();Regles.periode(date(dateDebut,"dateDebut"),date(dateFin,"dateFin"));}
    @Override public String execute(){return mutation(()->{
        Set<Integer> ids=equipementIds==null?Set.of():new LinkedHashSet<>(Arrays.asList(equipementIds));
        s().reservations().reserver(acteur(),new ReservationDemande(identifiant(),date(dateDebut,"dateDebut"),date(dateFin,"dateFin"),ids));
        flash("success.reservation");return SUCCESS;
    },true);}

}
