package ma.uir.awd.metier;
import ma.uir.awd.model.*;
import java.time.LocalDate;
import java.util.List;
public interface IReservationMetier {
    boolean disponible(Integer vehiculeId,LocalDate debut,LocalDate fin);
    Reservation reserver(Integer clientId,ReservationDemande demande);
    boolean annulable(Reservation reservation);
    void annuler(Integer clientId,Integer reservationId);
    Reservation consulter(Integer acteurId,Integer reservationId);
    List<Reservation> mesReservations(Integer clientId,PageRequest page);
    List<Reservation> aRemettre(Integer agentId,PageRequest page);
    List<Reservation> toutes(Integer adminId,PageRequest page);
}
