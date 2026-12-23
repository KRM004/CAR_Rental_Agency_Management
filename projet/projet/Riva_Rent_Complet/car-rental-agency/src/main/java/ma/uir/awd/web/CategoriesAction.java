package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class CategoriesAction extends BaseAction {

    private List<Categorie> categories=List.of();
    public List<Categorie> getCategories(){return categories;}
    @Override public String execute(){return afficher(()->{categories=paginer(s().categories().lister(acteur(),page()));return SUCCESS;});}

}
