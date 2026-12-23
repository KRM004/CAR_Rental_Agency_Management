package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.util.List;
public interface IVehiculeMetier {
    List<Vehicule> rechercher(VehiculeFiltre filtre,PageRequest page);
    Vehicule detailPublic(Integer id);
    List<Vehicule> lister(Integer agentId,PageRequest page);
    Vehicule consulter(Integer agentId,Integer id);
    Vehicule enregistrer(Integer agentId,Integer id,VehiculeDemande demande);
    void desactiver(Integer agentId,Integer id);
}
