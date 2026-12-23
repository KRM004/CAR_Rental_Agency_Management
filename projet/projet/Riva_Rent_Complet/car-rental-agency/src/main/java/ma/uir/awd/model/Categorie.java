package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="categorie")
public class Categorie extends BaseEntite {
    @Column(name="nom", nullable=false, length=100, unique=true)
    private String nom;
    @Column(name="actif", nullable=false)
    private boolean actif = true;
    @OneToMany(mappedBy="categorie")
    private Set<Vehicule> vehicules = new LinkedHashSet<>();
    public Categorie() {}
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public Set<Vehicule> getVehicules() { return vehicules; }
}
