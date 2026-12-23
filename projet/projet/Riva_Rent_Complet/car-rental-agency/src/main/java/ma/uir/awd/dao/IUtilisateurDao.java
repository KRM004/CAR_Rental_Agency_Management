package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IUtilisateurDao extends ICrudDao<Utilisateur> {
    Utilisateur findByEmail(String email);
    Utilisateur lock(Integer id);
    long countActifsAdmin();
    java.util.List<Integer> lockAdministrateurs();
}
