package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import java.math.BigDecimal;
public final class ParametresMetierImpl implements IParametresMetier {
    private final IParametresDao dao;private final ITransactionDao tx;private final Acces acces;
    public ParametresMetierImpl(IParametresDao dao,IUtilisateurDao u,ITransactionDao tx){this.dao=dao;this.tx=tx;acces=new Acces(u);}
    @Override public Parametres consulter(Integer admin){acces.exiger(admin,Role.ADMIN);return Regles.requis(dao.findById(1),"error.settings.missing");}
    @Override public Parametres enregistrer(Integer admin,BigDecimal tva,BigDecimal p){return tx.dansTransaction(()->{
        acces.exiger(admin,Role.ADMIN);Parametres x=Regles.requis(dao.lockConfiguration(),"error.settings.missing");
        x.setTauxTva(Regles.taux(tva,"tauxTva"));x.setTauxPenalite(Regles.taux(p,"tauxPenalite"));return dao.update(x);
    });}
}
