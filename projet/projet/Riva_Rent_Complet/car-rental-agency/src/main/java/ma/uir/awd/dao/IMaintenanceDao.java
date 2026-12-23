package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IMaintenanceDao extends ICrudDao<Maintenance> {
    Integer vehiculeId(Integer id);
    Maintenance lock(Integer id);
    long countOuvertes(Integer vehiculeId);
    List<Maintenance> findByVehicule(Integer vehiculeId,PageRequest page);
}
