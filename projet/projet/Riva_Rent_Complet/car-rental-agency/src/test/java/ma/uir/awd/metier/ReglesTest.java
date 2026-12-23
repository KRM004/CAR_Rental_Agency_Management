package ma.uir.awd.metier;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class ReglesTest {
    private final LocalDate d=LocalDate.of(2026,1,10);
    @Test void chevauchement(){
        assertTrue(Regles.chevauchement(d,d.plusDays(4),d.plusDays(1),d.plusDays(2)));
        assertTrue(Regles.chevauchement(d,d.plusDays(4),d.plusDays(3),d.plusDays(5)));
        assertTrue(Regles.chevauchement(d,d.plusDays(4),d,d.plusDays(4)));
        assertFalse(Regles.chevauchement(d,d.plusDays(4),d.plusDays(4),d.plusDays(6)));
        assertFalse(Regles.chevauchement(d,d.plusDays(4),d.minusDays(2),d));
    }
    @Test void periodeInvalide(){
        assertThrows(ErreurMetier.class,()->Regles.periode(d,d));
        assertThrows(ErreurMetier.class,()->Regles.periode(d,d.minusDays(1)));
        assertThrows(ErreurMetier.class,()->Regles.periodeFuture(d,d.plusDays(1),d.plusDays(2)));
    }
    @Test void texteUtf8EtValidation(){
        assertEquals("O'Neil éèà",Regles.texte("O'Neil éèà",100,"nom"));
        assertEquals("<script>x</script>",Regles.texte("<script>x</script>",100,"nom")); // échappement dans JSP Phase 3
        assertThrows(ErreurMetier.class,()->Regles.email("abc"));
        assertThrows(ErreurMetier.class,()->Regles.texte(" ",100,"nom"));
        assertThrows(ErreurMetier.class,()->Regles.photo("../secret"));
        assertThrows(ErreurMetier.class,()->Regles.motDePasse("é".repeat(37)));
    }
}
