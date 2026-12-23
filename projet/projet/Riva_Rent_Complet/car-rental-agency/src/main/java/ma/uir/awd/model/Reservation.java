package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="reservation")
public class Reservation extends BaseEntite {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="client_id", nullable=false)
    private Utilisateur client;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="vehicule_id", nullable=false)
    private Vehicule vehicule;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="categorie_snapshot_id", nullable=false)
    private Categorie categorieSnapshot;
    @Column(name="date_debut", nullable=false)
    private LocalDate dateDebut;
    @Column(name="date_fin", nullable=false)
    private LocalDate dateFin;
    @Column(name="date_creation", nullable=false)
    private LocalDateTime dateCreation;
    @Enumerated(EnumType.STRING) @Column(name="statut", nullable=false, length=20)
    private StatutReservation statut = StatutReservation.CONFIRMEE;
    @Column(name="tarif_journalier_snapshot", nullable=false, precision=10, scale=2)
    private BigDecimal tarifJournalierSnapshot;
    @Column(name="taux_tva_snapshot", nullable=false, precision=5, scale=2)
    private BigDecimal tauxTvaSnapshot;
    @Column(name="taux_penalite_snapshot", nullable=false, precision=5, scale=2)
    private BigDecimal tauxPenaliteSnapshot;
    @ManyToMany @JoinTable(name="reservation_equipement", joinColumns=@JoinColumn(name="reservation_id"), inverseJoinColumns=@JoinColumn(name="equipement_id"))
    private Set<Equipement> equipements = new LinkedHashSet<>();
    @ElementCollection @CollectionTable(name="reservation_tarif_equipement", joinColumns=@JoinColumn(name="reservation_id"))
    private Set<TarifEquipementSnapshot> tarifsEquipements = new LinkedHashSet<>();
    public Reservation() {}
    public Utilisateur getClient() { return client; }
    public void setClient(Utilisateur client) { this.client = client; }
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
    public Categorie getCategorieSnapshot() { return categorieSnapshot; }
    public void setCategorieSnapshot(Categorie categorieSnapshot) { this.categorieSnapshot = categorieSnapshot; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public BigDecimal getTarifJournalierSnapshot() { return tarifJournalierSnapshot; }
    public void setTarifJournalierSnapshot(BigDecimal tarifJournalierSnapshot) { this.tarifJournalierSnapshot = tarifJournalierSnapshot; }
    public BigDecimal getTauxTvaSnapshot() { return tauxTvaSnapshot; }
    public void setTauxTvaSnapshot(BigDecimal tauxTvaSnapshot) { this.tauxTvaSnapshot = tauxTvaSnapshot; }
    public BigDecimal getTauxPenaliteSnapshot() { return tauxPenaliteSnapshot; }
    public void setTauxPenaliteSnapshot(BigDecimal tauxPenaliteSnapshot) { this.tauxPenaliteSnapshot = tauxPenaliteSnapshot; }
    public Set<Equipement> getEquipements() { return equipements; }
    public Set<TarifEquipementSnapshot> getTarifsEquipements() { return tarifsEquipements; }
}
