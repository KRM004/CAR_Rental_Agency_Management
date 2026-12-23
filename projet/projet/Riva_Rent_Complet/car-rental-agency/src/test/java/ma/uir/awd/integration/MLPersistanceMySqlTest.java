package ma.uir.awd.integration;

import ma.uir.awd.dao.*;
import ma.uir.awd.metier.InfoModele;
import ma.uir.awd.metier.MLMetierImpl;
import ma.uir.awd.metier.PredictionRetard;
import ma.uir.awd.util.HibernateUtil;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Base jetable initialisée avec installation.sql. Le premier passage entraîne
 * et enregistre une référence. Le mode relecture vérifie sans réentraîner.
 */
class MLPersistanceMySqlTest {
    private static final int ADMIN = 1, AGENT = 1000, RESERVATION = 20002;
    private static final String URL = "hibernate.connection.url";
    private static final String BASE = "awd_car_rental_test";

    @Test
    void verifierModelePersiste() throws Exception {
        String url = System.getenv("AWD_IT_DB_URL");
        boolean lecture = Boolean.getBoolean("awd.ml.relecture");
        if (lecture) assertNotNull(url, "Configurer AWD_IT_DB_URL pour relire la base de test");
        assumeTrue(url != null && !url.isBlank(), "AWD_IT_DB_URL non configurée");
        assertTrue(url.matches("jdbc:mysql://[^/?]+/" + BASE + "(\\?.*)?"),
            "Seule la base awd_car_rental_test est admise");
        Path reference = Path.of(System.getProperty("awd.ml.reference", "target/ml-reference.txt")).toAbsolutePath();
        String ancien = System.getProperty(URL);
        HibernateUtil.fermer();
        System.setProperty(URL, url);
        try {
            verifierBase();
            System.out.println("JVM pid=" + ProcessHandle.current().pid() + " base=" + BASE);
            if (lecture) {
                assertTrue(Files.isRegularFile(reference), "Effectuer le premier passage avant la relecture");
                String attendu = Files.readString(reference);
                Instant instant = Instant.parse(attendu.lines().findFirst().orElseThrow());
                MLMetierImpl ml = service(instant);
                ml.chargerAuDemarrage();
                String obtenu = empreinte(ml, instant);
                assertEquals(attendu, obtenu, "Le modèle ou la prédiction a changé après redémarrage");
                System.out.println("RELECTURE sans entraînement, référence identique\n" + obtenu);
                return;
            }

            // Garder les mêmes variables temporelles dans les JVM successives.
            Instant instant = Instant.now().truncatedTo(ChronoUnit.SECONDS);
            MLMetierImpl premier = service(instant);
            InfoModele info = premier.entrainer(ADMIN);
            assertTrue(info.entraine());
            String avant = empreinte(premier, instant);
            HibernateUtil.fermer();

            verifierBase();
            MLMetierImpl second = service(instant);
            second.chargerAuDemarrage();
            String apres = empreinte(second, instant);
            assertEquals(avant, apres, "Rechargement avec une nouvelle SessionFactory");
            Files.createDirectories(reference.getParent());
            Files.writeString(reference, apres);
            System.out.println("PERSISTANCE après nouvelle SessionFactory, référence identique\n" + apres);
        } finally {
            HibernateUtil.fermer();
            if (ancien == null) System.clearProperty(URL);
            else System.setProperty(URL, ancien);
        }
    }

    private static void verifierBase() {
        String nom = HibernateUtil.session(s -> s.doReturningWork(c -> c.getCatalog()));
        assertEquals(BASE, nom);
    }

    private static MLMetierImpl service(Instant instant) {
        return new MLMetierImpl(new ModeleMLDaoImpl(), new LocationDaoImpl(), new ReservationDaoImpl(),
            new UtilisateurDaoImpl(), new TransactionDaoImpl(), Clock.fixed(instant, ZoneId.of("Africa/Casablanca")));
    }

    private static String empreinte(MLMetierImpl ml, Instant instant) throws Exception {
        InfoModele info = ml.consulter(ADMIN);
        assertTrue(info.entraine(), "Aucun modèle actif");
        PredictionRetard p = ml.predire(AGENT, RESERVATION);
        assertTrue(p.disponible());
        assertNotNull(p.risqueRetard());
        assertEquals(info.version(), p.version());
        var ligne = new ModeleMLDaoImpl().dernier();
        assertNotNull(ligne);
        assertEquals(info.version(), ligne.getVersion());
        assertEquals(info.dateEntrainement(), ligne.getDateEntrainement());
        assertEquals(info.metriques(), ligne.getMetriques());
        assertTrue(ligne.getModele().length > 0);
        String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(ligne.getModele()));
        return instant + "\nversion=" + info.version() + " date=" + info.dateEntrainement()
            + "\n" + info.metriques() + "\nreservation=" + RESERVATION + " " + p.message()
            + "\nmodele_octets=" + ligne.getModele().length + " sha256=" + sha + "\n";
    }
}
