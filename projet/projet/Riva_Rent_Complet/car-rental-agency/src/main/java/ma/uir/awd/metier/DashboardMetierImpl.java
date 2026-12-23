package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import java.time.*;import java.math.BigDecimal;import java.util.*;
public final class DashboardMetierImpl implements IDashboardMetier {
    private final IVehiculeDao vehicules;private final ILocationDao locations;private final IFactureDao factures;
    private final Acces acces;private final ITransactionDao tx;private final Clock clock;
    public DashboardMetierImpl(IVehiculeDao v,ILocationDao l,IFactureDao f,IUtilisateurDao u,ITransactionDao tx,Clock c){
        vehicules=v;locations=l;factures=f;acces=new Acces(u);this.tx=tx;clock=c;}
    @Override public Dashboard calculer(Integer id,LocalDate debut,LocalDate fin){return tx.dansTransaction(()->{
        acces.exiger(id,Role.ADMIN);Regles.periode(debut,fin);
        List<RevenuMois> mois=factures.revenusParMois(debut.atStartOfDay(),fin.atStartOfDay());
        List<RevenuCategorie> cats=factures.revenusParCategorie(debut.atStartOfDay(),fin.atStartOfDay());
        BigDecimal total=mois.stream().map(RevenuMois::montant).reduce(BigDecimal.ZERO,BigDecimal::add);
        return new Dashboard(vehicules.compterActifs(StatutVehicule.DISPONIBLE),vehicules.compterActifs(StatutVehicule.LOUE),
            vehicules.compterActifs(StatutVehicule.MAINTENANCE),locations.countRetards(LocalDate.now(clock)),total,mois,cats);
    });}
}
