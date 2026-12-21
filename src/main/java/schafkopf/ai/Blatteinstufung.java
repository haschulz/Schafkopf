package schafkopf.ai;

import schafkopf.model.Card;
import schafkopf.model.GameContract;
import schafkopf.model.GameType;
import schafkopf.model.Rank;
import schafkopf.model.RufspielContract;
import schafkopf.model.SoloContract;
import schafkopf.model.Suit;
import schafkopf.model.WenzContract;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Minimum hands for Klopfen and bidding from doc/wissen/blattbewertung.md (SL, SG, DI) and
 * doc/wissen/nutzerwissen.md (N). They bound which games a bot may announce; they are not a strength estimate.
 * Without a seat, the variant of a seat-dependent rule that holds at every seat is used.
 */
public final class Blatteinstufung {
    private static final List<Suit> RUFFARBEN = List.of(Suit.EICHEL, Suit.GRAS, Suit.SCHELLEN);
    private static final List<GameType> RANGFOLGE = List.of(
            GameType.FARBSOLO, GameType.WENZ, GameType.FARBWENZ, GameType.RUFSPIEL);
    private static final String SOLO = "SL 7";
    private static final String WENZ = "SL 5";
    private static final String FARBWENZ = "SL Farbwenz";
    private static final String SAUSPIEL = "SL 3";

    /** {@code farbe} is the trump suit, for a Sauspiel the suit to call; null for a Wenz. */
    public record Urteil(GameType spielart, Suit farbe, int truempfe, boolean vertretbar, String kennung,
                         String grund) {
        public String text() {
            return "[" + kennung + "] " + grund;
        }

        public String spielname() {
            String name = switch (spielart) {
                case RUFSPIEL -> "Sauspiel";
                case FARBSOLO -> "Solo";
                case FARBWENZ -> "Farbwenz";
                default -> "Wenz";
            };
            return farbe == null ? name : farbe.displayName() + "-" + name;
        }
    }

    public record Klopfen(boolean klopft, String kennung, String grund) {
        public String text() {
            return "[" + kennung + "] " + grund;
        }
    }

    /** One table row: the condition and its wording when met and when not. */
    private record Zeile(boolean vertretbar, String ja, String nein) {
        String grund() {
            return vertretbar ? ja : nein;
        }
    }

    private Blatteinstufung() {
    }

    /** All verdicts for an eight-card hand: four Soli, Wenz, four Farbwenz, Sauspiel. */
    public static List<Urteil> einstufen(List<Card> hand, boolean vorhand) {
        List<Urteil> urteile = new ArrayList<>();
        for (Suit farbe : Suit.values()) {
            urteile.add(solo(hand, farbe));
        }
        urteile.add(wenz(hand, vorhand));
        for (Suit farbe : Suit.values()) {
            urteile.add(farbwenz(hand, farbe));
        }
        urteile.add(sauspiel(hand));
        return urteile;
    }

    public static Urteil urteil(List<Card> hand, GameType spielart, Suit farbe) {
        return urteil(hand, spielart, farbe, false);
    }

    public static Urteil urteil(List<Card> hand, GameType spielart, Suit farbe, boolean vorhand) {
        return switch (spielart) {
            case FARBSOLO -> solo(hand, farbe);
            case WENZ -> wenz(hand, vorhand);
            case FARBWENZ -> farbwenz(hand, farbe);
            case RUFSPIEL -> {
                Urteil urteil = sauspiel(hand);
                yield farbe == null ? urteil : new Urteil(GameType.RUFSPIEL, farbe, urteil.truempfe(),
                        urteil.vertretbar() && rufbareFarben(hand).contains(farbe), urteil.kennung(), urteil.grund());
            }
            default -> throw new IllegalArgumentException("Keine Mindestblätter für " + spielart);
        };
    }

    public static boolean vertretbar(List<Card> hand, GameType spielart, Suit farbe) {
        return urteil(hand, spielart, farbe, false).vertretbar();
    }

