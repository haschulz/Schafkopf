package schafkopf.szenario;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import schafkopf.ai.BeliefSampler;
import schafkopf.ai.Blatteinstufung;
import schafkopf.ai.DecisionAnalysis;
import schafkopf.ai.DecisionInformation;
import schafkopf.ai.GameBiddingAdvisor;
import schafkopf.ai.SimpleBot;
import schafkopf.ai.policy.ContractValueModel;
import schafkopf.ai.policy.PolicyGenome;
import schafkopf.analysis.GameRecord;
import schafkopf.config.SchafkopfConfig;
import schafkopf.model.Card;
import schafkopf.model.GameContract;
import schafkopf.model.GameType;
import schafkopf.model.Personality;
import schafkopf.model.Player;
import schafkopf.model.Rank;
import schafkopf.model.RufspielContract;
import schafkopf.model.SoloContract;
import schafkopf.model.Suit;
import schafkopf.model.WenzContract;
import schafkopf.rules.MoveExplanation;
import schafkopf.rules.RuleEngine;
import schafkopf.state.SchafkopfGame;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Runs the user-editable scenarios under doc/szenarien against the bot that ships in the app.
 * The file format is described at the top of doc/szenarien/kartenspiel.txt.
 */
class SzenarienTest {
    private static final Path DIRECTORY = Paths.get("doc", "szenarien");
    private static final Path REPORT = Paths.get("target", "szenarien-bericht.txt");
    private static final int WORLDS = 24;
    private static final List<String> DEFAULT_NAMES = List.of("Sepp", "Hans", "Franz", "Du");
    private static final Set<GameType> BID_TYPES = Set.of(
            GameType.RUFSPIEL, GameType.FARBWENZ, GameType.FARBSOLO, GameType.WENZ);
    private static final Map<String, String> ALIASES = Map.of(
            "schelln", "schellen", "ass", "sau", "as", "sau", "zehn", "10", "zehner", "10", "koenig", "könig");
    private static final RuleEngine RULES = new RuleEngine();
    private static final PolicyGenome GENOME = PolicyGenome.load(Paths.get("config", "policy-genome.properties"));
    private static final List<String> REPORT_LINES = new ArrayList<>();

    private record Szenario(String name, String file, Map<String, List<String>> fields) {
        String one(String key, String fallback) {
            List<String> values = fields.get(key);
            return values == null ? fallback : values.get(values.size() - 1);
        }

        String required(String key) {
            String value = one(key, null);
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(name + ": Feld '" + key + "' fehlt");
            }
            return value;
        }

        List<String> all(String key) {
            return fields.getOrDefault(key, List.of());
        }

