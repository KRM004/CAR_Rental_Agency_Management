package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Embeddable
public class TarifEquipementSnapshot {
    @Column(name="equipement_id", nullable=false) private Integer equipementId;
    @Column(name="nom_snapshot", nullable=false, length=100) private String nom;
    @Column(name="tarif_journalier_snapshot", nullable=false, precision=10, scale=2) private BigDecimal tarifJournalier;
    public TarifEquipementSnapshot() {}
    public TarifEquipementSnapshot(Integer id, String nom, BigDecimal tarif) {
        this.equipementId=Objects.requireNonNull(id); this.nom=Objects.requireNonNull(nom);
        this.tarifJournalier=Objects.requireNonNull(tarif);
    }
    public Integer getEquipementId(){ return equipementId; }
    public String getNom(){ return nom; }
    public BigDecimal getTarifJournalier(){ return tarifJournalier; }
    @Override public boolean equals(Object o){ return o instanceof TarifEquipementSnapshot t && Objects.equals(equipementId,t.equipementId); }
    @Override public int hashCode(){ return Objects.hashCode(equipementId); }
}