    /** Bot filter on the caller's hand: a Tout counts like the game without Tout, a Sauspiel only in the SL 3 suit. */
    public static boolean vertretbar(GameContract contract, boolean vorhand) {
        Suit farbe = null;
        if (contract instanceof RufspielContract rufspiel) {
            Urteil urteil = sauspiel(contract.caller().hand());
            return urteil.vertretbar() && urteil.farbe() == rufspiel.calledSuit();
        } else if (contract instanceof SoloContract solo) {
            farbe = solo.trumpSuit();
        } else if (contract instanceof WenzContract wenz) {
            farbe = wenz.trumpSuit();
        }
        return urteil(contract.caller().hand(), contract.gameType(), farbe, vorhand).vertretbar();
    }

    public static Optional<Urteil> besteAnsage(List<Card> hand, Set<GameType> erlaubt) {
        return besteAnsage(hand, erlaubt, false);
    }

    /** Highest-ranking defensible game; within one game type the suit with the most trumps. */
    public static Optional<Urteil> besteAnsage(List<Card> hand, Set<GameType> erlaubt, boolean vorhand) {
        return einstufen(hand, vorhand).stream()
                .filter(urteil -> urteil.vertretbar() && erlaubt.contains(urteil.spielart()))
                .min(Comparator.<Urteil>comparingInt(urteil -> RANGFOLGE.indexOf(urteil.spielart()))
                        .thenComparing(Comparator.comparingInt(Urteil::truempfe).reversed()));
    }

    public static List<Urteil> staerkstesJeSpielart(List<Card> hand) {
        return staerkstesJeSpielart(hand, false);
    }

    /** Per game type the defensible verdict, otherwise the one with the most trumps: explains a pass. */
    public static List<Urteil> staerkstesJeSpielart(List<Card> hand, boolean vorhand) {
        List<Urteil> alle = einstufen(hand, vorhand);
        return RANGFOLGE.stream().map(spielart -> alle.stream()
                .filter(urteil -> urteil.spielart() == spielart)
                .max(Comparator.comparing(Urteil::vertretbar).thenComparingInt(Urteil::truempfe))
                .orElseThrow()).toList();
    }

    public static Klopfen klopfen(List<Card> karten) {
        return klopfen(karten, false);
    }

    /** SL 2 for the first four cards. */
    public static Klopfen klopfen(List<Card> karten, boolean vorhand) {
        long truempfe = karten.stream().filter(Blatteinstufung::istSauspielTrumpf).count();
        int ober = zaehle(karten, Rank.OBER);
        int unter = zaehle(karten, Rank.UNTER);
        long fehlSauen = karten.stream().filter(card -> card.rank() == Rank.SAU && card.suit() != Suit.HERZ).count();
        boolean hoherOber = hat(karten, Suit.EICHEL, Rank.OBER) || hat(karten, Suit.GRAS, Rank.OBER)
                || hat(karten, Suit.HERZ, Rank.OBER);
        if (truempfe == 4) {
            return new Klopfen(true, "SL 2", "Vier Trümpfe.");
        }
        if (truempfe == 3 && hoherOber) {
            return new Klopfen(true, "SL 2", "Drei Trümpfe, darunter Eichel-, Gras- oder Herz-Ober.");
        }
        if (truempfe == 2 && ober == 2 && fehlSauen >= 1) {
            return new Klopfen(true, "SL 2", "Zwei Ober und eine Fehl-Sau.");
        }
        if (truempfe == 2 && unter == 2 && fehlSauen >= 2) {
            return new Klopfen(true, "SL 2", "Zwei Unter und zwei Fehl-Sauen.");
        }
        if (truempfe <= 1 && fehlSauen == 3) {
            return new Klopfen(true, "SL 2", "Drei Fehl-Sauen.");
        }
        // SL 2: for a Wenz the leader needs any Unter, every other seat the Eichel-Unter.
        boolean wenzUnter = vorhand ? unter >= 1 : hat(karten, Suit.EICHEL, Rank.UNTER);
        if (wenzUnter && zaehle(karten, Rank.SAU) >= 2) {
            return new Klopfen(true, "SL 2", "Unter und zwei Sauen: Aussicht auf einen Wenz.");
        }
        return new Klopfen(false, "SL 2", "Keine drei Karten, die für ein eigenes Spiel taugen.");
    }

    /** Callable suits: at least one card of the suit, but not its Sau. */
    public static List<Suit> rufbareFarben(List<Card> hand) {
        return RUFFARBEN.stream()
                .filter(farbe -> !hat(hand, farbe, Rank.SAU) && !fehlkarten(hand, farbe).isEmpty())
                .toList();
    }

