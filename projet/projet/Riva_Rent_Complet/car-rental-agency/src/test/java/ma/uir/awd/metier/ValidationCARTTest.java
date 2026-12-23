package ma.uir.awd.metier;

import ma.uir.awd.metier.ml.Features;
import ma.uir.awd.metier.ml.Mesures;
import ma.uir.awd.metier.ml.PartitionChronologique;
import ma.uir.awd.model.HistoriqueLocation;
import org.junit.jupiter.api.Test;
import org.tribuo.Example;
import org.tribuo.Model;
import org.tribuo.MutableDataset;
import org.tribuo.classification.Label;
import org.tribuo.classification.LabelFactory;
import org.tribuo.classification.dtree.CARTClassificationTrainer;
import org.tribuo.impl.ArrayExample;
import org.tribuo.provenance.SimpleDataSourceProvenance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** Test de non-régression du jeu historique livré. Aucune connexion SQL nécessaire. */
class ValidationCARTTest {
    private static final LabelFactory FACTORY = new LabelFactory();
    private static final String LATE = "RETARD";
    private record Resultat(boolean retard, double score) {}
    private record Cas(Map<String, Double> variables, boolean reel, boolean alerte) {}

    @Test
    void validerHistoriqueEtSerialisation() throws IOException {
        List<HistoriqueLocation> historique = lireSeed();
        assertEquals(1250, historique.size());
        var split = PartitionChronologique.diviser(historique);
        assertEquals(LocalDateTime.parse("2026-05-05T09:00"), split.coupure());
        assertEquals(995, split.train().size());
        assertEquals(250, split.test().size());
        assertEquals(5, split.nonTermineesACoupure());
        assertTrue(split.train().stream().allMatch(h -> h.retour().isBefore(split.coupure())));
        assertTrue(split.test().stream().noneMatch(h -> h.depart().isBefore(split.coupure())));
        var clients = historique.stream().collect(Collectors.groupingBy(HistoriqueLocation::clientId));
        List<Example<Label>> train = split.train().stream().map(h -> exemple(
            variables(h, clients), FACTORY.generateOutput(h.enRetard() ? LATE : "A_TEMPS"))).toList();
        var source = new SimpleDataSourceProvenance("sql/seed.sql", OffsetDateTime.now(), FACTORY);
        var donnees = new MutableDataset<>(train, source, FACTORY);
        Model<Label> arbre = new CARTClassificationTrainer(5, 1.0f, false, 42L).train(donnees);
        System.out.printf("train=%d test=%d exclus=%d coupure=%s%n", train.size(), split.test().size(),
            split.nonTermineesACoupure(), split.coupure());
        System.out.println("SPLITS " + arbre.getTopFeatures(-1));

        Path fichier = Files.createTempFile("cart-validation-", ".tribuo");
        Model<Label> relu;
        try {
            try (var out = Files.newOutputStream(fichier)) { arbre.serializeToStream(out); }
            try (var in = Files.newInputStream(fichier)) {
                relu = Model.deserializeFromStream(in).castModel(Label.class);
            }
        } finally {
            Files.deleteIfExists(fichier);
        }

        List<Cas> cas = new ArrayList<>();
        for (var h : split.test()) {
            var x = variables(h, clients);
            Resultat avant = predire(arbre, x);
            assertEquals(avant, predire(relu, x), "Relecture du départ " + h.depart());
            cas.add(new Cas(x, h.enRetard(), avant.retard()));
        }
        System.out.printf("PERSISTANCE : %d/%d classes et scores identiques après relecture.%n", cas.size(), split.test().size());
        boolean majorite = split.train().stream().filter(HistoriqueLocation::enRetard).count() * 2 > train.size();
        List<Boolean> reel = cas.stream().map(Cas::reel).toList();
        Mesures cart = Mesures.compter(reel, cas.stream().map(Cas::alerte).toList());
        Mesures base = Mesures.compter(reel, Collections.nCopies(cas.size(), majorite));
        System.out.println("CART " + cart.texte());
        System.out.println("BASELINE " + base.texte());
        assertEquals(List.of(30, 33, 136, 51), List.of(cart.tp(), cart.fp(), cart.tn(), cart.fn()));
        assertEquals(List.of(0, 0, 169, 81), List.of(base.tp(), base.fp(), base.tn(), base.fn()));
        assertEquals(0.664, cart.accuracy(), 1e-9);
        assertEquals(5.0 / 12, cart.f1(), 1e-9);
        assertTrue(cart.recall() > base.recall());

        groupe("Été", cas, x -> x.containsKey("mois_6") || x.containsKey("mois_7") || x.containsKey("mois_8"));
        groupe("Vendredi à dimanche", cas, x -> x.containsKey("jour_5") || x.containsKey("jour_6") || x.containsKey("jour_7"));
        groupe("Au moins 6 jours", cas, x -> x.get("duree_prevue") >= 6);
        groupe("SUV", cas, x -> x.containsKey("categorie_3"));
        // Comparaisons appariées descriptives, sans interprétation causale.
        comparer(arbre, cas, "duree_prevue", 3, 7);
        comparer(arbre, cas, "mois_", 1, 7);
        comparer(arbre, cas, "jour_", 1, 6);
        comparer(arbre, cas, "categorie_", 1, 3);
        comparer(arbre, cas, "proportion_retards", 0, 0.75);
    }

