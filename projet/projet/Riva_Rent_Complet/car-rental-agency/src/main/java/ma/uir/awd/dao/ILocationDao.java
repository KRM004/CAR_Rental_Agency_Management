package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface ILocationDao extends ICrudDao<Location> {
    Integer vehiculeId(Integer id);
    Location lock(Integer id);
    Location findDetail(Integer id);
    Location findByReservation(Integer reservationId);
    long countConflicts(Integer vehiculeId,LocalDate debut,LocalDate fin,LocalDate today);
    long countEnCours(Integer vehiculeId);
    long countRetards(LocalDate today);
    List<Location> findEnCours(PageRequest page);
    List<Location> findByAgent(Integer agentId,PageRequest page);
    List<HistoriqueLocation> findHistorique();
    List<HistoriqueLocation> findHistoriqueClient(Integer clientId,LocalDateTime avant);
}
