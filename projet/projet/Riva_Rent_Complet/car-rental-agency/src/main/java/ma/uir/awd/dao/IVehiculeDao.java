package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IVehiculeDao extends ICrudDao<Vehicule> {
    Vehicule lock(Integer id);
    Vehicule findByImmatriculation(String immatriculation);
    List<Vehicule> rechercher(VehiculeFiltre filtre, LocalDate aujourdHui, PageRequest page);
    long compterActifs(StatutVehicule statut);
    long compterActifsCategorie(Integer categorieId);
}