    private static Map<String, Double> variables(HistoriqueLocation h, Map<Integer, List<HistoriqueLocation>> clients) {
        return Features.calculer(h.categorieId(), h.debutPrevu(), h.finPrevue(), h.depart(),
            h.nombreEquipements(), clients.get(h.clientId()));
    }

    private static Example<Label> exemple(Map<String, Double> x, Label y) {
        return new ArrayExample<>(y, x.keySet().toArray(String[]::new),
            x.values().stream().mapToDouble(Double::doubleValue).toArray());
    }

    private static Resultat predire(Model<Label> arbre, Map<String, Double> x) {
        var p = arbre.predict(exemple(x, FACTORY.getUnknownOutput()));
        double score = p.getOutputScores().get(LATE).getScore();
        assertTrue(score >= 0 && score <= 1);
        return new Resultat(LATE.equals(p.getOutput().getLabel()), score);
    }

    private static void groupe(String nom, List<Cas> cas, Predicate<Map<String, Double>> critere) {
        for (boolean oui : new boolean[]{true, false}) {
            var g = cas.stream().filter(c -> critere.test(c.variables()) == oui).toList();
            assertFalse(g.isEmpty());
            System.out.printf(Locale.ROOT, "%s (%s) n=%d, retards=%.2f%%, alertes=%.2f%%%n", nom,
                oui ? "oui" : "non", g.size(), 100.0 * g.stream().filter(Cas::reel).count() / g.size(),
                100.0 * g.stream().filter(Cas::alerte).count() / g.size());
        }
    }

    private static void comparer(Model<Label> arbre, List<Cas> cas, String cle, double avant, double apres) {
        double[] scores = new double[2];
        for (int i = 0; i < 2; i++) {
            double valeur = i == 0 ? avant : apres;
            for (Cas c : cas) {
                var x = new TreeMap<>(c.variables());
                // Trois retards sur quatre donnent une proportion réalisable de 0,75.
                if (cle.equals("proportion_retards")) x.put("locations_passees", 4.0);
                if (cle.endsWith("_")) {
                    x.keySet().removeIf(k -> k.startsWith(cle));
                    x.put(cle + (int) valeur, 1.0);
                } else {
                    x.put(cle, valeur);
                }
                scores[i] += predire(arbre, x).score();
            }
            scores[i] *= 100.0 / cas.size();
        }
        System.out.printf(Locale.ROOT, "%s %.2f -> %.2f : %.2f%% -> %.2f%% (%+.2f points)%n",
            cle, avant, apres, scores[0], scores[1], scores[1] - scores[0]);
    }

    // Lecture ciblée des INSERT historiques à champs numériques et dates ISO.
    // Les réservations de démonstration à dates relatives sont exclues.
    private static List<HistoriqueLocation> lireSeed() throws IOException {
        Map<Integer, String[]> reservations = new HashMap<>();
        Map<Integer, Integer> equipements = new HashMap<>();
        Map<Integer, String[]> locations = new TreeMap<>();
        for (String ligne : Files.readAllLines(Path.of("sql", "seed.sql"))) {
            boolean reservation = ligne.startsWith("INSERT INTO reservation (") && ligne.contains("'TRANSFORMEE'");
            boolean location = ligne.startsWith("INSERT INTO location (") && ligne.contains("'TERMINEE'");
            if (!reservation && !location && !ligne.startsWith("INSERT INTO reservation_equipement (")) continue;
            String[] v = ligne.substring(ligne.indexOf(" VALUES (") + 9, ligne.lastIndexOf(')'))
                .replace("'", "").split(",");
            int id = Integer.parseInt(v[0]);
            if (reservation) reservations.put(id, v);
            else if (location) locations.put(id, v);
            else equipements.merge(id, 1, Integer::sum);
        }
        List<HistoriqueLocation> historique = new ArrayList<>();
        for (var l : locations.values()) {
            int rid = Integer.parseInt(l[1]);
            String[] r = reservations.get(rid);
            assertNotNull(r, "Réservation manquante " + rid);
            historique.add(new HistoriqueLocation(Integer.valueOf(r[1]), Integer.valueOf(r[3]),
                LocalDateTime.parse(l[4].replace(' ', 'T')), LocalDateTime.parse(l[5].replace(' ', 'T')),
                LocalDate.parse(r[4]), LocalDate.parse(r[5]), equipements.getOrDefault(rid, 0)));
        }
        return historique;
    }
}
