package ma.uir.awd.bonus;
import ma.uir.awd.model.Categorie;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import javax.persistence.LockModeType;
import java.util.Optional;
public interface CategorieRepository extends JpaRepository<Categorie,Integer>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Categorie c where c.id=:id")
 Optional<Categorie> lock(@Param("id")Integer id);
}
