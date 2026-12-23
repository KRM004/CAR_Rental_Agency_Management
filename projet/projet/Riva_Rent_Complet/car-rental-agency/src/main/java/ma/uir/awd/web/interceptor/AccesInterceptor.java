package ma.uir.awd.web.interceptor;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;
import org.apache.struts2.ServletActionContext;
import javax.servlet.http.*;
import ma.uir.awd.web.*;
import ma.uir.awd.metier.*;
import ma.uir.awd.model.Role;
import ma.uir.awd.util.Services;
import java.util.logging.Logger;

/** Autorisation AVANT defaultStack. L'action ne manipule jamais HttpServletRequest. */
public final class AccesInterceptor extends AbstractInterceptor {
    private static final Logger LOG=Logger.getLogger(AccesInterceptor.class.getName());
    private String verbe="GET";
    public void setVerbe(String v){verbe=v;}
    @Override public String intercept(ActionInvocation inv)throws Exception{
        HttpServletRequest req=ServletActionContext.getRequest();
        HttpServletResponse resp=ServletActionContext.getResponse();
        if(!verbe.equalsIgnoreCase(req.getMethod())){resp.setHeader("Allow",verbe);return "methodnotallowed";}
        BaseAction a=(BaseAction)inv.getAction();
        String ns=inv.getProxy().getNamespace();
        boolean prive="/admin".equals(ns)||"/agent".equals(ns)||"/client".equals(ns)||"deconnexion".equals(inv.getProxy().getActionName());
        try{
            HttpSession session=req.getSession(false);
            Compte c=null;
            if(session!=null&&session.getAttribute("awd.uid") instanceof Integer id){
                try{c=Services.get().utilisateurs().session(id);}
                catch(ErreurMetier e){session.invalidate();}
            }
            a.attacherCompte(c);
            if(prive&&c==null)return "login";
            if(("/admin".equals(ns)&&c.role()!=Role.ADMIN)||("/agent".equals(ns)&&c.role()!=Role.AGENT)||("/client".equals(ns)&&c.role()!=Role.CLIENT))return "forbidden";
            if(prive||c!=null)resp.setHeader("Cache-Control","no-store");
            inv.addPreResultListener((invocation,result)->{
                if(a instanceof LoginAction login && login.getPrincipalLogin()!=null &&
                   ("admin".equals(result)||"agent".equals(result)||"client".equals(result))){
                    HttpSession ancienne=req.getSession(false);
                    if(ancienne!=null)ancienne.invalidate();
                    HttpSession nouvelle=req.getSession(true);
                    nouvelle.setAttribute("awd.uid",login.getPrincipalLogin().id());
                }
                if(a instanceof LogoutAction&&"success".equals(result)){
                    HttpSession ancienne=req.getSession(false);if(ancienne!=null)ancienne.invalidate();
                }
                if("error".equals(result))resp.setStatus(500);
                if("refus".equals(result)||"invalid.token".equals(result))resp.setStatus(409);
            });
            return inv.invoke();
        }catch(ErreurMetier e){
            a.addActionError(a.getText(e.getMessage()));
            return switch(e.getType()){case NOTFOUND->"notfound";case FORBIDDEN->"forbidden";default->"refus";};
        }catch(RuntimeException ex){
            LOG.warning("Erreur interne pendant une requête AWD : "+ex.getClass().getSimpleName());
            resp.setStatus(500);return "error";
        }
    }
}
