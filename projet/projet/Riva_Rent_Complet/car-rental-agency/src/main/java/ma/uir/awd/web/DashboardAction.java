package ma.uir.awd.web;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.*;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import com.opensymphony.xwork2.Preparable;
import java.util.*;
import java.time.*;
import java.math.*;

public final class DashboardAction extends BaseAction {
    private String dateDebut;
    public String getDateDebut(){return dateDebut;}
    @StrutsParameter public void setDateDebut(String value){dateDebut=value;}
    private String dateFin;
    public String getDateFin(){return dateFin;}
    @StrutsParameter public void setDateFin(String value){dateFin=value;}

    public static final class Point {
        private final String libelle;private final BigDecimal montant;
        Point(String l,BigDecimal m){libelle=l;montant=m;}
        public String getLibelle(){return libelle;}public BigDecimal getMontant(){return montant;}
    }
    private Dashboard dashboard;private List<Point> mois=List.of(),categories=List.of();
    public List<Point> getMois(){return mois;}public List<Point> getCategories(){return categories;}
    public long getDisponibles(){return dashboard==null?0:dashboard.disponibles();}
    public long getLoues(){return dashboard==null?0:dashboard.loues();}
    public long getMaintenance(){return dashboard==null?0:dashboard.maintenance();}
    public long getRetards(){return dashboard==null?0:dashboard.retards();}
    public BigDecimal getRevenus(){return dashboard==null?BigDecimal.ZERO:dashboard.revenusHt();}
    private void datesParDefaut(){if(dateDebut==null||dateDebut.isBlank())dateDebut=aujourdHui().minusMonths(11).withDayOfMonth(1).toString();if(dateFin==null||dateFin.isBlank())dateFin=aujourdHui().plusDays(1).toString();}
    @Override protected void validationFormulaire(){datesParDefaut();Regles.periode(date(dateDebut,"dateDebut"),date(dateFin,"dateFin"));}
    @Override public String execute(){return afficher(()->{
        datesParDefaut();dashboard=s().dashboard().calculer(acteur(),date(dateDebut,"dateDebut"),date(dateFin,"dateFin"));
        mois=dashboard.parMois().stream().map(p->new Point(String.format(java.util.Locale.ROOT,"%04d-%02d",p.annee(),p.mois()),p.montant())).toList();
        categories=dashboard.parCategorie().stream().map(p->new Point(p.categorie(),p.montant())).toList();return SUCCESS;
    });}

}
