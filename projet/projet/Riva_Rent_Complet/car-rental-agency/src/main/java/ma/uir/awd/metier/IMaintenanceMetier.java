package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.math.BigDecimal;
import java.util.List;
public interface IMaintenanceMetier {
    List<Maintenance> lister(Integer agentId,PageRequest page);
    List<Maintenance> historiqueVehicule(Integer agentId,Integer vehiculeId,PageRequest page);
    Maintenance consulter(Integer agentId,Integer id);
    Maintenance ouvrir(Integer agentId,Integer vehiculeId,String type,Integer km);
    Maintenance cloturer(Integer agentId,Integer maintenanceId,BigDecimal cout,Integer km);
}
