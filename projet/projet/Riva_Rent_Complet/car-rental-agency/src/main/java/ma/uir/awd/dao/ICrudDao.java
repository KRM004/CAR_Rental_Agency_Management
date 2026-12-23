package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.List;
public interface ICrudDao<T extends BaseEntite> {
    T findById(Integer id);
    List<T> findAll(PageRequest page);
    T save(T entite);
    T update(T entite);
    void delete(Integer id);
}
