package ma.uir.awd.metier;
import java.time.LocalDateTime;
public record InfoModele(boolean entraine,Integer version,LocalDateTime dateEntrainement,String metriques) {
    public static InfoModele absent(){return new InfoModele(false,null,null,"Modèle non entraîné");}
}
