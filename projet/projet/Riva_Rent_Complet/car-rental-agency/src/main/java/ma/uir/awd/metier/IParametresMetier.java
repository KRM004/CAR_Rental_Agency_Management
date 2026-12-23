package ma.uir.awd.metier;
import ma.uir.awd.model.Parametres;
import java.math.BigDecimal;
public interface IParametresMetier {
    Parametres consulter(Integer adminId);
    Parametres enregistrer(Integer adminId,BigDecimal tva,BigDecimal penalite);
}
