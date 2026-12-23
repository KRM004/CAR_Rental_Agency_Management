package ma.uir.awd.metier;
import ma.uir.awd.model.*;
/** DTO de session, aucun hash ni objet Hibernate. */
public record Compte(Integer id,String nom,String email,Role role,boolean actif){
    public static Compte de(Utilisateur u){return new Compte(u.getId(),u.getNom(),u.getEmail(),u.getRole(),u.isActif());}
    public Integer getId(){return id;}
    public String getNom(){return nom;}
    public String getEmail(){return email;}
    public Role getRole(){return role;}
    public boolean isActif(){return actif;}
}
