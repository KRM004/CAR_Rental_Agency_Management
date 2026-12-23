package ma.uir.awd.metier;
import java.math.BigDecimal;
/** Uniquement des champs éditables par l'agent. */
public record VehiculeDemande(Integer categorieId,String marque,String modele,String immatriculation,
                              String carburant,String boite,Integer nombrePlaces,BigDecimal tarifJournalier,
                              Integer kilometrage,String clePhotoServeur) {}
