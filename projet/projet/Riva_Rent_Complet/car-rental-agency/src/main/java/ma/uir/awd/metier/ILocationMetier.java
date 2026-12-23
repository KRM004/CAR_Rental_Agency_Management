package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.util.List;
public interface ILocationMetier {
    Location remettre(Integer agentId,Integer reservationId,Integer kilometrage,Integer carburant);
    Facture retourner(Integer agentId,Integer locationId,Integer kilometrage,Integer carburant);
    boolean estEnRetard(Location location);
    Location consulter(Integer acteurId,Integer id);
    List<Location> enCours(Integer agentId,PageRequest page);
    List<Location> historiqueAgent(Integer agentId,PageRequest page);
    List<Location> toutes(Integer adminId,PageRequest page);
}