        List<String> list(String key) {
            return Arrays.stream(one(key, "").split(",")).map(String::strip).filter(part -> !part.isEmpty()).toList();
        }
    }

    private record Ergebnis(boolean bestanden, String gespielt) {
    }

    @TestFactory
    Stream<DynamicTest> szenarien() throws IOException {
        return load().stream().map(szenario -> DynamicTest.dynamicTest(szenario.name(), () -> check(szenario)));
    }

    @AfterAll
    static void writeReport() throws IOException {
        Files.createDirectories(REPORT.getParent());
        Files.write(REPORT, REPORT_LINES);
    }

    private void check(Szenario szenario) {
        String stand = szenario.one("stand", "gruen").toLowerCase(Locale.GERMAN);
        if (stand.equals("frage")) {
            REPORT_LINES.add("FRAGE  " + szenario.name() + " | " + szenario.one("grund", ""));
            Assumptions.abort("Offene Frage: " + szenario.one("grund", ""));
        }
        Ergebnis ergebnis = switch (szenario.one("art", "karte").toLowerCase(Locale.GERMAN)) {
            case "karte" -> karte(szenario);
            case "ansage", "verhandlung" -> ansage(szenario);
            case "klopfen" -> klopfen(szenario);
            default -> throw new IllegalArgumentException(szenario.name() + ": unbekannte art");
        };
        String erwartung = "erwartet: " + szenario.one("erwartet", "-") + " | nicht: " + szenario.one("nicht", "-");
        REPORT_LINES.add((ergebnis.bestanden() ? "GRUEN  " : "ROT    ") + szenario.name()
                + " [" + szenario.one("regel", "-") + "] | " + erwartung + " | gespielt: " + ergebnis.gespielt());
        if (stand.equals("offen")) {
            if (ergebnis.bestanden()) {
                fail(szenario.name() + " besteht jetzt. Bitte in " + szenario.file() + " 'stand: gruen' setzen.");
            }
            Assumptions.abort("Noch offen. " + erwartung + " | gespielt: " + ergebnis.gespielt());
        }
        assertTrue(ergebnis.bestanden(), szenario.name() + ": " + erwartung + " | gespielt: " + ergebnis.gespielt());
    }

    private Ergebnis karte(Szenario szenario) {
        List<String> names = szenario.list("spieler").isEmpty() ? DEFAULT_NAMES : szenario.list("spieler");
        GameRecord.ContractSpec contract = contract(szenario.required("ansage"), names);
        List<GameRecord.Play> plays = new ArrayList<>();
        for (String stich : szenario.all("stich")) {
            List<GameRecord.Play> trick = plays(stich, names);
            if (trick.size() != 4) {
                throw new IllegalArgumentException(szenario.name() + ": ein 'stich' hat vier Karten");
            }
            plays.addAll(trick);
        }
        plays.addAll(plays(szenario.one("tisch", ""), names));
        int observer = seat(szenario.required("am-zug"), names);
        int leader = plays.isEmpty() ? observer : plays.get(0).seat();
        DecisionInformation information = new DecisionInformation(names, observer,
                cards(szenario.required("hand")), plays, contract, leader, SchafkopfConfig.defaults(), 1);

        BeliefSampler sampler = new BeliefSampler();
        List<List<List<Card>>> worlds = sampler.sample(information, contract, WORLDS, information.seed());
        Map<Card, Integer> chosen = new LinkedHashMap<>();
        Map<Card, String> reasons = new LinkedHashMap<>();
        for (List<List<Card>> world : worlds) {
            SchafkopfGame game = sampler.replay(information, contract, world, new SimpleBot(RULES, true, GENOME));
            if (game.players().indexOf(game.currentPlayer()) != observer) {
                throw new IllegalArgumentException(szenario.name() + ": 'am-zug' passt nicht zum Spielverlauf");
            }
            MoveExplanation move = game.previewBotTurn();
            chosen.merge(move.card(), 1, Integer::sum);
            reasons.putIfAbsent(move.card(), move.tacticalReasoning());
        }
        Set<Card> expected = new LinkedHashSet<>(cards(szenario.one("erwartet", "")));
        Set<Card> forbidden = new LinkedHashSet<>(cards(szenario.one("nicht", "")));
        boolean passed = chosen.keySet().stream().allMatch(card ->
                (expected.isEmpty() || expected.contains(card)) && !forbidden.contains(card));
        List<String> played = new ArrayList<>();
        chosen.forEach((card, count) -> played.add(card.shortName() + " (" + count + " von " + worlds.size()
                + " Verteilungen; " + reasons.get(card) + ")"));
        return new Ergebnis(passed, String.join("; ", played));
    }

    /**
     * The bot's bid as in GameSession: first round (art ansage) or over a standing bid (art verhandlung).
     * Without 'sitz' every possible seat must give an accepted answer; the bot types do not differ before step 10.
     */
    private Ergebnis ansage(Szenario szenario) {
        String typ = szenario.one("typ", "solide").toUpperCase(Locale.GERMAN);
        if (!typ.equals("ALLE")) {
            Personality.valueOf(typ);
        }
        String gebot = szenario.one("gebot", null);
        boolean vorMirDad = gebot != null || szenario.one("vor-mir", "").equalsIgnoreCase("dad");
        List<Integer> sitze = szenario.one("sitz", null) != null
                ? List.of(Integer.parseInt(szenario.required("sitz")))
                : vorMirDad ? List.of(2, 3, 4) : List.of(1, 2, 3, 4);
        List<Player> players = DEFAULT_NAMES.stream().map(name -> new Player(name, name)).toList();
        Player bot = players.get(0);
        bot.setHand(new ArrayList<>(cards(szenario.required("hand"))));
        GameBiddingAdvisor advisor = new GameBiddingAdvisor(RULES, GENOME, ignored -> { }, ContractValueModel.empty());
        List<String> calls = new ArrayList<>();
        List<String> played = new ArrayList<>();
        for (int sitz : sitze) {
            if (sitz < 1 || sitz > 4 || (vorMirDad && sitz == 1)) {
                throw new IllegalArgumentException(szenario.name() + ": 'sitz' passt nicht zur Lage");
            }
            DecisionInformation information = new DecisionInformation(DEFAULT_NAMES, 0, bot.hand(), List.of(),
                    null, (5 - sitz) % 4, SchafkopfConfig.defaults(), 1);
            var ansage = gebot == null
                    ? advisor.firstRound(bot, BID_TYPES, information, vorMirDad)
                    : advisor.secondRound(bot, BID_TYPES, information, gebot(gebot, players.get(information.leaderSeat())));
            String call = ansage == null ? (gebot == null ? "weiter" : "weg")
                    : switch (ansage.contract().gameType()) {
                        case RUFSPIEL -> "sauspiel";
                        case FARBSOLO -> "solo";
                        case FARBWENZ -> "farbwenz";
                        default -> ansage.contract().gameType().name().toLowerCase(Locale.ROOT);
                    };
            calls.add(call);
            String zahlen = advisor.lastAnalysis() == null || ansage == null ? "" : String.format(Locale.GERMAN,
                    ", Gewinn %.0f %%, Ø %+.0f ct",
                    100 * advisor.lastAnalysis().alternatives().get(advisor.lastAnalysis().selectedAction()).winProbability(),
                    ansage.score());
            played.add("Sitz " + sitz + ": " + (ansage == null ? call
                    : DecisionAnalysis.actionLabel(advisor.lastAnalysis().selectedAction()) + zahlen));
        }
        String grund = String.join(" ", Blatteinstufung.staerkstesJeSpielart(bot.hand(), sitze.contains(1)).stream()
                .map(value -> value.spielname() + ": " + value.text()).toList());
        return new Ergebnis(matches(szenario, calls), String.join("; ", played) + " | Mindestblatt: " + grund);
    }

    /** A standing bid by the leader; only its rank matters, the bot does not know its suit. */
    private static GameContract gebot(String text, Player caller) {
        boolean tout = text.toLowerCase(Locale.GERMAN).endsWith("tout");
        String spiel = text.toLowerCase(Locale.GERMAN).replace("-tout", "").replace(" tout", "").strip();
        return switch (spiel) {
            case "sauspiel" -> new RufspielContract(caller, Suit.EICHEL);
            case "farbwenz" -> new WenzContract(caller, Suit.HERZ, tout);
            case "wenz" -> new WenzContract(caller, tout);
            case "solo" -> new SoloContract(caller, Suit.HERZ, tout);
            default -> throw new IllegalArgumentException("Unbekanntes Gebot: " + text);
        };
    }

    private Ergebnis klopfen(Szenario szenario) {
        boolean vorhand = szenario.one("sitz", "2").strip().equals("1");
        Blatteinstufung.Klopfen klopfen = Blatteinstufung.klopfen(cards(szenario.required("hand")), vorhand);
        String actual = klopfen.klopft() ? "ja" : "nein";
        return new Ergebnis(matches(szenario, List.of(actual)), actual + " " + klopfen.text());
    }

    private boolean matches(Szenario szenario, List<String> actual) {
        List<String> expected = szenario.list("erwartet").stream().map(word -> word.toLowerCase(Locale.GERMAN)).toList();
        List<String> forbidden = szenario.list("nicht").stream().map(word -> word.toLowerCase(Locale.GERMAN)).toList();
        return actual.stream().allMatch(word ->
                (expected.isEmpty() || expected.contains(word)) && !forbidden.contains(word));
    }

    private static List<Szenario> load() throws IOException {
        List<Szenario> szenarien = new ArrayList<>();
        try (Stream<Path> files = Files.list(DIRECTORY)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".txt")).sorted().toList()) {
                Map<String, List<String>> fields = null;
                for (String rawLine : Files.readAllLines(file)) {
                    String line = rawLine.strip();
                    int colon = line.indexOf(':');
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    if (colon < 0) {
                        throw new IllegalArgumentException(file + ": Zeile ohne 'feld:' -> " + line);
                    }
                    String key = line.substring(0, colon).strip().toLowerCase(Locale.GERMAN);
                    String value = line.substring(colon + 1).strip();
                    if (key.equals("szenario")) {
                        fields = new LinkedHashMap<>();
                        szenarien.add(new Szenario(value, file.toString(), fields));
                    } else if (fields == null) {
                        throw new IllegalArgumentException(file + ": '" + key + "' steht vor dem ersten 'szenario:'");
                    } else {
                        fields.computeIfAbsent(key, ignored -> new ArrayList<>()).add(value);
                    }
                }
            }
        }
        return szenarien;
    }

    private static GameRecord.ContractSpec contract(String text, List<String> names) {
        String[] words = text.strip().split("\\s+");
        if (words.length < 2) {
            throw new IllegalArgumentException("ansage: <Spieler> <Spielart> [Farbe] [tout] -> " + text);
        }
        int caller = seat(words[0], names);
        boolean tout = words[words.length - 1].equalsIgnoreCase("tout");
        Suit suit = words.length > 2 && !words[2].equalsIgnoreCase("tout") ? suit(words[2]) : null;
        return switch (words[1].toLowerCase(Locale.GERMAN)) {
            case "sauspiel", "rufspiel" -> new GameRecord.ContractSpec(GameType.RUFSPIEL, caller, suit, false);
            case "solo", "farbsolo" -> new GameRecord.ContractSpec(GameType.FARBSOLO, caller, suit, tout);
            case "wenz" -> new GameRecord.ContractSpec(GameType.WENZ, caller, null, tout);
            case "farbwenz" -> new GameRecord.ContractSpec(GameType.FARBWENZ, caller, suit, false);
            default -> throw new IllegalArgumentException("Unbekannte Spielart in: " + text);
        };
    }

    private static List<GameRecord.Play> plays(String text, List<String> names) {
        List<GameRecord.Play> plays = new ArrayList<>();
        for (String entry : text.split(",")) {
            if (entry.isBlank()) {
                continue;
            }
            String[] parts = entry.strip().split("\\s+", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Erwartet '<Spieler> <Karte>' -> " + entry);
            }
            plays.add(new GameRecord.Play(seat(parts[0], names), card(parts[1])));
        }
        return plays;
    }

    private static int seat(String name, List<String> names) {
        for (int seat = 0; seat < names.size(); seat++) {
            if (names.get(seat).equalsIgnoreCase(name.strip())) {
                return seat;
            }
        }
        throw new IllegalArgumentException("Unbekannter Spieler: " + name);
    }

    private static List<Card> cards(String text) {
        return Arrays.stream(text.split(",")).map(String::strip).filter(part -> !part.isEmpty())
                .map(SzenarienTest::card).toList();
    }

    private static Card card(String text) {
        String[] parts = text.strip().split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Karte nicht erkannt: " + text);
        }
        String rankName = normalise(parts[1]);
        Rank rank = Arrays.stream(Rank.values()).filter(value -> value.displayName().equalsIgnoreCase(rankName))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Unbekannter Rang: " + text));
        return new Card(suit(parts[0]), rank);
    }

    private static Suit suit(String text) {
        String name = normalise(text);
        return Arrays.stream(Suit.values()).filter(value -> value.displayName().equalsIgnoreCase(name))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Unbekannte Farbe: " + text));
    }

    private static String normalise(String text) {
        String lower = text.strip().toLowerCase(Locale.GERMAN);
        return ALIASES.getOrDefault(lower, lower);
    }
}
