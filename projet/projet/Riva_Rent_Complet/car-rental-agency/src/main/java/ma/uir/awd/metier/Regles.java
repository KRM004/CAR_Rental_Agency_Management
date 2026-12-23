package ma.uir.awd.metier;

import java.time.*;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Regles {
    private Regles(){}
    public static final BigDecimal MAX_MONTANT=new BigDecimal("99999999.99");
    private static final Pattern EMAIL=Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    public static String texte(String v,int max,String champ){
        if(v==null||v.isBlank()||v.strip().length()>max)throw ErreurMetier.invalide(champ,"error.text.invalid");
        return v.strip();
    }
    public static String email(String v){
        String e=texte(v,191,"email").toLowerCase(Locale.ROOT);
        if(!EMAIL.matcher(e).matches())throw ErreurMetier.invalide("email","error.email.invalid");
        return e;
    }
    public static void motDePasse(String s){
        if(s==null||s.length()<12||s.getBytes(StandardCharsets.UTF_8).length>72)
            throw ErreurMetier.invalide("motDePasse","error.password.length");
    }
    public static int entier(Integer i,int min,int max,String champ){
        if(i==null||i<min||i>max)throw ErreurMetier.invalide(champ,"error.number.invalid");return i;
    }
    public static BigDecimal montant(BigDecimal n,String champ){
        if(n==null||n.signum()<0||n.compareTo(MAX_MONTANT)>0||n.stripTrailingZeros().scale()>2)
            throw ErreurMetier.invalide(champ,"error.amount.invalid");
        return n.setScale(2);
    }
    public static BigDecimal taux(BigDecimal n,String champ){
        BigDecimal x=montant(n,champ);
        if(x.compareTo(BigDecimal.valueOf(100))>0)throw ErreurMetier.invalide(champ,"error.rate.invalid");
        return x;
    }
    public static void periode(LocalDate debut,LocalDate fin){
        if(debut==null||fin==null||!fin.isAfter(debut))throw ErreurMetier.invalide("dateFin","error.period.invalid");
    }
    public static void periodeFuture(LocalDate debut,LocalDate fin,LocalDate aujourdhui){
        periode(debut,fin);
        if(debut.isBefore(aujourdhui))throw ErreurMetier.invalide("dateDebut","error.period.past");
    }
    public static boolean chevauchement(LocalDate a,LocalDate b,LocalDate c,LocalDate d){
        periode(a,b);periode(c,d);return a.isBefore(d)&&b.isAfter(c);
    }
    public static String immatriculation(String s){
        return texte(s,30,"immatriculation").toUpperCase(Locale.ROOT);
    }
    public static String option(String s,String champ){
        return texte(s,30,champ).toUpperCase(Locale.ROOT);
    }
    /** Clé de stockage générée par le serveur, jamais un chemin client. */
    public static String photo(String cle){
        if(cle==null||cle.isBlank())return null;
        if(!cle.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}\\.(jpg|png)"))
            throw ErreurMetier.invalide("photo","error.photo.invalid");
        return cle;
    }
    public static <T> T requis(T value,String cle){if(value==null)throw ErreurMetier.absent(cle);return value;}
}
