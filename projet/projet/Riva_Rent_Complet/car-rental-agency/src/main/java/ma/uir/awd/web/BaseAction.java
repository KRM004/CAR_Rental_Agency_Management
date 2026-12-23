package ma.uir.awd.web;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.action.SessionAware;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import ma.uir.awd.util.Services;
import java.util.*;
import java.util.function.Supplier;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.sql.SQLException;

/** Entrées de formulaire explicites. Aucun DAO ni ServletActionContext dans les Actions. */
public abstract class BaseAction extends ActionSupport implements SessionAware {
    private Map<String,Object> session=Map.of();
    private Compte courant;
    private Integer offset=0;
    private Integer id;
    private boolean listeSuivante;
    private boolean flashLu; private String flashMessage;
    @Override public void withSession(Map<String,Object> session){this.session=session;}
    public final void attacherCompte(Compte compte){courant=compte;} // uniquement l'intercepteur
    public Compte getCourant(){return courant;}
    public String getRoleNom(){return courant==null?"":courant.role().name();}
    protected Integer acteur(){if(courant==null)throw ErreurMetier.interdit();return courant.id();}
    protected Services s(){return Services.get();}
    @StrutsParameter public void setId(Integer id){this.id=id;}
    public Integer getId(){return id;}
    @StrutsParameter public void setOffset(Integer offset){this.offset=offset;}
    public Integer getOffset(){return offset==null?0:Math.max(0,offset);}
    public int getPrecedent(){return Math.max(0,getOffset()-25);}
    public int getSuivant(){return Math.min(Integer.MAX_VALUE-25,getOffset())+25;}
    public boolean isListeSuivante(){return listeSuivante;}
    protected PageRequest page(){return new PageRequest(Math.min(getOffset(),1_000_000),25);}
    protected <T> List<T> paginer(List<T> rows){listeSuivante=rows.size()==25;return rows;}
    public String getFlash(){if(!flashLu){flashLu=true;if(session!=null&&!session.isEmpty()){Object m=session.remove("awd.flash");flashMessage=m instanceof String x?x:null;}}return flashMessage;}
    protected void flash(String cle){session.put("awd.flash",getText(cle));}
    protected void validationFormulaire(){}
    @Override public final void validate(){
        try{validationFormulaire();}
        catch(ErreurMetier e){signaler(e);}
    }
    protected void signaler(ErreurMetier e){
        if(e.getChamp()!=null)addFieldError(e.getChamp(),getText(e.getMessage()));
        else addActionError(getText(e.getMessage()));
    }
    protected String afficher(Supplier<String> t){
        try{return t.get();}catch(ErreurMetier e){signaler(e);return switch(e.getType()){case NOTFOUND->"notfound";case FORBIDDEN->"forbidden";default->INPUT;};}
    }
    protected String mutation(Supplier<String> t,boolean formulaire){
        try{return t.get();}catch(ErreurMetier e){signaler(e);return switch(e.getType()){
            case NOTFOUND->"notfound";case FORBIDDEN->"forbidden";default->formulaire?INPUT:"refus";
        };}catch(RuntimeException e){
            // Contrainte concurrente (unicité/FK) sans fuite de SQL vers la JSP.
            for(Throwable x=e;x!=null;x=x.getCause()){
                if(x instanceof SQLException sql&&sql.getSQLState()!=null&&sql.getSQLState().startsWith("23")){
                    addActionError(getText("error.constraint"));return formulaire?INPUT:"refus";
                }
                if(x.getCause()==x)break;
            }
            throw e;
        }
    }
    protected static LocalDate date(String v,String champ){
        if(v==null||v.isBlank())throw ErreurMetier.invalide(champ,"error.date.required");
        try{return LocalDate.parse(v);}catch(DateTimeParseException e){throw ErreurMetier.invalide(champ,"error.date.invalid");}
    }
    protected static LocalDate facultative(String v,String champ){return v==null||v.isBlank()?null:date(v,champ);}
    protected static BigDecimal decimal(String v,String champ,boolean obligatoire){
        if(v==null||v.isBlank()){if(obligatoire)throw ErreurMetier.invalide(champ,"error.amount.invalid");return null;}
        try{return Regles.montant(new BigDecimal(v.replace(',','.')),champ);}
        catch(NumberFormatException e){throw ErreurMetier.invalide(champ,"error.amount.invalid");}
    }
    protected Integer identifiant(){if(id==null||id<=0)throw ErreurMetier.absent("error.id.invalid");return id;}
    protected void obligatoire(String v,String champ){if(v==null||v.isBlank())addFieldError(champ,getText("error.required"));}
    protected LocalDate aujourdHui(){return LocalDate.now(ZoneId.of("Africa/Casablanca"));}
}
