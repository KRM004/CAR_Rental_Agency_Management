package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.util.List;
public interface ICategorieMetier {
    List<Categorie> actives();
    List<Categorie> lister(Integer admin,PageRequest page);
    Categorie consulter(Integer admin,Integer id);
    Categorie enregistrer(Integer admin,Integer id,String nom);
    void desactiver(Integer admin,Integer id);
}
