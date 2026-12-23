package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="equipement")
public class Equipement extends BaseEntite {
    @Column(name="nom", nullable=false, length=100, unique=true)
    private String nom;
    @Column(name="prix_journalier", nullable=false, precision=10, scale=2)
    private BigDecimal prixJournalier;
    public Equipement() {}
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public BigDecimal getPrixJournalier() { return prixJournalier; }
    public void setPrixJournalier(BigDecimal prixJournalier) { this.prixJournalier = prixJournalier; }
}
