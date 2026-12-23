package ma.uir.awd.metier;
import java.time.LocalDate;
import java.util.Set;
/** Pas de statut, de clientId ni de prix dans les paramètres du formulaire. */
public record ReservationDemande(Integer vehiculeId,LocalDate dateDebut,LocalDate dateFin,Set<Integer> equipementIds) {
    public ReservationDemande {
        if(equipementIds==null)equipementIds=Set.of();
        else if(equipementIds.stream().anyMatch(java.util.Objects::isNull))throw ErreurMetier.invalide("equipementIds","error.equipment.invalid");
        else equipementIds=Set.copyOf(equipementIds);
    }
}
