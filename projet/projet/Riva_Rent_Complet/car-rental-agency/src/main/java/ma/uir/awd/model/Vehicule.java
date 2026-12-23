package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="vehicule")
public class Vehicule extends BaseEntite {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="categorie_id", nullable=false)
    private Categorie categorie;
    @Column(name="marque", nullable=false, length=100)
    private String marque;
    @Column(name="modele", nullable=false, length=100)
    private String modele;
    @Column(name="immatriculation", nullable=false, length=30, unique=true)
    private String immatriculation;
    @Column(name="carburant", nullable=false, length=30)
    private String carburant;
    @Column(name="boite", nullable=false, length=30)
    private String boite;
    @Column(name="nombre_places", nullable=false)
    private Integer nombrePlaces;
    @Column(name="tarif_journalier", nullable=false, precision=10, scale=2)
    private BigDecimal tarifJournalier;
    @Column(name="kilometrage", nullable=false)
    private Integer kilometrage;
    @Column(name="photo", nullable=true, length=255)
    private String photo;
    @Enumerated(EnumType.STRING) @Column(name="statut", nullable=false, length=20)
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;
    @Column(name="actif", nullable=false)
    private boolean actif = true;
    @OneToMany(mappedBy="vehicule")
    private Set<Reservation> reservations = new LinkedHashSet<>();
    @OneToMany(mappedBy="vehicule")
    private Set<Maintenance> maintenances = new LinkedHashSet<>();
    public Vehicule() {}
    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }
    public String getBoite() { return boite; }
    public void setBoite(String boite) { this.boite = boite; }
    public Integer getNombrePlaces() { return nombrePlaces; }
    public void setNombrePlaces(Integer nombrePlaces) { this.nombrePlaces = nombrePlaces; }
    public BigDecimal getTarifJournalier() { return tarifJournalier; }
    public void setTarifJournalier(BigDecimal tarifJournalier) { this.tarifJournalier = tarifJournalier; }
    public Integer getKilometrage() { return kilometrage; }
    public void setKilometrage(Integer kilometrage) { this.kilometrage = kilometrage; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public StatutVehicule getStatut() { return statut; }
    public void setStatut(StatutVehicule statut) { this.statut = statut; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public Set<Reservation> getReservations() { return reservations; }
    public Set<Maintenance> getMaintenances() { return maintenances; }
}