    private static Urteil sauspiel(List<Card> hand) {
        int truempfe = (int) hand.stream().filter(Blatteinstufung::istSauspielTrumpf).count();
        int ober = zaehle(hand, Rank.OBER);
        int unter = zaehle(hand, Rank.UNTER);
        long fehlSauen = RUFFARBEN.stream().filter(farbe -> hat(hand, farbe, Rank.SAU)).count();
        long freieFarben = RUFFARBEN.stream().filter(farbe -> fehlkarten(hand, farbe).isEmpty()).count();
        boolean hoherOber = hat(hand, Suit.EICHEL, Rank.OBER) || hat(hand, Suit.GRAS, Rank.OBER)
                || hat(hand, Suit.HERZ, Rank.OBER);
        // SL 3, DI 1.3: shortest suit, on a tie the one with the higher own card.
        Suit ruffarbe = rufbareFarben(hand).stream()
                .min(Comparator.<Suit>comparingInt(farbe -> fehlkarten(hand, farbe).size())
                        .thenComparingInt(farbe -> -hoechsterRang(fehlkarten(hand, farbe))))
                .orElse(null);
        if (ruffarbe == null) {
            return new Urteil(GameType.RUFSPIEL, null, truempfe, false, "DI 1.6",
                    "Gesperrt: keine Sau kann gerufen werden.");
        }
        boolean vertretbar;
        String grund;
        if (truempfe >= 6) {
            vertretbar = true;
            grund = truempfe + " Trümpfe reichen für ein Sauspiel.";
        } else if (truempfe == 5) {
            vertretbar = freieFarben >= 1 || fehlSauen >= 1 || (ober >= 2 && unter >= 1);
            grund = vertretbar
                    ? "Fünf Trümpfe mit freier Farbe, Fehl-Sau oder zwei Obern und einem Unter."
                    : "Fünf Trümpfe, aber in jeder Farbe ein Spatz ohne zwei Ober und einen Unter.";
        } else if (truempfe == 4) {
            vertretbar = hoherOber && unter >= 1 && fehlSauen >= 2;
            grund = vertretbar
                    ? "Vier Trümpfe mit Herz-Ober oder höher, einem Unter und zwei Sauen."
                    : "Vier Trümpfe ohne Herz-Ober oder höher, einen Unter und zwei Sauen.";
        } else {
            vertretbar = false;
            grund = "Nur " + truempfe + " Trümpfe.";
        }
        return new Urteil(GameType.RUFSPIEL, ruffarbe, truempfe, vertretbar, SAUSPIEL, grund);
    }

    private static Urteil solo(List<Card> hand, Suit farbe) {
        int ober = zaehle(hand, Rank.OBER);
        int unter = zaehle(hand, Rank.UNTER);
        List<Card> fehl = hand.stream().filter(card -> card.suit() != farbe && !istOberOderUnter(card)).toList();
        int truempfe = hand.size() - fehl.size();
        long fehlSauen = fehl.stream().filter(card -> card.rank() == Rank.SAU).count();
        boolean schmiertrumpf = hat(hand, farbe, Rank.SAU) || hat(hand, farbe, Rank.ZEHN);
        boolean eichelOber = hat(hand, Suit.EICHEL, Rank.OBER);
        boolean grasOber = hat(hand, Suit.GRAS, Rank.OBER);
        if (ober == 0) {
            return new Urteil(GameType.FARBSOLO, farbe, truempfe, false, "N-Blatteinstufung",
                    "Ein Solo ohne Ober ist nicht zu gewinnen.");
        }
        Zeile zeile = switch (truempfe) {
            case 8 -> new Zeile(schmiertrumpf || eichelOber, "Acht Trümpfe mit Schmiertrumpf oder Eichel-Ober.",
                    "Acht Trümpfe ohne Schmiertrumpf und ohne Eichel-Ober.");
            case 7 -> fehlSauen == 1
                    ? new Zeile(schmiertrumpf, "Sieben Trümpfe mit Schmiertrumpf und einer Fehl-Sau.",
                            "Sieben Trümpfe und eine Fehl-Sau, aber kein Schmiertrumpf.")
                    : new Zeile(ober >= 2 && unter >= 2,
                            "Sieben Trümpfe mit zwei Obern und zwei Untern, dazu ein Spatz.",
                            "Sieben Trümpfe und ein Spatz, aber keine zwei Ober und zwei Unter.");
            case 6 -> new Zeile((eichelOber && grasOber) || (ober >= 3 && fehlSauen >= 1),
                    "Sechs Trümpfe mit zwei laufenden Obern oder drei Obern und einer Sau.",
                    "Sechs Trümpfe ohne zwei laufende Ober und ohne drei Ober mit einer Sau.");
            case 5 -> new Zeile(eichelOber && grasOber && hat(hand, Suit.HERZ, Rank.OBER) && fehlSauen >= 2
                    && fehl.stream().map(Card::suit).distinct().count() == 2,
                    "Fünf Trümpfe mit drei laufenden Obern, zwei Sauen und freier dritter Farbe.",
                    "Fünf Trümpfe ohne drei laufende Ober, zwei Sauen und freie dritte Farbe.");
            default -> new Zeile(false, "",
                    "Mit " + truempfe + " Trümpfen ist ein Solo normalerweise nicht zu gewinnen.");
        };
        return new Urteil(GameType.FARBSOLO, farbe, truempfe, zeile.vertretbar(), SOLO, zeile.grund());
    }

