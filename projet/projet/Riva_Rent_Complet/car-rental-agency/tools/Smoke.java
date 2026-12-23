import ma.uir.awd.metier.*;
import ma.uir.awd.metier.ml.*;
import ma.uir.awd.model.HistoriqueLocation;
import ma.uir.awd.util.StockagePhotos;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
public class Smoke {
 static int passed;
 static void check(boolean b,String n){if(!b)throw new AssertionError(n);System.out.println("PASS "+n);passed++;}
 static BigDecimal m(String x){return new BigDecimal(x);}
 static void invalid(Runnable r,String n){try{r.run();throw new AssertionError(n);}catch(ErreurMetier ex){check(true,n);}}
 public static void main(String[] args)throws Exception{
   LocalDate d=LocalDate.of(2026,1,1);
   var c=CalculFacture.calculer(d,d.plusDays(3),d.plusDays(2),m("350"),m("30"),m("20"),m("10"));
   check(c.total().equals(m("1410.00"))&&c.penalite().equals(m("35.00")),"facture 1410.00 MAD");
   check(CalculFacture.calculer(d,d,d.plusDays(2),m("350"),m("0"),m("20"),m("10")).total().equals(m("420.00")),"minimum 1 jour");
   check(CalculFacture.calculer(d,d,d.plusDays(1),m("0.05"),m("0"),m("10"),m("0")).tva().equals(m("0.01")),"HALF_UP");
   check(Regles.chevauchement(d,d.plusDays(4),d.plusDays(1),d.plusDays(3)),"inclusion");
   check(!Regles.chevauchement(d,d.plusDays(4),d.plusDays(4),d.plusDays(5)),"borne adjacente");
   check(Regles.chevauchement(d,d.plusDays(4),d.plusDays(3),d.plusDays(5)),"chevauchement partiel");
   invalid(()->Regles.periode(d,d.minusDays(1)),"dates inversées");
   invalid(()->Regles.periode(d,d),"dates identiques");
   invalid(()->Regles.email("abc"),"email invalide");
   invalid(()->Regles.texte(" ",100,"nom"),"champ vide");
   check(Regles.texte("O'Neil éèà",100,"nom").equals("O'Neil éèà"),"apostrophe et UTF-8");
   invalid(()->Regles.photo("../secret"),"chemin photo interdit");
   invalid(()->Regles.motDePasse("é".repeat(37)),"limite 72 octets BCrypt");
   var h1=new HistoriqueLocation(1,2,d.atStartOfDay(),d.plusDays(2).atStartOfDay(),d,d.plusDays(1),0);
   var h2=new HistoriqueLocation(1,2,d.plusDays(3).atStartOfDay(),d.plusDays(6).atStartOfDay(),d.plusDays(3),d.plusDays(4),0);
   var f=Features.calculer(2,d.plusDays(4),d.plusDays(7),d.plusDays(4).atStartOfDay(),2,List.of(h1,h2));
   check(f.get("locations_passees")==1.0&&f.get("proportion_retards")==1.0,"features sans fuite du futur");
   var list=new ArrayList<HistoriqueLocation>();for(int i=0;i<20;i++){var x=d.plusDays(i*2);list.add(new HistoriqueLocation(1,1,x.atStartOfDay(),x.plusDays(1).atStartOfDay(),x,x.plusDays(1),0));}
   var p=PartitionChronologique.diviser(list);
   check(p.train().size()==16&&p.test().size()==4&&p.train().stream().allMatch(x->x.retour().isBefore(p.coupure())),"split chronologique");
   check(Mesures.compter(List.of(true,true,false,false),List.of(true,false,true,false)).f1()==.5,"F1");
   Path dir=Files.createTempDirectory("awd-photos-test-");var photos=new StockagePhotos(dir);
   try{ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(16,16,BufferedImage.TYPE_INT_RGB),"png",out);
     String cle=photos.enregistrer(new ByteArrayInputStream(out.toByteArray()));try(InputStream in=photos.ouvrir(cle)){check(ImageIO.read(in).getWidth()==16,"upload PNG reencodé");}
     try{photos.enregistrer(new ByteArrayInputStream("<html>".getBytes()));throw new AssertionError();}catch(IOException ok){check(true,"pseudo-image refusée");}
     try{photos.ouvrir("../secret");throw new AssertionError();}catch(IOException ok){check(true,"traversée chemin refusée");}
     photos.supprimer(cle);
   }finally{Files.deleteIfExists(dir);}
   System.out.println("TOTAL "+passed+" vérifications réussies");
 }
}
