package schafkopf.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static schafkopf.TestKarten.karten;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import schafkopf.ai.policy.PolicyGenome;
import schafkopf.model.Card;
import schafkopf.model.Deck;
import schafkopf.model.GameType;
import schafkopf.model.Suit;

/** Final bot actions in the app session: Klopfen and both bidding rounds follow the Blatteinstufung. */
class BotAnsageTest {
    @Test
    void botWithHansHandFromNovember17SaysWeiter() {
        List<Card> hans = karten("Eichel-Ober, Schellen-Ober, Eichel-10, Eichel-8, Gras-König, Gras-7, Schellen-8, Herz-7");
        List<Card> rest = new Deck().cards().stream().filter(card -> !hans.contains(card)).toList();
        GameSession session = new GameSession(
                List.of(rest.subList(0, 8), hans, rest.subList(8, 16), rest.subList(16, 24)),
                PolicyGenome.baseline(), 0);

        assertEquals("Weiter", session.snapshot(Suit.EICHEL).seatCalls().get(1));
    }

    @Test
    void botKlopftWithThreeFehlSauenSL2() {
        GameSession session = new GameSession(List.of(
                karten("Eichel-Sau, Gras-Sau, Schellen-Sau, Eichel-9, Gras-7, Gras-8, Schellen-7, Schellen-8"),
                karten("Eichel-7, Eichel-8, Gras-9, Schellen-9, Eichel-10, Eichel-König, Gras-10, Gras-König"),
                karten("Schellen-10, Schellen-König, Herz-7, Herz-8, Herz-9, Herz-König, Schellen-Ober, Schellen-Unter"),
                karten("Eichel-Ober, Eichel-Unter, Gras-Ober, Gras-Unter, Herz-Ober, Herz-Unter, Herz-Sau, Herz-10")),
                PolicyGenome.baseline(), 3);

        assertEquals(2, session.stakeMultiplier());
    }

    @Test
    void botWithSixTrumpsWithoutRunningObersNeverEndsInASolo() {
        GameSession session = sixTrumpDeal();

        assertEquals(Arrays.asList("Dad", "Weiter", "Weiter", null), session.snapshot(Suit.EICHEL).seatCalls());
        GameSession.Snapshot afterBidding = session.pass(Suit.EICHEL);

        assertTrue(afterBidding.contractType() == null || afterBidding.contractType() == GameType.RUFSPIEL,
                "SL 7: sechs Trümpfe ohne laufende Ober sind kein Solo, gespielt wird " + afterBidding.contractName());
        assertTrue(afterBidding.contractName() == null || afterBidding.contractName().contains("Eichel-Sau"),
                "SL 3: bei gleich kurzen Farben wird die mit der höheren eigenen Karte gerufen");
    }

    @Test
    void everyBotCallIsReportedWithItsReasonAndNumbersAndSurvivesRestore() {
        GameSession session = sixTrumpDeal();
        session.pass(Suit.EICHEL);

        List<String> reports = session.bidReports();

        assertEquals(3, reports.size());
        String sepp = reports.get(0);
        assertTrue(sepp.startsWith("Sepp sagt Dad. Eichel-Sauspiel: [SL 3]"), sepp);
        assertTrue(sepp.contains("Sepp rechnet 60 Verteilungen durch (Einsatzfaktor 2)"), sepp);
        assertTrue(sepp.contains("Sauspiel auf die Eichel-Sau: Gewinn") && sepp.contains("95-%-Bereich")
                && sepp.contains("schlechtester Fall") && sepp.contains("Gegner Ø")
                && sepp.contains("Weiter: kein Spiel, 0 ct."), sepp);
        assertTrue(sepp.endsWith("Gewählt: Sauspiel auf die Eichel-Sau."), sepp);
        assertTrue(reports.get(1).startsWith("Hans sagt Weiter. Eichel-Solo: [SL 7]"), reports.get(1));
        assertEquals(reports, GameSession.restore(session.saveState(), PolicyGenome.baseline()).bidReports());
    }

    @Test
    void aBotThatSaysDadPlaysUnlessItIsOutbid() {
        int botsThatSaidDad = 0;
        for (long seed = 1; seed <= 40; seed++) {
            Deck deck = new Deck();
            deck.shuffle(new java.util.Random(seed));
            GameSession session = new GameSession(deck.deal4x8(), PolicyGenome.baseline(), (int) (seed % 4));
            if (session.snapshot(Suit.EICHEL).stage() != GameSession.Stage.BIDDING) {
                continue;
            }
            GameSession.Snapshot afterBidding = session.pass(Suit.EICHEL);
            if (afterBidding.seatCalls().subList(0, 3).contains("Dad")) {
                botsThatSaidDad++;
                assertFalse(afterBidding.awaitingNoGameChoice(), "Verteilung " + seed + ": " + session.bidReports());
                assertTrue(afterBidding.contractType() != null, "Verteilung " + seed);
            }
        }
        assertTrue(botsThatSaidDad >= 5, "Zu wenige Ansagen im Test: " + botsThatSaidDad);
    }

    /** Sepp holds six trumps without running Ober and klopft with four trumps; nobody else has a game. */
    private static GameSession sixTrumpDeal() {
        return new GameSession(List.of(
                karten("Herz-Ober, Schellen-Ober, Gras-Unter, Herz-10, Herz-König, Herz-8, Eichel-9, Gras-7"),
                karten("Eichel-Ober, Eichel-10, Eichel-8, Gras-König, Gras-9, Schellen-10, Schellen-8, Herz-7"),
                karten("Gras-Ober, Eichel-Unter, Eichel-König, Eichel-7, Gras-8, Schellen-König, Schellen-9, Herz-9"),
                karten("Eichel-Sau, Gras-Sau, Gras-10, Herz-Sau, Herz-Unter, Schellen-Sau, Schellen-Unter, Schellen-7")),
                PolicyGenome.baseline(), 0);
    }
}