    private static Urteil wenz(List<Card> hand, boolean vorhand) {
        int unter = zaehle(hand, Rank.UNTER);
        boolean eichelUnter = hat(hand, Suit.EICHEL, Rank.UNTER);
        int sauen = zaehle(hand, Rank.SAU);
        int farbstiche = Arrays.stream(Suit.values()).mapToInt(farbe -> wenzFarbsticheDerGegner(hand.stream()
                .filter(card -> card.suit() == farbe && card.rank() != Rank.UNTER).toList())).sum();
        if (unter <= 1) {
            return wenzMitHoechstensEinemUnter(hand, unter, sauen, vorhand);
        }
        if (unter == 2 && !eichelUnter) {
            // SL 5: on lead three Sauen are enough, at every other seat it takes all four.
            Zeile zeile = new Zeile(sauen >= (vorhand ? 3 : 4) && farbstiche <= 1,
                    "Zwei Unter ohne Eichel-Unter, aber " + sauen + " Sauen und höchstens ein Farbstich der Gegner.",
                    "Zwei Unter ohne Eichel-Unter: dafür braucht es " + (vorhand ? "am Ausspiel drei" : "alle")
                            + " Sauen und höchstens einen Farbstich der Gegner.");
            return new Urteil(GameType.WENZ, null, unter, zeile.vertretbar(), WENZ, zeile.grund());
        }
        // SL 5: opponents' trump tricks by own Unter; "null bis einer" counts as one.
        int trumpfstiche = unter == 4 || (unter == 3 && eichelUnter) ? 0 : 1;
        String stiche = unter + " Unter; die Gegner machen wahrscheinlich " + trumpfstiche + " Trumpf- und "
                + farbstiche + " Farbstiche";
        Zeile zeile = new Zeile(trumpfstiche + farbstiche <= 2, stiche + ".", stiche + ", das sind mehr als zwei.");
        return new Urteil(GameType.WENZ, null, unter, zeile.vertretbar(), WENZ, zeile.grund());
    }

    /** SG 1 rows for one or no Unter; with one Unter and three Sauen only the leader may hold any Unter (SL 5). */
    private static Urteil wenzMitHoechstensEinemUnter(List<Card> hand, int unter, int sauen, boolean vorhand) {
        long sauenMitZehn = Arrays.stream(Suit.values())
                .filter(farbe -> hat(hand, farbe, Rank.SAU) && hat(hand, farbe, Rank.ZEHN)).count();
        boolean genugSauen = unter == 0 ? sauen == 4 && sauenMitZehn >= 3
                : sauenMitZehn >= 2
                        && (sauen == 4 || (sauen == 3 && (vorhand || hat(hand, Suit.EICHEL, Rank.UNTER))));
        Zeile zeile = new Zeile(genugSauen,
                "Wenz mit " + unter + " Unter, " + sauen + " Sauen, davon " + sauenMitZehn + " mit Zehn.",
                "Mit " + unter + " Unter fehlen die Sauen mit Zehn für einen Wenz.");
        return new Urteil(GameType.WENZ, null, unter, zeile.vertretbar(), "SG 1", zeile.grund());
    }

