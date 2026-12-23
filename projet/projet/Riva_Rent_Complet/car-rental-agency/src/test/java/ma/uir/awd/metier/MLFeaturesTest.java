package ma.uir.awd.metier;
import ma.uir.awd.metier.ml.*;
import ma.uir.awd.model.HistoriqueLocation;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class MLFeaturesTest {
    private final LocalDate d=LocalDate.of(2026,1,1);
    private HistoriqueLocation loc(int jour,int duree,int retard){
        LocalDate debut=d.plusDays(jour);
        return new HistoriqueLocation(1,1,debut.atStartOfDay(),debut.plusDays(duree+retard).atStartOfDay(),debut,debut.plusDays(duree),0);
    }
    @Test void jamaisDeFuiteDuFutur(){
        Map<String,Double> f=Features.calculer(1,d.plusDays(5),d.plusDays(8),d.plusDays(5).atStartOfDay(),2,List.of(loc(0,1,1),loc(4,2,1),loc(9,1,0)));
        assertEquals(1.0,f.get("locations_passees").doubleValue());
        assertEquals(1.0,f.get("proportion_retards").doubleValue());
    }
    @Test void coupureChronologique(){
        List<HistoriqueLocation> data=java.util.stream.IntStream.range(0,20).mapToObj(i->loc(i*2,1,0)).toList();
        PartitionChronologique p=PartitionChronologique.diviser(data);
        assertEquals(16,p.train().size());assertEquals(4,p.test().size());
        assertTrue(p.train().stream().allMatch(h->h.retour().isBefore(p.coupure())));
        assertTrue(p.test().stream().noneMatch(h->h.depart().isBefore(p.coupure())));
    }
    @Test void f1EtBaseline(){
        Mesures m=Mesures.compter(List.of(true,true,false,false),List.of(true,false,true,false));
        assertEquals(1,m.tp());assertEquals(1,m.fp());assertEquals(1,m.fn());assertEquals(1,m.tn());
        assertEquals(.5,m.f1(),1e-12);
        assertEquals(0,Mesures.compter(List.of(true,false),List.of(false,false)).f1(),1e-12);
    }
}
