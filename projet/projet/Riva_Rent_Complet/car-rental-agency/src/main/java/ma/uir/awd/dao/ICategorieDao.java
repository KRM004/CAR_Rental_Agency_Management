package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface ICategorieDao extends ICrudDao<Categorie> {
    Categorie findByNom(String nom);
    Categorie lock(Integer id);
    List<Categorie> findActives();
}
