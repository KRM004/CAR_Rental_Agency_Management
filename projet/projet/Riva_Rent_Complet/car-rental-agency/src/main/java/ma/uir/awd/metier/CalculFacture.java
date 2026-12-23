package ma.uir.awd.metier;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.*;
/** Calcul pur : toutes les valeurs monétaires proviennent des snapshots. */
public final class CalculFacture {
    private CalculFacture(){}
    private static BigDecimal arrondi(BigDecimal x){return x.setScale(2,RoundingMode.HALF_UP);}
    private static BigDecimal pourcentage(BigDecimal montant,BigDecimal taux){return arrondi(montant.multiply(taux).movePointLeft(2));}
    public static FactureCalcul calculer(LocalDate depart,LocalDate retour,LocalDate finPrevue,
                                         BigDecimal prix,BigDecimal prixEquipements,BigDecimal tauxTva,BigDecimal tauxPenalite){
        if(depart==null||retour==null||finPrevue==null||retour.isBefore(depart))throw ErreurMetier.invalide("dateRetour","error.return.date");
        prix=Regles.montant(prix,"tarifJournalier");prixEquipements=Regles.montant(prixEquipements,"prixEquipements");
        tauxTva=Regles.taux(tauxTva,"tauxTva");tauxPenalite=Regles.taux(tauxPenalite,"tauxPenalite");
        long nb=Math.max(1,ChronoUnit.DAYS.between(depart,retour));
        long retard=Math.max(0,ChronoUnit.DAYS.between(finPrevue,retour));
        if(nb>Integer.MAX_VALUE||retard>Integer.MAX_VALUE)throw ErreurMetier.invalide("dateRetour","error.period.invalid");
        BigDecimal l=arrondi(prix.multiply(BigDecimal.valueOf(nb)));
        BigDecimal e=arrondi(prixEquipements.multiply(BigDecimal.valueOf(nb)));
        BigDecimal p=pourcentage(prix.multiply(BigDecimal.valueOf(retard)),tauxPenalite);
        BigDecimal ht=arrondi(l.add(e).add(p)), tva=pourcentage(ht,tauxTva), total=arrondi(ht.add(tva));
        Regles.montant(total,"montantTotal");
        return new FactureCalcul((int)nb,(int)retard,prix,prixEquipements,tauxTva,tauxPenalite,l,e,p,ht,tva,total);
    }
}
