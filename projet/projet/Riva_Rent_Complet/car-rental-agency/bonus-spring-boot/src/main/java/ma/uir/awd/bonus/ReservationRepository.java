package ma.uir.awd.bonus;
import ma.uir.awd.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
public interface ReservationRepository extends JpaRepository<Reservation,Integer>{
 @Query("select count(r.id) from Reservation r where r.vehicule.id=:vid and r.statut=:statut and r.dateFin>:date")
 long countFutures(@Param("vid")Integer id,@Param("statut")StatutReservation statut,@Param("date")LocalDate date);
}
