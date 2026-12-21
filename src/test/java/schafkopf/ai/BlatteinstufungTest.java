package schafkopf.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static schafkopf.TestKarten.karten;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import schafkopf.model.Card;
import schafkopf.model.GameType;
import schafkopf.model.Suit;

/** Minimum hands from doc/wissen/blattbewertung.md and nutzerwissen.md; the IDs name the source row. */
class BlatteinstufungTest {
    private static final Set<GameType> ALLE = Set.of(
            GameType.RUFSPIEL, GameType.FARBWENZ, GameType.WENZ, GameType.FARBSOLO);

    @Test
    void klopfenFollowsTheFourCardTableSL2() {
        assertTrue(klopft("Herz-Ober, Schellen-Unter, Herz-9, Herz-7"), "SL 2: vier Trümpfe");
        assertTrue(klopft("Gras-Ober, Schellen-Ober, Herz-Unter, Eichel-Sau"), "SL 2 und N 17.11.: hoher Ober");
        assertFalse(klopft("Schellen-Ober, Schellen-Unter, Herz-7, Eichel-9"), "SL 2: drei Trümpfe ohne hohen Ober");
        assertTrue(klopft("Gras-Ober, Schellen-Ober, Eichel-Sau, Gras-9"), "SL 2: zwei Ober und Fehl-Sau");
        assertTrue(klopft("Gras-Unter, Herz-Unter, Eichel-Sau, Gras-Sau"), "SL 2: zwei Unter, zwei Fehl-Sauen");
        assertFalse(klopft("Gras-Unter, Herz-Unter, Eichel-Sau, Gras-9"), "SL 2: zwei Unter, nur eine Fehl-Sau");
        assertTrue(klopft("Eichel-Sau, Gras-Sau, Schellen-Sau, Eichel-9"), "SL 2: drei Fehl-Sauen");
        assertTrue(klopft("Eichel-Unter, Herz-Sau, Gras-Sau, Eichel-7"), "SL 2: Wenz mit Eichel-Unter");
        assertFalse(klopft("Gras-Unter, Herz-Sau, Gras-Sau, Eichel-7"),
                "SL 2: ohne Eichel-Unter reicht das nur als Ausspieler; der Sitz ist hier unbekannt");
        assertFalse(klopft("Eichel-Ober, Gras-9, Schellen-8, Eichel-7"), "SL 2: ein Ober reicht nicht");
    }

    @Test
    void sauspielNeedsTheMinimumHandSL3() {
        assertFalse(sauspiel("Gras-Ober, Eichel-Unter, Herz-Sau, Herz-9, Herz-7, Eichel-8, Gras-9, Schellen-9")
                .vertretbar(), "SL 3, DI 1.2: fünf Trümpfe, drei Spatzen, nur ein Ober");
        assertTrue(sauspiel("Gras-Ober, Herz-Ober, Eichel-Unter, Herz-9, Herz-7, Eichel-8, Gras-9, Schellen-9")
                .vertretbar(), "SL 3: fünf Trümpfe, drei Spatzen, zwei Ober und ein Unter");
        assertTrue(sauspiel("Herz-Ober, Gras-Unter, Herz-9, Herz-7, Eichel-Sau, Gras-Sau, Schellen-9, Schellen-8")
                .vertretbar(), "SL 3: vier Trümpfe mit Herz-Ober, Unter und zwei Sauen");
        assertFalse(sauspiel("Eichel-Unter, Gras-Unter, Herz-9, Herz-7, Eichel-Sau, Gras-Sau, Schellen-9, Schellen-8")
                .vertretbar(), "SL 3 und N 14.12.: vier Trümpfe mit dem Eichel-Unter als höchstem");
        assertFalse(sauspiel("Eichel-Ober, Schellen-Ober, Eichel-10, Eichel-8, Gras-König, Gras-7, Schellen-8, Herz-7")
                .vertretbar(), "SL 3: drei Trümpfe");
    }

    @Test
    void sauspielIsBlockedWithoutACallableSauDI16() {
        Blatteinstufung.Urteil urteil = sauspiel(
                "Eichel-Ober, Gras-Ober, Herz-Ober, Eichel-Unter, Herz-Sau, Herz-10, Eichel-Sau, Gras-Sau");

        assertFalse(urteil.vertretbar());
        assertEquals("DI 1.6", urteil.kennung());
    }

    @Test
    void calledSuitIsTheShortestThenTheOneWithTheHigherCardSL3() {
        assertEquals(Suit.SCHELLEN, sauspiel(
                "Gras-Ober, Eichel-Unter, Herz-Sau, Herz-9, Herz-7, Eichel-König, Eichel-8, Schellen-9").farbe());
        assertEquals(Suit.EICHEL, sauspiel(
                "Herz-Ober, Schellen-Ober, Gras-Unter, Herz-10, Herz-König, Herz-8, Eichel-9, Gras-7").farbe());
    }

