package ma.uir.awd.metier;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.model.*;
final class Acces {
    private final IUtilisateurDao utilisateurs;
    Acces(IUtilisateurDao utilisateurs){this.utilisateurs=utilisateurs;}
    Utilisateur authentifie(Integer acteur){
        Utilisateur u=acteur==null?null:utilisateurs.findById(acteur);
        if(u==null||!u.isActif())throw ErreurMetier.interdit();
        return u;
    }
    Utilisateur exiger(Integer acteur,Role role){
        Utilisateur u=authentifie(acteur);
        if(u.getRole()!=role)throw ErreurMetier.interdit();
        return u;
    }
}
