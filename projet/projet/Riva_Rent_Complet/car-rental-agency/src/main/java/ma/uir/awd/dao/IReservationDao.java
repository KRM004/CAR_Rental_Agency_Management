package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IReservationDao extends ICrudDao<Reservation> {
    Integer vehiculeId(Integer id);
    Reservation findDetail(Integer id);
    Reservation lock(Integer id);
    long countConflicts(Integer vehiculeId, LocalDate debut, LocalDate fin);
    long countConfirmationsFutures(Integer vehiculeId, LocalDate date);
    List<Reservation> findByClient(Integer clientId, PageRequest page);
    List<Reservation> findConfirmations(LocalDate date, PageRequest page);
}
