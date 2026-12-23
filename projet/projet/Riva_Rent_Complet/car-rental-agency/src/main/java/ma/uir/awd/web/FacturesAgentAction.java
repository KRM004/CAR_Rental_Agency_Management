package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class FacturesAgentAction extends BaseAction {

    private List<Facture> factures=List.of();
    public List<Facture> getFactures(){return factures;}
    @Override public String execute(){return afficher(()->{factures=paginer(s().factures().facturesAgent(acteur(),page()));return SUCCESS;});}

}
