package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IFactureDao extends ICrudDao<Facture> {
    Facture findDetail(Integer id);
    Facture findByLocation(Integer id);
    List<Facture> findByClient(Integer id,PageRequest page);
    List<Facture> findByAgent(Integer id,PageRequest page);
    List<RevenuMois> revenusParMois(LocalDateTime debut,LocalDateTime fin);
    List<RevenuCategorie> revenusParCategorie(LocalDateTime debut,LocalDateTime fin);
}