    @Test
    void noSoloWithoutOberWhateverTheTrumpSuit() {
        List<Card> hand = karten("Eichel-Unter, Gras-Unter, Herz-Unter, Gras-Sau, Gras-10, Gras-König, Gras-9, Eichel-Sau");

        for (Suit farbe : Suit.values()) {
            Blatteinstufung.Urteil urteil = Blatteinstufung.urteil(hand, GameType.FARBSOLO, farbe);
            assertFalse(urteil.vertretbar(), "N 17.11.: kein Solo ohne Ober, auch nicht in " + farbe);
            assertEquals("N-Blatteinstufung", urteil.kennung());
        }
    }

    @Test
    void soloVerdictDoesNotDependOnTheTrumpSuit() {
        assertTrue(solo("Eichel-Ober, Gras-Ober, Herz-Ober, Eichel-Unter, Herz-Sau, Herz-10, Herz-9, Eichel-Sau",
                Suit.HERZ), "SL 7: sieben Trümpfe, Fehl-Sau, Schmiertrumpf");
        assertTrue(solo("Eichel-Ober, Gras-Ober, Herz-Ober, Eichel-Unter, Gras-Sau, Gras-10, Gras-9, Eichel-Sau",
                Suit.GRAS), "N 17.11.: für ein Gras-Solo gilt dasselbe wie für ein Herz-Solo");
    }

    @Test
    void soloFollowsTheTrumpCountTableSL7() {
        assertFalse(solo("Schellen-Ober, Eichel-Unter, Gras-Unter, Herz-Unter, Schellen-Unter, Herz-König, Herz-9, Herz-8",
                Suit.HERZ), "SL 7: acht Trümpfe ohne Schmiertrumpf und ohne Eichel-Ober");
        assertTrue(solo("Schellen-Ober, Eichel-Unter, Gras-Unter, Herz-Unter, Schellen-Unter, Herz-König, Herz-9, Herz-10",
                Suit.HERZ), "SL 7: acht Trümpfe mit Schmiertrumpf");
        assertTrue(solo("Eichel-Ober, Gras-Ober, Eichel-Unter, Gras-Unter, Herz-König, Herz-9, Herz-8, Eichel-7",
                Suit.HERZ), "SL 7: sieben Trümpfe, Spatz, zwei Ober und zwei Unter");
        assertFalse(solo("Eichel-Ober, Gras-Ober, Eichel-Unter, Herz-10, Herz-König, Herz-9, Herz-8, Eichel-7",
                Suit.HERZ), "SL 7: sieben Trümpfe, Spatz, nur ein Unter");
        assertTrue(solo("Eichel-Ober, Gras-Ober, Herz-König, Herz-9, Herz-8, Herz-7, Eichel-7, Gras-7",
                Suit.HERZ), "SL 7: sechs Trümpfe mit zwei laufenden Obern");
        assertFalse(solo("Herz-Ober, Schellen-Ober, Gras-Unter, Herz-10, Herz-König, Herz-8, Eichel-9, Gras-7",
                Suit.HERZ), "SL 7: sechs Trümpfe ohne laufende Ober");
        assertFalse(solo("Schellen-Ober, Herz-Unter, Schellen-Unter, Gras-Sau, Gras-10, Gras-9, Eichel-König, Herz-8",
                Suit.GRAS), "SL 7 und N 14.11.: drei Ober und zwei Unter fehlen");
        assertTrue(solo("Eichel-Ober, Gras-Ober, Herz-Ober, Herz-9, Herz-8, Eichel-Sau, Eichel-10, Gras-Sau",
                Suit.HERZ), "SL 7: fünf Trümpfe, drei Laufende, zwei Sauen, dritte Farbe frei");
        assertFalse(solo("Eichel-Ober, Gras-Ober, Herz-Ober, Herz-9, Herz-8, Eichel-Sau, Gras-Sau, Schellen-7",
                Suit.HERZ), "SL 7: fünf Trümpfe, dritte Farbe nicht frei");
        assertFalse(solo("Eichel-Ober, Schellen-Ober, Eichel-10, Eichel-8, Gras-König, Gras-7, Schellen-8, Herz-7",
                Suit.EICHEL), "SL 7: vier Trümpfe, Hans' Blatt vom 17.11.");
    }

