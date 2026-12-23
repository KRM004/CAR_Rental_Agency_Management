package ma.uir.awd.bonus;
import ma.uir.awd.model.Maintenance;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface MaintenanceRepository extends JpaRepository<Maintenance,Integer>{
 @Query("select count(m.id) from Maintenance m where m.vehicule.id=:id and m.dateFin is null")
 long countOuvertes(@Param("id")Integer id);
}
