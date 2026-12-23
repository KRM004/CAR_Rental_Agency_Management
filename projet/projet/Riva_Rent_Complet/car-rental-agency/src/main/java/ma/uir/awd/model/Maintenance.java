package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="maintenance")
public class Maintenance extends BaseEntite {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="vehicule_id", nullable=false)
    private Vehicule vehicule;
    @Column(name="date_debut", nullable=false)
    private LocalDateTime dateDebut;
    @Column(name="date_fin", nullable=true)
    private LocalDateTime dateFin;
    @Column(name="type", nullable=false, length=100)
    private String type;
    @Column(name="cout", nullable=true, precision=10, scale=2)
    private BigDecimal cout;
    @Column(name="kilometrage", nullable=false)
    private Integer kilometrage;
    public Maintenance() {}
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getCout() { return cout; }
    public void setCout(BigDecimal cout) { this.cout = cout; }
    public Integer getKilometrage() { return kilometrage; }
    public void setKilometrage(Integer kilometrage) { this.kilometrage = kilometrage; }
}
