package ma.uir.awd.metier;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class CalculFactureTest {
    private static BigDecimal m(String x){return new BigDecimal(x);}
    @Test void factureRetard(){
        FactureCalcul c=CalculFacture.calculer(LocalDate.of(2026,1,1),LocalDate.of(2026,1,4),LocalDate.of(2026,1,3),m("350"),m("30"),m("20"),m("10"));
        assertEquals(3,c.jours());assertEquals(1,c.retard());
        assertEquals(m("1050.00"),c.location());assertEquals(m("90.00"),c.equipements());
        assertEquals(m("35.00"),c.penalite());assertEquals(m("235.00"),c.tva());assertEquals(m("1410.00"),c.total());
    }
    @Test void retourMemeJour(){
        LocalDate d=LocalDate.of(2026,1,1);
        FactureCalcul c=CalculFacture.calculer(d,d,d.plusDays(2),m("350"),m("0"),m("20"),m("10"));
        assertEquals(1,c.jours());assertEquals(0,c.retard());assertEquals(m("420.00"),c.total());
    }
    @Test void retourAvantDepartRefuse(){
        LocalDate d=LocalDate.of(2026,1,1);
        assertThrows(ErreurMetier.class,()->CalculFacture.calculer(d,d.minusDays(1),d.plusDays(2),m("350"),m("0"),m("20"),m("10")));
    }
    @Test void arrondiHalfUp(){
        LocalDate d=LocalDate.of(2026,1,1);
        FactureCalcul c=CalculFacture.calculer(d,d,d.plusDays(1),m("0.05"),m("0"),m("10"),m("0"));
        assertEquals(m("0.01"),c.tva());assertEquals(m("0.06"),c.total());
    }
}
