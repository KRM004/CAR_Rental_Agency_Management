package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class MLAction extends BaseAction {

    private InfoModele info;
    public boolean isEntraine(){return info!=null&&info.entraine();}
    public Integer getVersion(){return info==null?null:info.version();}
    public String getDateEntrainement(){return info==null||info.dateEntrainement()==null?"":info.dateEntrainement().toString();}
    public String getMetriques(){return info==null?"":info.metriques();}
    @Override public String execute(){return afficher(()->{info=s().ml().consulter(acteur());return SUCCESS;});}

}
