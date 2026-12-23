package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class LoginAction extends BaseAction {
    private String email;
    public String getEmail(){return email;}
    @StrutsParameter public void setEmail(String value){email=value;}
    private String motDePasse;
    public String getMotDePasse(){return motDePasse;}
    @StrutsParameter public void setMotDePasse(String value){motDePasse=value;}

    private Compte principalLogin;
    public Compte getPrincipalLogin(){return principalLogin;}
    @Override public String input(){return INPUT;}
    @Override protected void validationFormulaire(){obligatoire(email,"email");obligatoire(motDePasse,"motDePasse");}
    @Override public String execute(){return mutation(()->{
        principalLogin=s().utilisateurs().connecter(email,motDePasse);motDePasse=null;
        return switch(principalLogin.role()){case ADMIN->"admin";case AGENT->"agent";case CLIENT->"client";};
    },true);}

}
