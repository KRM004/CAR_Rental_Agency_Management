package ma.uir.awd.integration;
import ma.uir.awd.metier.*;
import ma.uir.awd.model.*;
import ma.uir.awd.util.*;
import org.junit.jupiter.api.*;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
/** Exécution opt-in UNIQUEMENT sur la base de test dédiée importée avec schema.sql. */
class ParcoursMySqlTest {
    @Test void parcoursEtConcurrence()throws Exception{
        String url=System.getenv("AWD_IT_DB_URL");
        assumeTrue(url!=null&&url.matches("jdbc:mysql://[^/]+/awd_car_rental_test(\\?.*)?"),"Base de test dédiée non configurée");
        System.setProperty("hibernate.connection.url",url);
        Services s=Services.get();
        String suffix=UUID.randomUUID().toString().substring(0,8);
        Compte admin=s.utilisateurs().connecter("admin@awd.local","ChangeMe-AWD-2026!");
        Compte agent=s.utilisateurs().enregistrer(admin.id(),null,"Agent "+suffix,"agent"+suffix+"@test.local","Integration-2026!",Role.AGENT);
        Compte c1=s.utilisateurs().inscrire("O'Neil éèà","c1"+suffix+"@test.local","Integration-2026!");
        Compte c2=s.utilisateurs().inscrire("Client 2","c2"+suffix+"@test.local","Integration-2026!");
        assertEquals(Role.CLIENT,c1.role());
        Categorie cat=s.categories().enregistrer(admin.id(),null,"Test "+suffix);
        VehiculeDemande def=new VehiculeDemande(cat.getId(),"Test","Auto","T-"+suffix,"ESSENCE","MANUELLE",5,new BigDecimal("350"),0,null);
        Vehicule v=s.vehicules().enregistrer(agent.id(),null,def);
        LocalDate today=LocalDate.now(ZoneId.of("Africa/Casablanca")), futur=today.plusDays(3);
        ReservationDemande d=new ReservationDemande(v.getId(),futur,futur.plusDays(2),Set.of());
        ExecutorService pool=Executors.newFixedThreadPool(2);
        CountDownLatch depart=new CountDownLatch(1);
        try{
            Callable<Reservation> a=()->{depart.await();try{return s.reservations().reserver(c1.id(),d);}catch(ErreurMetier e){assertEquals(ErreurMetier.Type.CONFLICT,e.getType());return null;}};
            Callable<Reservation> b=()->{depart.await();try{return s.reservations().reserver(c2.id(),d);}catch(ErreurMetier e){assertEquals(ErreurMetier.Type.CONFLICT,e.getType());return null;}};
            Future<Reservation> f1=pool.submit(a),f2=pool.submit(b);depart.countDown();
            Reservation r1=f1.get(30,TimeUnit.SECONDS),r2=f2.get(30,TimeUnit.SECONDS);
            assertTrue((r1==null)^(r2==null));
            Reservation gagnant=r1!=null?r1:r2;Integer autre=r1!=null?c2.id():c1.id();
            assertThrows(ErreurMetier.class,()->s.reservations().annuler(autre,gagnant.getId()));
            assertThrows(ErreurMetier.class,()->s.maintenances().ouvrir(agent.id(),v.getId(),"Freins",0));
            s.reservations().annuler(gagnant.getClient().getId(),gagnant.getId());
            Maintenance m=s.maintenances().ouvrir(agent.id(),v.getId(),"Freins",0);
            assertThrows(ErreurMetier.class,()->s.reservations().reserver(c1.id(),d));
            s.maintenances().cloturer(agent.id(),m.getId(),new BigDecimal("90.00"),0);
            Parametres anciens=s.parametres().consulter(admin.id());
            try {
                s.parametres().enregistrer(admin.id(),new BigDecimal("20"),new BigDecimal("10"));
                Reservation r=s.reservations().reserver(c1.id(),new ReservationDemande(v.getId(),today,today.plusDays(2),Set.of()));
                s.parametres().enregistrer(admin.id(),new BigDecimal("25"),new BigDecimal("15"));
                s.vehicules().enregistrer(agent.id(),v.getId(),new VehiculeDemande(cat.getId(),"Test","Auto","T-"+suffix,"ESSENCE","MANUELLE",5,new BigDecimal("500"),0,null));
                Location l=s.locations().remettre(agent.id(),r.getId(),0,100);
                assertThrows(ErreurMetier.class,()->s.locations().remettre(agent.id(),r.getId(),0,100));
                Facture facture=s.locations().retourner(agent.id(),l.getId(),100,70);
                assertEquals(new BigDecimal("420.00"),facture.getMontantTotal());
                assertThrows(ErreurMetier.class,()->s.factures().consulter(c2.id(),facture.getId()));
                assertEquals(new BigDecimal("350.00"),facture.getTarifJournalierSnapshot());
                s.vehicules().desactiver(agent.id(),v.getId());
                assertEquals(new BigDecimal("420.00"),s.factures().consulter(c1.id(),facture.getId()).getMontantTotal());
            }finally{s.parametres().enregistrer(admin.id(),anciens.getTauxTva(),anciens.getTauxPenalite());}
        }finally{pool.shutdownNow();HibernateUtil.fermer();System.clearProperty("hibernate.connection.url");}
    }
}
