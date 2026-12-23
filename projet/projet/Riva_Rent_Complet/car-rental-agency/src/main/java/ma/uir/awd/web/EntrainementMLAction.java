package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class EntrainementMLAction extends BaseAction {
    @Override public String execute(){return mutation(()->{s().ml().entrainer(acteur());flash("success.ml");return SUCCESS;},false);}
}
