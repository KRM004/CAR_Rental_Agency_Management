package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="facture")
public class Facture extends BaseEntite {
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="location_id", nullable=false, unique=true)
    private Location location;
    @Column(name="date_emission", nullable=false)
    private LocalDateTime dateEmission;
    @Column(name="nombre_jours", nullable=false)
    private Integer nombreJours;
    @Column(name="jours_retard", nullable=false)
    private Integer joursRetard;
    @Column(name="tarif_journalier_snapshot", nullable=false, precision=10, scale=2)
    private BigDecimal tarifJournalierSnapshot;
    @Column(name="tarif_equipements_jour_snapshot", nullable=false, precision=10, scale=2)
    private BigDecimal tarifEquipementsJourSnapshot;
    @Column(name="taux_tva_snapshot", nullable=false, precision=5, scale=2)
    private BigDecimal tauxTvaSnapshot;
    @Column(name="taux_penalite_snapshot", nullable=false, precision=5, scale=2)
    private BigDecimal tauxPenaliteSnapshot;
    @Column(name="montant_location", nullable=false, precision=10, scale=2)
    private BigDecimal montantLocation;
    @Column(name="montant_equipements", nullable=false, precision=10, scale=2)
    private BigDecimal montantEquipements;
    @Column(name="penalite", nullable=false, precision=10, scale=2)
    private BigDecimal penalite;
    @Column(name="montant_ht", nullable=false, precision=10, scale=2)
    private BigDecimal montantHt;
    @Column(name="montant_tva", nullable=false, precision=10, scale=2)
    private BigDecimal montantTva;
    @Column(name="montant_total", nullable=false, precision=10, scale=2)
    private BigDecimal montantTotal;
    public Facture() {}
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public LocalDateTime getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDateTime dateEmission) { this.dateEmission = dateEmission; }
    public Integer getNombreJours() { return nombreJours; }
    public void setNombreJours(Integer nombreJours) { this.nombreJours = nombreJours; }
    public Integer getJoursRetard() { return joursRetard; }
    public void setJoursRetard(Integer joursRetard) { this.joursRetard = joursRetard; }
    public BigDecimal getTarifJournalierSnapshot() { return tarifJournalierSnapshot; }
    public void setTarifJournalierSnapshot(BigDecimal tarifJournalierSnapshot) { this.tarifJournalierSnapshot = tarifJournalierSnapshot; }
    public BigDecimal getTarifEquipementsJourSnapshot() { return tarifEquipementsJourSnapshot; }
    public void setTarifEquipementsJourSnapshot(BigDecimal tarifEquipementsJourSnapshot) { this.tarifEquipementsJourSnapshot = tarifEquipementsJourSnapshot; }
    public BigDecimal getTauxTvaSnapshot() { return tauxTvaSnapshot; }
    public void setTauxTvaSnapshot(BigDecimal tauxTvaSnapshot) { this.tauxTvaSnapshot = tauxTvaSnapshot; }
    public BigDecimal getTauxPenaliteSnapshot() { return tauxPenaliteSnapshot; }
    public void setTauxPenaliteSnapshot(BigDecimal tauxPenaliteSnapshot) { this.tauxPenaliteSnapshot = tauxPenaliteSnapshot; }
    public BigDecimal getMontantLocation() { return montantLocation; }
    public void setMontantLocation(BigDecimal montantLocation) { this.montantLocation = montantLocation; }
    public BigDecimal getMontantEquipements() { return montantEquipements; }
    public void setMontantEquipements(BigDecimal montantEquipements) { this.montantEquipements = montantEquipements; }
    public BigDecimal getPenalite() { return penalite; }
    public void setPenalite(BigDecimal penalite) { this.penalite = penalite; }
    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
}
