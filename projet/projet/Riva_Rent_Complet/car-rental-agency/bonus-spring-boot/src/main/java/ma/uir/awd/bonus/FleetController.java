package ma.uir.awd.bonus;
import ma.uir.awd.metier.*;
import ma.uir.awd.model.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@RestController
public class FleetController {
    private final IVehiculeMetier metier;private final UtilisateurRepository utilisateurs;
    public FleetController(IVehiculeMetier m,UtilisateurRepository u){metier=m;utilisateurs=u;}
    public record CarView(Integer id,Integer categorieId,String categorie,String marque,String modele,String immatriculation,String carburant,String boite,Integer places,BigDecimal tarif,Integer kilometrage,String statut,boolean actif){
        static CarView de(Vehicule v){return new CarView(v.getId(),v.getCategorie().getId(),v.getCategorie().getNom(),v.getMarque(),v.getModele(),v.getImmatriculation(),v.getCarburant(),v.getBoite(),v.getNombrePlaces(),v.getTarifJournalier(),v.getKilometrage(),v.getStatut().name(),v.isActif());}}
    public record CarInput(Integer categorieId,String marque,String modele,String immatriculation,String carburant,String boite,Integer nombrePlaces,BigDecimal tarifJournalier,Integer kilometrage){
        VehiculeDemande demande(){return new VehiculeDemande(categorieId,marque,modele,immatriculation,carburant,boite,nombrePlaces,tarifJournalier,kilometrage,null);}}
    private Integer acteur(Authentication a){return utilisateurs.findByEmail(a.getName()).orElseThrow(ErreurMetier::interdit).getId();}
    private PageRequest page(int page,int size){if(page<0||size<1||size>100||page>10000)throw ErreurMetier.invalide("page","error.page");return new PageRequest(page*size,size);}
    @GetMapping("/csrf") public Map<String,String> csrf(CsrfToken token){return Map.of("header",token.getHeaderName(),"token",token.getToken());}
    @GetMapping("/api/catalogue") public List<CarView> catalogue(@RequestParam(required=false)Integer categorie,@RequestParam(required=false)String carburant,@RequestParam(required=false)String boite,@RequestParam(required=false)BigDecimal min,@RequestParam(required=false)BigDecimal max,@RequestParam(required=false)@org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE)LocalDate debut,@RequestParam(required=false)@org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE)LocalDate fin,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){
        return metier.rechercher(new VehiculeFiltre(categorie,carburant,boite,min,max,debut,fin),page(page,size)).stream().map(CarView::de).toList();}
    @GetMapping("/api/catalogue/{id}") public CarView detail(@PathVariable Integer id){return CarView.de(metier.detailPublic(id));}
    @GetMapping("/api/fleet") public List<CarView> flotte(Authentication a,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){return metier.lister(acteur(a),page(page,size)).stream().map(CarView::de).toList();}
    @PostMapping("/api/fleet") @ResponseStatus(HttpStatus.CREATED) public CarView creer(Authentication a,@RequestBody CarInput input){return CarView.de(metier.enregistrer(acteur(a),null,input.demande()));}
    @PutMapping("/api/fleet/{id}") public CarView modifier(Authentication a,@PathVariable Integer id,@RequestBody CarInput input){return CarView.de(metier.enregistrer(acteur(a),id,input.demande()));}
    @DeleteMapping("/api/fleet/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void supprimer(Authentication a,@PathVariable Integer id){metier.desactiver(acteur(a),id);}
    @ExceptionHandler(ErreurMetier.class) public ResponseEntity<Map<String,String>> erreur(ErreurMetier e){HttpStatus status=switch(e.getType()){case NOTFOUND->HttpStatus.NOT_FOUND;case FORBIDDEN->HttpStatus.FORBIDDEN;case CONFLICT->HttpStatus.CONFLICT;case VALIDATION->HttpStatus.BAD_REQUEST;};return ResponseEntity.status(status).body(Map.of("erreur",e.getMessage()));}
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class) public ResponseEntity<Map<String,String>> integrite(){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erreur","error.constraint"));}
}
