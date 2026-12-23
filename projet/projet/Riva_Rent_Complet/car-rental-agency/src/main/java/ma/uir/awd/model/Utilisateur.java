package ma.uir.awd.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name="utilisateur")
public class Utilisateur extends BaseEntite {
    @Column(name="nom", nullable=false, length=100)
    private String nom;
    @Column(name="email", nullable=false, length=191, unique=true)
    private String email;
    @Column(name="password_hash", nullable=false, length=60)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(name="role", nullable=false, length=20)
    private Role role;
    @Column(name="actif", nullable=false)
    private boolean actif = true;
    public Utilisateur() {}
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
