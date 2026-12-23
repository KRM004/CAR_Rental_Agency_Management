package ma.uir.awd.metier.ml;
import ma.uir.awd.model.HistoriqueLocation;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Extraction déterministe : seules les locations déjà terminées à la date de prédiction sont utilisées. */
public final class Features {
    private Features(){}
    public static Map<String,Double> calculer(Integer categorieId,LocalDate debut,LocalDate fin,
       LocalDateTime instantPrediction,int equipements,List<HistoriqueLocation> historiqueClient) {
        long nb=0,retards=0;
        for(HistoriqueLocation h:historiqueClient){
            if(h.retour().isBefore(instantPrediction)){nb++;if(h.enRetard())retards++;}
        }
        Map<String,Double> f=new TreeMap<>();
        f.put("duree_prevue",(double)ChronoUnit.DAYS.between(debut,fin));
        f.put("mois_"+debut.getMonthValue(),1.0);
        f.put("jour_"+debut.getDayOfWeek().getValue(),1.0);
        f.put("categorie_"+categorieId,1.0);
        f.put("nb_equipements",(double)equipements);
        f.put("locations_passees",(double)nb);
        f.put("proportion_retards",nb==0?0.0:(double)retards/nb);
        return f;
    }
}
