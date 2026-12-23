package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.util.List;
public interface IUtilisateurMetier {
    Compte connecter(String email,String motDePasse);
    Compte inscrire(String nom,String email,String motDePasse);
    Compte session(Integer id);
    List<Compte> lister(Integer adminId,PageRequest page);
    Compte consulter(Integer adminId,Integer id);
    Compte enregistrer(Integer adminId,Integer id,String nom,String email,String motDePasse,Role role);
    void desactiver(Integer adminId,Integer id);
}
