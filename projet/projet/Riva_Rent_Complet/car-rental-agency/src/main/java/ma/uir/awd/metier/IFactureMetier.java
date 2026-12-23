package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.util.List;
public interface IFactureMetier {
    Facture emettrePourRetour(Integer agentId,Integer locationId);
    Facture consulter(Integer acteurId,Integer factureId);
    List<Facture> mesFactures(Integer clientId,PageRequest page);
    List<Facture> facturesAgent(Integer agentId,PageRequest page);
    List<Facture> toutes(Integer adminId,PageRequest page);
}
