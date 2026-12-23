package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IEquipementDao extends ICrudDao<Equipement> {
    List<Equipement> findDisponibles();
    List<Equipement> findByIds(Set<Integer> ids);
}
