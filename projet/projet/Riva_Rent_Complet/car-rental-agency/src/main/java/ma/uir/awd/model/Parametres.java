package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="parametres")
public class Parametres extends BaseEntite {
    @Column(name="taux_tva", nullable=false, precision=5, scale=2)
    private BigDecimal tauxTva;
    @Column(name="taux_penalite", nullable=false, precision=5, scale=2)
    private BigDecimal tauxPenalite;
    public Parametres() {}
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    public BigDecimal getTauxPenalite() { return tauxPenalite; }
    public void setTauxPenalite(BigDecimal tauxPenalite) { this.tauxPenalite = tauxPenalite; }
}
