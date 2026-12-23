package ma.uir.awd.bonus;
import ma.uir.awd.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import javax.persistence.LockModeType;
import java.util.Optional;
public interface VehiculeRepository extends JpaRepository<Vehicule,Integer>,JpaSpecificationExecutor<Vehicule>{
    Optional<Vehicule> findByImmatriculation(String immatriculation);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select v from Vehicule v where v.id=:id")
    Optional<Vehicule> lock(@Param("id")Integer id);
}
