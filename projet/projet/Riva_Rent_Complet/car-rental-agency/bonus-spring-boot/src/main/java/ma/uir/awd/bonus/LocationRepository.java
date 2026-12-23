package ma.uir.awd.bonus;
import ma.uir.awd.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface LocationRepository extends JpaRepository<Location,Integer>{
 @Query("select count(l.id) from Location l where l.reservation.vehicule.id=:id and l.statut=:statut")
 long countEnCours(@Param("id")Integer id,@Param("statut")StatutLocation statut);
}
