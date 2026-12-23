package ma.uir.awd.seed;
import java.io.*;
import java.nio.file.*;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Générateur SQL Java pur, déterministe. Données 100% synthétiques. */
public final class SeedGenerator {
    private static final Random RNG=new Random(42);
    private static final int CLIENTS=120, FLOTTE=39, HISTORIQUE=1250;
    private static final LocalDate DEBUT=LocalDate.of(2024,1,1), FIN=LocalDate.of(2026,11,30);
    // Hash du mot de passe de laboratoire ; seul agent et client de démonstration sont actifs.
    private static final String HASH="$2a$12$TksYt1yAsEww1kWu6gI2xurB8oy.mMwiL2lmfJcQxCficix0q8moC";
    private record Car(int id,int category,String brand,String model,String fuel,String gear,int seats,int price,int initialKm){}
    private static final String[][] MODELS={{"Renault","Clio"},{"Dacia","Sandero"},{"Toyota","Yaris"},{"Peugeot","208"},
        {"Honda","Civic"},{"Toyota","Corolla"},{"Hyundai","Elantra"},{"Skoda","Octavia"},
        {"Dacia","Duster"},{"Hyundai","Tucson"},{"Toyota","RAV4"},{"Kia","Sportage"}};
    private static String str(String s){return "'"+s.replace("'","''")+"'";}
    private static String dt(LocalDate date,int heure){return str(date+" "+String.format(Locale.ROOT,"%02d:00:00",heure));}
    private static BigDecimal money(int n){return BigDecimal.valueOf(n).setScale(2);}
    private static BigDecimal round(BigDecimal n){return n.setScale(2,RoundingMode.HALF_UP);}
    private static String decimal(BigDecimal n){return n.toPlainString();}
    private static void insert(PrintWriter out,String table,String cols,String values){out.println("INSERT INTO "+table+" ("+cols+") VALUES ("+values+");");}
    private static boolean summer(LocalDate d){return d.getMonthValue()>=6&&d.getMonthValue()<=8;}
    private static boolean weekend(LocalDate d){return d.getDayOfWeek()==DayOfWeek.FRIDAY||d.getDayOfWeek()==DayOfWeek.SATURDAY||d.getDayOfWeek()==DayOfWeek.SUNDAY;}
    private static LocalDate sampleDay(){
        long span=ChronoUnit.DAYS.between(DEBUT,FIN.minusDays(16));
        while(true){LocalDate d=DEBUT.plusDays(RNG.nextInt((int)span+1));double weight=(summer(d)?1.5:1.0)*(weekend(d)?1.5:1.0);if(RNG.nextDouble()*2.25<=weight)return d;}
    }
    public static void main(String[] args)throws IOException{
        Path cible=Path.of(args.length==0?"sql/seed.sql":args[0]);if(cible.getParent()!=null)Files.createDirectories(cible.getParent());
        try(PrintWriter out=new PrintWriter(Files.newBufferedWriter(cible,java.nio.charset.StandardCharsets.UTF_8))){
            out.println("-- Données synthétiques AWD ; Random(42), 1250 locations terminées. Importer après schema.sql.");
            out.println("USE awd_car_rental;\nSTART TRANSACTION;");
            insert(out,"utilisateur","id,nom,email,password_hash,role,actif","1000,'Agent Démo','agent@awd.local',"+str(HASH)+",'AGENT',TRUE");
            insert(out,"utilisateur","id,nom,email,password_hash,role,actif","1001,'Client Démo','client@awd.local',"+str(HASH)+",'CLIENT',TRUE");
            for(int i=0;i<CLIENTS;i++)insert(out,"utilisateur","id,nom,email,password_hash,role,actif",(1100+i)+","+str("Client historique "+(i+1))+","+str("historique"+(i+1)+"@awd.invalid")+","+str(HASH)+",'CLIENT',FALSE");
            Car[] cars=new Car[FLOTTE];int[] km=new int[FLOTTE];LocalDate[] libres=new LocalDate[FLOTTE];
            for(int i=0;i<FLOTTE;i++){
                int category=i%3+1;String[] nom=MODELS[(category-1)*4+(i/3)%4];
                int prix=(category==1?250:category==2?380:550)+20*((i/3)%4);
                String carburant=(i%7==0?"HYBRIDE":i%3==2?"DIESEL":"ESSENCE"),boite=i%2==0?"MANUELLE":"AUTOMATIQUE";
                int initial=10000+RNG.nextInt(35000);
                cars[i]=new Car(1000+i,category,nom[0],nom[1],carburant,boite,5,prix,initial);km[i]=initial;libres[i]=DEBUT;
                Car v=cars[i];
                insert(out,"vehicule","id,categorie_id,marque,modele,immatriculation,carburant,boite,nombre_places,tarif_journalier,kilometrage,photo,statut,actif",
                    v.id+","+v.category+","+str(v.brand)+","+str(v.model)+","+str("AWD-"+(100+i)) +","+str(v.fuel)+","+str(v.gear)+","+v.seats+","+v.price+".00,"+initial+",NULL,'DISPONIBLE',TRUE");
            }
            List<LocalDate> jours=new ArrayList<>();for(int i=0;i<HISTORIQUE;i++)jours.add(sampleDay());jours.sort(Comparator.naturalOrder());
            int late=0;int rid=10000;
            for(LocalDate d:jours){
                int planned=1+RNG.nextInt(summer(d)?9:6);
                int profil=RNG.nextInt(CLIENTS+1);int client=profil==CLIENTS?1001:1100+profil;
                int cat=summer(d)&&RNG.nextDouble()<.5?3:1+RNG.nextInt(3);
                double pRetard=.08+(summer(d)?.17:0)+(weekend(d)?.08:0)+(planned>=6?.13:0)+(profil%5==0?.30:0)+(cat==3?.05:0);
                int retard=RNG.nextDouble()<pRetard?1+RNG.nextInt(3):0;
                int early=retard==0&&planned>1&&RNG.nextDouble()<.06?1:0;
                int actual=planned+retard-early;LocalDate finPrevue=d.plusDays(planned),retour=d.plusDays(actual);
                List<Integer> candidats=new ArrayList<>(),pref=new ArrayList<>();
                for(int i=0;i<36;i++)if(!libres[i].isAfter(d)){candidats.add(i);if(cars[i].category==cat)pref.add(i);}
                if(candidats.isEmpty())throw new IllegalStateException("Flotte insuffisante à "+d);
                List<Integer> pool=pref.isEmpty()?candidats:pref;int i=pool.get(RNG.nextInt(pool.size()));Car v=cars[i];
                libres[i]=retour.isAfter(finPrevue)?retour.plusDays(1):finPrevue.plusDays(1);
                if(retard>0)late++;
                int n=rid++;int kmDepart=km[i],kmRetour=kmDepart+actual*(45+RNG.nextInt(190));km[i]=kmRetour;
                List<Integer> eqs=new ArrayList<>();if(RNG.nextDouble()<.35)eqs.add(1);if(RNG.nextDouble()<.16)eqs.add(2);if(RNG.nextDouble()<.2)eqs.add(3);
                int prixEq=0;
                insert(out,"reservation","id,client_id,vehicule_id,categorie_snapshot_id,date_debut,date_fin,date_creation,statut,tarif_journalier_snapshot,taux_tva_snapshot,taux_penalite_snapshot",
                    n+","+client+","+v.id+","+v.category+","+str(d.toString())+","+str(finPrevue.toString())+","+dt(d.minusDays(2+RNG.nextInt(15)),10)+",'TRANSFORMEE',"+v.price+".00,20.00,10.00");
                for(int e:eqs){int prix=e==1?30:e==2?25:50;prixEq+=prix;String name=e==1?"GPS":e==2?"Siège enfant":"Conducteur supplémentaire";
                    insert(out,"reservation_equipement","reservation_id,equipement_id",n+","+e);
                    insert(out,"reservation_tarif_equipement","reservation_id,equipement_id,nom_snapshot,tarif_journalier_snapshot",n+","+e+","+str(name)+","+prix+".00");
                }
                insert(out,"location","id,reservation_id,agent_depart_id,agent_retour_id,date_depart,date_retour,km_depart,km_retour,carburant_depart,carburant_retour,statut",
                    n+","+n+",1000,1000,"+dt(d,9)+","+dt(retour,11)+","+kmDepart+","+kmRetour+",100,"+(35+RNG.nextInt(66))+",'TERMINEE'");
                BigDecimal l=money(v.price*actual),e=money(prixEq*actual),p=round(money(v.price*retard).movePointLeft(1)),ht=l.add(e).add(p),tva=round(ht.multiply(new BigDecimal("0.20"))),total=ht.add(tva);
                insert(out,"facture","id,location_id,date_emission,nombre_jours,jours_retard,tarif_journalier_snapshot,tarif_equipements_jour_snapshot,taux_tva_snapshot,taux_penalite_snapshot,montant_location,montant_equipements,penalite,montant_ht,montant_tva,montant_total",
                    n+","+n+","+dt(retour,11)+","+actual+","+retard+","+v.price+".00,"+prixEq+".00,20.00,10.00,"+decimal(l)+","+decimal(e)+","+decimal(p)+","+decimal(ht)+","+decimal(tva)+","+decimal(total));
            }
            for(int i=0;i<36;i++)out.println("UPDATE vehicule SET kilometrage="+km[i]+" WHERE id="+cars[i].id+";");
            // Scénarios prêts à l'emploi le jour de l'import. Trois véhicules réservés à ces démonstrations.
            insert(out,"reservation","id,client_id,vehicule_id,categorie_snapshot_id,date_debut,date_fin,date_creation,statut,tarif_journalier_snapshot,taux_tva_snapshot,taux_penalite_snapshot",
                "20001,1001,1036,"+cars[36].category+",CURDATE(),DATE_ADD(CURDATE(),INTERVAL 2 DAY),NOW(),'CONFIRMEE',"+cars[36].price+".00,20.00,10.00");
            insert(out,"reservation","id,client_id,vehicule_id,categorie_snapshot_id,date_debut,date_fin,date_creation,statut,tarif_journalier_snapshot,taux_tva_snapshot,taux_penalite_snapshot",
                "20002,1001,1037,"+cars[37].category+",DATE_ADD(CURDATE(),INTERVAL 7 DAY),DATE_ADD(CURDATE(),INTERVAL 10 DAY),NOW(),'CONFIRMEE',"+cars[37].price+".00,20.00,10.00");
            insert(out,"reservation","id,client_id,vehicule_id,categorie_snapshot_id,date_debut,date_fin,date_creation,statut,tarif_journalier_snapshot,taux_tva_snapshot,taux_penalite_snapshot",
                "20003,1001,1038,"+cars[38].category+",DATE_SUB(CURDATE(),INTERVAL 4 DAY),DATE_SUB(CURDATE(),INTERVAL 1 DAY),DATE_SUB(NOW(),INTERVAL 5 DAY),'TRANSFORMEE',"+cars[38].price+".00,20.00,10.00");
            insert(out,"location","id,reservation_id,agent_depart_id,date_depart,km_depart,carburant_depart,statut",
                "20003,20003,1000,DATE_SUB(NOW(),INTERVAL 4 DAY),"+km[38]+",100,'EN_COURS'");
            out.println("UPDATE vehicule SET statut='LOUE' WHERE id=1038;");
            out.println("COMMIT;");
            if(out.checkError())throw new IOException("Échec écriture seed");
            System.out.printf("Locations terminées : %d, retards : %d (%.1f%%), période %s à %s%n",HISTORIQUE,late,100.0*late/HISTORIQUE,DEBUT,FIN);
        }
    }
}
