package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="location")
public class Location extends BaseEntite {
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="reservation_id", nullable=false, unique=true)
    private Reservation reservation;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="agent_depart_id", nullable=false)
    private Utilisateur agentDepart;
    @ManyToOne(fetch=FetchType.LAZY, optional=true) @JoinColumn(name="agent_retour_id", nullable=true)
    private Utilisateur agentRetour;
    @Column(name="date_depart", nullable=false)
    private LocalDateTime dateDepart;
    @Column(name="date_retour", nullable=true)
    private LocalDateTime dateRetour;
    @Column(name="km_depart", nullable=false)
    private Integer kmDepart;
    @Column(name="km_retour", nullable=true)
    private Integer kmRetour;
    @Column(name="carburant_depart", nullable=false)
    private Integer carburantDepart;
    @Column(name="carburant_retour", nullable=true)
    private Integer carburantRetour;
    @Enumerated(EnumType.STRING) @Column(name="statut", nullable=false, length=20)
    private StatutLocation statut = StatutLocation.EN_COURS;
    public Location() {}
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public Utilisateur getAgentDepart() { return agentDepart; }
    public void setAgentDepart(Utilisateur agentDepart) { this.agentDepart = agentDepart; }
    public Utilisateur getAgentRetour() { return agentRetour; }
    public void setAgentRetour(Utilisateur agentRetour) { this.agentRetour = agentRetour; }
    public LocalDateTime getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDateTime dateDepart) { this.dateDepart = dateDepart; }
    public LocalDateTime getDateRetour() { return dateRetour; }
    public void setDateRetour(LocalDateTime dateRetour) { this.dateRetour = dateRetour; }
    public Integer getKmDepart() { return kmDepart; }
    public void setKmDepart(Integer kmDepart) { this.kmDepart = kmDepart; }
    public Integer getKmRetour() { return kmRetour; }
    public void setKmRetour(Integer kmRetour) { this.kmRetour = kmRetour; }
    public Integer getCarburantDepart() { return carburantDepart; }
    public void setCarburantDepart(Integer carburantDepart) { this.carburantDepart = carburantDepart; }
    public Integer getCarburantRetour() { return carburantRetour; }
    public void setCarburantRetour(Integer carburantRetour) { this.carburantRetour = carburantRetour; }
    public StatutLocation getStatut() { return statut; }
    public void setStatut(StatutLocation statut) { this.statut = statut; }
}
