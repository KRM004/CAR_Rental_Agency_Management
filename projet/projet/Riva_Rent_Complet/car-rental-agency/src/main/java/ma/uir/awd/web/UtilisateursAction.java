package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class UtilisateursAction extends BaseAction {

    private List<Compte> utilisateurs=List.of();
    public List<Compte> getUtilisateurs(){return utilisateurs;}
    @Override public String execute(){return afficher(()->{utilisateurs=paginer(s().utilisateurs().lister(acteur(),page()));return SUCCESS;});}

}
