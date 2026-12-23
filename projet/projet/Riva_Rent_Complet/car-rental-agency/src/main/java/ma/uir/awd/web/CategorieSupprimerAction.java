package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class CategorieSupprimerAction extends BaseAction {
    @Override public String execute(){return mutation(()->{s().categories().desactiver(acteur(),identifiant());flash("success.operation");return SUCCESS;},false);}
}
