package ma.uir.awd.metier;
import java.math.BigDecimal;
/** Résultat immuable du calcul, indépendant de Hibernate et de Struts. */
public record FactureCalcul(int jours,int retard,BigDecimal tarifVehicule,BigDecimal tarifEquipements,
                           BigDecimal tauxTva,BigDecimal tauxPenalite,BigDecimal location,
                           BigDecimal equipements,BigDecimal penalite,BigDecimal ht,BigDecimal tva,BigDecimal total) {}
