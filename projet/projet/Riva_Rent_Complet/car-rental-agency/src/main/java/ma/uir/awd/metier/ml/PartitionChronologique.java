package ma.uir.awd.metier.ml;
import ma.uir.awd.model.HistoriqueLocation;
import java.time.LocalDateTime;
import java.util.*;
public record PartitionChronologique(List<HistoriqueLocation> train,List<HistoriqueLocation> test,
                                     LocalDateTime coupure,int nonTermineesACoupure) {
    public static PartitionChronologique diviser(List<HistoriqueLocation> source){
        if(source.size()<2)throw new IllegalArgumentException("Historique insuffisant");
        List<HistoriqueLocation> ordonne=source.stream().sorted(Comparator.comparing(HistoriqueLocation::depart)).toList();
        int index=Math.min(ordonne.size()-1,(int)Math.floor(ordonne.size()*.8));
        LocalDateTime coupure=ordonne.get(index).depart();
        List<HistoriqueLocation> train=ordonne.stream().filter(h->h.depart().isBefore(coupure)&&h.retour().isBefore(coupure)).toList();
        List<HistoriqueLocation> test=ordonne.stream().filter(h->!h.depart().isBefore(coupure)).toList();
        return new PartitionChronologique(train,test,coupure,ordonne.size()-train.size()-test.size());
    }
}
