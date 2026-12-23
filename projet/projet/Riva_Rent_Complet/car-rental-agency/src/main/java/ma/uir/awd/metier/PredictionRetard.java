package ma.uir.awd.metier;
public record PredictionRetard(boolean disponible,Boolean risqueRetard,Integer version,String message) {
    public static PredictionRetard indisponible(){return new PredictionRetard(false,null,null,"Modèle non entraîné");}
}
