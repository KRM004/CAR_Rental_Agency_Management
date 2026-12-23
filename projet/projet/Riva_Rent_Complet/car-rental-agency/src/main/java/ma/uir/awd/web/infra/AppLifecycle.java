package ma.uir.awd.web.infra;
import javax.servlet.*;
import ma.uir.awd.util.*;
public final class AppLifecycle implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent event){
        try{Services.get().ml().chargerAuDemarrage();}
        catch(RuntimeException e){event.getServletContext().log("AWD : base indisponible au démarrage ; reconnexion paresseuse.",e);}
    }
    @Override public void contextDestroyed(ServletContextEvent event){HibernateUtil.fermer();}
}
