package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="ml_modele")
public class ModeleML extends BaseEntite {
    @Column(name="version", nullable=false, unique=true)
    private Integer version;
    @Column(name="date_entrainement", nullable=false)
    private LocalDateTime dateEntrainement;
    @Lob @Column(name="modele", nullable=false, columnDefinition="MEDIUMBLOB")
    private byte[] modele;
    @Lob @Column(name="metriques", nullable=false, columnDefinition="TEXT")
    private String metriques;
    public ModeleML() {}
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public LocalDateTime getDateEntrainement() { return dateEntrainement; }
    public void setDateEntrainement(LocalDateTime dateEntrainement) { this.dateEntrainement = dateEntrainement; }
    public byte[] getModele() { return modele; }
    public void setModele(byte[] modele) { this.modele = modele; }
    public String getMetriques() { return metriques; }
    public void setMetriques(String metriques) { this.metriques = metriques; }
}
