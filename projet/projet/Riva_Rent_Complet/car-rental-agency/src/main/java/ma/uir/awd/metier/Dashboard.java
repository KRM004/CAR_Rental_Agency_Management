package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.math.BigDecimal;
import java.util.List;
public record Dashboard(long disponibles,long loues,long maintenance,long retards,BigDecimal revenusHt,List<RevenuMois> parMois,List<RevenuCategorie> parCategorie) {}