    @Test
    void wenzCountsTheOpponentsProbableTricksSL5() {
        assertTrue(wenz("Eichel-Unter, Gras-Unter, Herz-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Schellen-9"),
                "SL 5: vier Unter, ein Spatz");
        assertFalse(wenz("Eichel-Unter, Gras-Unter, Herz-Unter, Schellen-Unter, Eichel-9, Gras-9, Herz-9, Schellen-9"),
                "SL 5: vier Unter, aber vier Spatzen");
        assertTrue(wenz("Eichel-Unter, Gras-Unter, Herz-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Schellen-Sau, Schellen-10"),
                "SL 5: drei Unter mit Eichel-Unter, kein wahrscheinlicher Gegnerstich");
        assertTrue(wenz("Gras-Unter, Herz-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Gras-König, Schellen-Sau"),
                "SL 5: drei Unter ohne Eichel-Unter, ein Trumpf- und ein Farbstich");
        assertFalse(wenz("Gras-Unter, Herz-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Gras-König, Schellen-9"),
                "SL 5: ein Trumpf- und zwei Farbstiche sind mehr als zwei");
        assertFalse(wenz("Gras-Unter, Herz-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Gras-10, Herz-Sau, Schellen-9"),
                "SL 5: zwei Unter ohne Eichel-Unter brauchen ohne Ausspiel alle Sauen");
        assertTrue(wenz("Gras-Unter, Herz-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Herz-Sau, Schellen-Sau, Schellen-10"),
                "SL 5: zwei Unter ohne Eichel-Unter mit allen Sauen");
        assertTrue(wenz("Eichel-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Gras-10, Schellen-Sau, Schellen-König, Herz-9"),
                "SG 1: Eichel-Unter, drei Sauen, zwei davon mit Zehn");
        assertFalse(wenz("Gras-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Gras-10, Schellen-Sau, Schellen-König, Herz-9"),
                "SL 5: mit einem Unter sollte es ohne Ausspiel der Eichel-Unter sein");
        assertTrue(wenz("Eichel-Sau, Eichel-10, Gras-Sau, Gras-10, Herz-Sau, Herz-10, Schellen-Sau, Schellen-9"),
                "SG 1: ohne Unter vier Sauen, drei davon mit Zehn");
        assertFalse(wenz("Eichel-Ober, Schellen-Ober, Eichel-10, Eichel-8, Gras-König, Gras-7, Schellen-8, Herz-7"),
                "SG 1: ohne Unter und ohne Sau");
    }

    @Test
    void farbwenzFollowsTheTrumpCountTable() {
        assertTrue(farbwenz("Gras-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Eichel-König, Eichel-Ober, Eichel-9, Eichel-8",
                Suit.EICHEL), "SL: acht Trümpfe");
        assertTrue(farbwenz("Gras-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Eichel-König, Eichel-9, Eichel-8, Gras-Sau",
                Suit.EICHEL), "SL: sieben Trümpfe mit Farb-Sau als achter Karte");
        assertFalse(farbwenz("Gras-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Eichel-König, Eichel-9, Eichel-8, Gras-9",
                Suit.EICHEL), "SL: sieben Trümpfe ohne Trumpfanzug und ohne Farb-Sau");
        assertTrue(farbwenz("Eichel-Unter, Gras-Unter, Herz-Unter, Gras-Sau, Gras-10, Gras-König, Gras-9, Eichel-Sau",
                Suit.GRAS), "SL: sieben Trümpfe mit Trumpfanzug");
        assertTrue(farbwenz("Gras-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Eichel-König, Eichel-9, Gras-Sau, Schellen-Sau",
                Suit.EICHEL), "SL: sechs Trümpfe mit zwei Sauen");
        assertFalse(farbwenz("Gras-Unter, Schellen-Unter, Eichel-Sau, Eichel-10, Eichel-König, Eichel-9, Gras-Sau, Schellen-9",
                Suit.EICHEL), "SL: sechs Trümpfe mit nur einer sicheren Farbkarte");
        assertTrue(farbwenz("Eichel-Unter, Schellen-Unter, Eichel-König, Eichel-9, Eichel-8, Gras-Sau, Gras-10, Schellen-9",
                Suit.EICHEL), "SL: fünf Trümpfe, Sau und Zehn einer Farbe, Trumpfanzug");
        assertFalse(farbwenz("Gras-Unter, Schellen-Unter, Eichel-König, Eichel-9, Eichel-8, Gras-Sau, Gras-10, Schellen-9",
                Suit.EICHEL), "SL: fünf Trümpfe ohne Trumpfanzug");
        assertTrue(farbwenz("Eichel-Unter, Gras-Unter, Eichel-König, Eichel-9, Gras-Sau, Gras-10, Schellen-Sau, Herz-9",
                Suit.EICHEL), "SL: vier Trümpfe, die beiden höchsten Unter, eine Lusche");
        assertFalse(farbwenz("Eichel-Unter, Gras-Unter, Eichel-König, Eichel-9, Gras-Sau, Gras-10, Schellen-9, Herz-9",
                Suit.EICHEL), "SL: vier Trümpfe mit zwei Luschen");
        assertFalse(farbwenz("Schellen-Ober, Herz-Unter, Schellen-Unter, Gras-Sau, Gras-10, Gras-9, Eichel-König, Herz-8",
                Suit.SCHELLEN), "SL: drei Trümpfe");
    }