    /** SL 5 table of the opponents' probable tricks per suit holding; ranges count with their upper end. */
    private static int wenzFarbsticheDerGegner(List<Card> farbe) {
        boolean sau = farbe.stream().anyMatch(card -> card.rank() == Rank.SAU);
        boolean zehn = farbe.stream().anyMatch(card -> card.rank() == Rank.ZEHN);
        boolean koenig = farbe.stream().anyMatch(card -> card.rank() == Rank.KOENIG);
        int karten = farbe.size();
        if (karten == 0 || (sau && (zehn || karten == 1 || karten >= 5))) {
            return 0;
        }
        if (sau || karten >= 5) {
            return 1;
        }
        if (karten == 1 || (zehn && (koenig || karten == 4))) {
            return 1;
        }
        return 2;
    }

    private static Urteil farbwenz(List<Card> hand, Suit farbe) {
        List<Card> fehl = hand.stream().filter(card -> card.suit() != farbe && card.rank() != Rank.UNTER).toList();
        int truempfe = hand.size() - fehl.size();
        boolean eichelUnter = hat(hand, Suit.EICHEL, Rank.UNTER);
        boolean grasUnter = hat(hand, Suit.GRAS, Rank.UNTER);
        boolean herzUnter = hat(hand, Suit.HERZ, Rank.UNTER);
        boolean trumpfanzug = eichelUnter || (grasUnter && herzUnter);
        long sichere = fehl.stream().filter(card -> card.rank() == Rank.SAU
                || (card.rank() == Rank.ZEHN && hat(hand, card.suit(), Rank.SAU))).count();
        boolean beideHoechsten = eichelUnter && grasUnter;
        Zeile zeile = switch (truempfe) {
            case 8 -> new Zeile(true, "Acht Trümpfe.", "");
            case 7 -> new Zeile(trumpfanzug || sichere == 1,
                    "Sieben Trümpfe mit Trumpfanzug oder einer Farb-Sau als achter Karte.",
                    "Sieben Trümpfe ohne Trumpfanzug und ohne Farb-Sau.");
            case 6 -> new Zeile(sichere >= 2 || beideHoechsten,
                    "Sechs Trümpfe mit zwei sicheren Farbkarten oder den beiden höchsten Untern.",
                    "Sechs Trümpfe ohne zwei sichere Farbkarten und ohne die beiden höchsten Unter.");
            case 5 -> new Zeile((sichere >= 2 && trumpfanzug) || (beideHoechsten && herzUnter),
                    "Fünf Trümpfe mit sicheren Farbkarten und Trumpfanzug oder mit drei Laufenden.",
                    "Fünf Trümpfe ohne sichere Farbkarten mit Trumpfanzug und ohne drei Laufende.");
            case 4 -> new Zeile(beideHoechsten && fehl.size() - sichere <= 1,
                    "Vier Trümpfe mit den beiden höchsten Untern und höchstens einer Lusche.",
                    "Vier Trümpfe ohne die beiden höchsten Unter oder mit mehr als einer Lusche.");
            default -> new Zeile(false, "", "Nur " + truempfe + " Trümpfe.");
        };
        return new Urteil(GameType.FARBWENZ, farbe, truempfe, zeile.vertretbar(), FARBWENZ, zeile.grund());
    }

    private static boolean istOberOderUnter(Card card) {
        return card.rank() == Rank.OBER || card.rank() == Rank.UNTER;
    }

    private static boolean istSauspielTrumpf(Card card) {
        return istOberOderUnter(card) || card.suit() == Suit.HERZ;
    }

    private static List<Card> fehlkarten(List<Card> hand, Suit farbe) {
        return hand.stream().filter(card -> card.suit() == farbe && !istOberOderUnter(card)).toList();
    }

    private static int hoechsterRang(List<Card> karten) {
        return karten.stream().mapToInt(card -> card.rank().ordinal()).max().orElse(-1);
    }

    private static boolean hat(List<Card> hand, Suit farbe, Rank rang) {
        return hand.contains(new Card(farbe, rang));
    }

    private static int zaehle(List<Card> hand, Rank rang) {
        return (int) hand.stream().filter(card -> card.rank() == rang).count();
    }
}
