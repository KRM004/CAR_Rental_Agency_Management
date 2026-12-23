package ma.uir.awd.model;
import java.time.*;
public record HistoriqueLocation(Integer clientId, Integer categorieId, LocalDateTime depart,
                                 LocalDateTime retour, LocalDate debutPrevu, LocalDate finPrevue,
                                 Integer nombreEquipements) {
    public boolean enRetard(){ return retour.toLocalDate().isAfter(finPrevue); }
}