    @Test
    void wenzIsPreferredToFarbwenzWithStrongSauenDI414() {
        List<Card> hand = karten(
                "Eichel-Unter, Gras-Unter, Herz-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Schellen-Sau, Schellen-10");

        assertTrue(Blatteinstufung.vertretbar(hand, GameType.FARBWENZ, Suit.EICHEL));
        assertEquals(GameType.WENZ, Blatteinstufung.besteAnsage(hand, ALLE).orElseThrow().spielart());
        assertEquals(GameType.FARBWENZ,
                Blatteinstufung.besteAnsage(hand, Set.of(GameType.FARBWENZ)).orElseThrow().spielart());
    }

    @Test
    void theLeaderMayBidAWenzAndKlopfenWithLessSL2SL5() {
        List<Card> zweiUnter = karten("Gras-Unter, Herz-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Gras-10, Herz-Sau, Schellen-9");
        List<Card> einUnter = karten("Gras-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Gras-10, Schellen-Sau, Schellen-König, Herz-9");
        List<Card> vierKarten = karten("Gras-Unter, Herz-Sau, Gras-Sau, Eichel-7");

        assertTrue(Blatteinstufung.urteil(zweiUnter, GameType.WENZ, null, true).vertretbar(),
                "SL 5: zwei Unter ohne Eichel-Unter, am Ausspiel reichen drei Sauen");
        assertFalse(Blatteinstufung.urteil(zweiUnter, GameType.WENZ, null, false).vertretbar(),
                "SL 5: in der Mitte oder an Position 4 alle Sauen");
        assertTrue(Blatteinstufung.urteil(einUnter, GameType.WENZ, null, true).vertretbar(),
                "SL 5: an Position 1 ist der Unter beliebig");
        assertFalse(Blatteinstufung.urteil(einUnter, GameType.WENZ, null, false).vertretbar(),
                "SL 5: an 2 bis 4 sollte es der Eichel-Unter sein");
        assertTrue(Blatteinstufung.klopfen(vierKarten, true).klopft(), "SL 2: als Ausspieler ein Unter und zwei Sauen");
        assertFalse(Blatteinstufung.klopfen(vierKarten, false).klopft(), "SL 2: sonst Eichel-Unter und zwei Sauen");
        assertEquals(GameType.WENZ, Blatteinstufung.besteAnsage(zweiUnter, ALLE, true).orElseThrow().spielart());
        assertTrue(Blatteinstufung.besteAnsage(zweiUnter, ALLE, false).isEmpty());
    }

    @Test
    void aPassIsExplainedForEveryGameType() {
        List<Card> hans = karten("Eichel-Ober, Schellen-Ober, Eichel-10, Eichel-8, Gras-König, Gras-7, Schellen-8, Herz-7");

        assertTrue(Blatteinstufung.besteAnsage(hans, ALLE).isEmpty());
        List<Blatteinstufung.Urteil> gruende = Blatteinstufung.staerkstesJeSpielart(hans);
        assertEquals(List.of(GameType.FARBSOLO, GameType.WENZ, GameType.FARBWENZ, GameType.RUFSPIEL),
                gruende.stream().map(Blatteinstufung.Urteil::spielart).toList());
        assertEquals(Suit.EICHEL, gruende.get(0).farbe());
        assertTrue(gruende.stream().noneMatch(Blatteinstufung.Urteil::vertretbar));
        assertTrue(gruende.stream().allMatch(urteil -> urteil.text().startsWith("[")));
    }

    private static boolean klopft(String karten) {
        return Blatteinstufung.klopfen(karten(karten)).klopft();
    }

    private static Blatteinstufung.Urteil sauspiel(String karten) {
        return Blatteinstufung.urteil(karten(karten), GameType.RUFSPIEL, null);
    }

    private static boolean solo(String karten, Suit farbe) {
        return Blatteinstufung.vertretbar(karten(karten), GameType.FARBSOLO, farbe);
    }

    private static boolean wenz(String karten) {
        return Blatteinstufung.vertretbar(karten(karten), GameType.WENZ, null);
    }

    private static boolean farbwenz(String karten, Suit farbe) {
        return Blatteinstufung.vertretbar(karten(karten), GameType.FARBWENZ, farbe);
    }
}
