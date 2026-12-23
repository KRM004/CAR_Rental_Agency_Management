package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;
import org.apache.struts2.action.UploadedFilesAware;
import org.apache.struts2.dispatcher.multipart.UploadedFile;
import ma.uir.awd.util.StockagePhotos;
import java.io.*;

public final class VehiculeFormAction extends BaseAction implements Preparable, UploadedFilesAware {
    private Integer categorieId;
    public Integer getCategorieId(){return categorieId;}
    @StrutsParameter public void setCategorieId(Integer value){categorieId=value;}
    private String marque;
    public String getMarque(){return marque;}
    @StrutsParameter public void setMarque(String value){marque=value;}
    private String modele;
    public String getModele(){return modele;}
    @StrutsParameter public void setModele(String value){modele=value;}
    private String immatriculation;
    public String getImmatriculation(){return immatriculation;}
    @StrutsParameter public void setImmatriculation(String value){immatriculation=value;}
    private String carburant;
    public String getCarburant(){return carburant;}
    @StrutsParameter public void setCarburant(String value){carburant=value;}
    private String boite;
    public String getBoite(){return boite;}
    @StrutsParameter public void setBoite(String value){boite=value;}
    private Integer nombrePlaces;
    public Integer getNombrePlaces(){return nombrePlaces;}
    @StrutsParameter public void setNombrePlaces(Integer value){nombrePlaces=value;}
    private String tarifJournalier;
    public String getTarifJournalier(){return tarifJournalier;}
    @StrutsParameter public void setTarifJournalier(String value){tarifJournalier=value;}
    private Integer kilometrage;
    public Integer getKilometrage(){return kilometrage;}
    @StrutsParameter public void setKilometrage(Integer value){kilometrage=value;}

    private List<Categorie> categories=List.of();private List<UploadedFile> fichiers=List.of();
    public List<Categorie> getCategories(){return categories;}
    public List<String> getCarburants(){return List.of("ESSENCE","DIESEL","HYBRIDE","ELECTRIQUE");}
    public List<String> getBoites(){return List.of("MANUELLE","AUTOMATIQUE");}
    @Override public void prepare(){categories=s().categories().actives();}
    @Override public void withUploadedFiles(List<UploadedFile> uploads){fichiers=uploads==null?List.of():List.copyOf(uploads);}
    @Override public String input(){return afficher(()->{
        if(getId()!=null){
            Vehicule v=s().vehicules().consulter(acteur(),identifiant());categorieId=v.getCategorie().getId();marque=v.getMarque();modele=v.getModele();
            immatriculation=v.getImmatriculation();carburant=v.getCarburant();boite=v.getBoite();nombrePlaces=v.getNombrePlaces();
            tarifJournalier=v.getTarifJournalier().toPlainString();kilometrage=v.getKilometrage();
        }
        return INPUT;
    });}
    @Override protected void validationFormulaire(){
        if(categorieId==null)addFieldError("categorieId",getText("error.required"));
        Regles.texte(marque,100,"marque");Regles.texte(modele,100,"modele");Regles.immatriculation(immatriculation);
        if(!getCarburants().contains(carburant))addFieldError("carburant",getText("error.required"));
        if(!getBoites().contains(boite))addFieldError("boite",getText("error.required"));
        Regles.entier(nombrePlaces,1,Integer.MAX_VALUE,"nombrePlaces");Regles.entier(kilometrage,0,Integer.MAX_VALUE,"kilometrage");
        decimal(tarifJournalier,"tarifJournalier",true);
        if(fichiers.size()>1)addFieldError("photo",getText("error.photo.invalid"));
    }
    @Override public String execute(){return mutation(()->{
        StockagePhotos stockage=StockagePhotos.configure();String cle=null;boolean enregistre=false;
        try{
            if(!fichiers.isEmpty()){
                Object contenu=fichiers.get(0).getContent();
                if(!(contenu instanceof File file))throw ErreurMetier.invalide("photo","error.photo.invalid");
                try(InputStream in=new FileInputStream(file)){cle=stockage.enregistrer(in);}
                catch(IOException ex){throw ErreurMetier.invalide("photo","error.photo.invalid");}
            }
            VehiculeDemande d=new VehiculeDemande(categorieId,marque,modele,immatriculation,carburant,boite,nombrePlaces,decimal(tarifJournalier,"tarifJournalier",true),kilometrage,cle);
            s().vehicules().enregistrer(acteur(),getId(),d);enregistre=true;flash("success.enregistrement");return SUCCESS;
        }finally{if(!enregistre&&cle!=null)try{stockage.supprimer(cle);}catch(IOException ex){java.util.logging.Logger.getLogger(getClass().getName()).warning("Photo temporaire non supprimée");}}
    },true);}

}
