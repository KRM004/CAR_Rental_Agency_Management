package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class CatalogueAction extends BaseAction implements Preparable {
    private Integer categorieId;
    public Integer getCategorieId(){return categorieId;}
    @StrutsParameter public void setCategorieId(Integer value){categorieId=value;}
    private String carburant;
    public String getCarburant(){return carburant;}
    @StrutsParameter public void setCarburant(String value){carburant=value;}
    private String boite;
    public String getBoite(){return boite;}
    @StrutsParameter public void setBoite(String value){boite=value;}
    private String prixMin;
    public String getPrixMin(){return prixMin;}
    @StrutsParameter public void setPrixMin(String value){prixMin=value;}
    private String prixMax;
    public String getPrixMax(){return prixMax;}
    @StrutsParameter public void setPrixMax(String value){prixMax=value;}
    private String dateDebut;
    public String getDateDebut(){return dateDebut;}
    @StrutsParameter public void setDateDebut(String value){dateDebut=value;}
    private String dateFin;
    public String getDateFin(){return dateFin;}
    @StrutsParameter public void setDateFin(String value){dateFin=value;}

    private List<Vehicule> vehicules=List.of();private List<Categorie> categories=List.of();
    public List<Vehicule> getVehicules(){return vehicules;}public List<Categorie> getCategories(){return categories;}
    public List<String> getCarburants(){return List.of("ESSENCE","DIESEL","HYBRIDE","ELECTRIQUE");}
    public List<String> getBoites(){return List.of("MANUELLE","AUTOMATIQUE");}
    @Override public void prepare(){categories=s().categories().actives();}
    private VehiculeFiltre filtre(){return new VehiculeFiltre(categorieId,carburant,boite,decimal(prixMin,"prixMin",false),decimal(prixMax,"prixMax",false),facultative(dateDebut,"dateDebut"),facultative(dateFin,"dateFin"));}
    @Override protected void validationFormulaire(){filtre();}
    @Override public String execute(){return afficher(()->{vehicules=paginer(s().vehicules().rechercher(filtre(),page()));return SUCCESS;});}

}
