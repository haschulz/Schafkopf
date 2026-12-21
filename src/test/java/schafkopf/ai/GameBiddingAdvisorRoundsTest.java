package schafkopf.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static schafkopf.TestKarten.karten;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import schafkopf.ai.policy.ContractValueModel;
import schafkopf.ai.policy.PolicyGenome;
import schafkopf.config.SchafkopfConfig;
import schafkopf.model.GameType;
import schafkopf.model.Player;
import schafkopf.model.SoloContract;
import schafkopf.model.Suit;
import schafkopf.rules.RuleEngine;

/** The two bidding rounds of the bots as the app calls them. */
class GameBiddingAdvisorRoundsTest {
    private static final Set<GameType> TYPES = Set.of(
            GameType.RUFSPIEL, GameType.FARBWENZ, GameType.WENZ, GameType.FARBSOLO);
    private static final String SAUSPIEL = "Gras-Ober, Eichel-Unter, Herz-Sau, Herz-9, Herz-7, Eichel-König, Eichel-8, Schellen-9";
    private static final String SOLO = "Eichel-Ober, Gras-Ober, Herz-Ober, Eichel-Unter, Herz-Sau, Herz-10, Herz-9, Eichel-Sau";

    private final GameBiddingAdvisor advisor = new GameBiddingAdvisor(
            new RuleEngine(), PolicyGenome.baseline(), ignored -> { }, ContractValueModel.empty());

    @Test
    void afterAnEarlierDadASauspielNoLongerCounts() {
        Player bot = bot(SAUSPIEL);

        assertEquals(GameType.RUFSPIEL,
                advisor.firstRound(bot, TYPES, information(bot, 3), false).contract().gameType());
        assertNull(advisor.firstRound(bot, TYPES, information(bot, 3), true),
                "spielansage.md, Ablauf 2: nach einem Dad ist das Sauspiel nicht mehr wählbar");
        assertNotNull(advisor.firstRound(bot(SOLO), TYPES, information(bot(SOLO), 3), true));
    }

    @Test
    void theSuitOfTheStandingBidIsNotUsed() {
        Player bot = bot(SOLO);
        Player other = new Player("4", "D");

        var overHerz = advisor.secondRound(bot, TYPES, information(bot, 3), new SoloContract(other, Suit.HERZ, true));
        var numbersOverHerz = advisor.lastAnalysis();
        var overEichel = advisor.secondRound(bot, TYPES, information(bot, 3), new SoloContract(other, Suit.EICHEL, true));

        assertNull(overHerz, "Ein Solo-Tout lässt sich mit keinem Bot-Spiel überbieten");
        assertNull(overEichel);
        assertNull(numbersOverHerz);
        var overSauspielInEichel = advisor.secondRound(bot, TYPES, information(bot, 3),
                new schafkopf.model.RufspielContract(other, Suit.EICHEL));
        var eichelNumbers = advisor.lastAnalysis().alternatives();
        var overSauspielInGras = advisor.secondRound(bot, TYPES, information(bot, 3),
                new schafkopf.model.RufspielContract(other, Suit.GRAS));
        assertEquals(eichelNumbers, advisor.lastAnalysis().alternatives());
        assertEquals(overSauspielInEichel.contract().displayName(), overSauspielInGras.contract().displayName());
    }

    @Test
    void aToutNeedsAClearAdvantageOverTheGameWithoutTout() {
        Player bot = bot(SOLO);

        var choice = advisor.firstRound(bot, TYPES, information(bot, 0), false);

        var numbers = advisor.lastAnalysis().alternatives();
        assertEquals(GameType.FARBSOLO, choice.contract().gameType());
        assertFalse(choice.contract().isTout(), "Nutzer 21.12.2026: Tout nur bei klarem Vorteil");
        assertTrue(numbers.get("FARBSOLO:HERZ:TOUT").expectedReturnCents()
                > numbers.get("FARBSOLO:HERZ").expectedReturnCents(),
                "Der Tout hat hier die höhere mittlere Auszahlung, aber nicht außerhalb der Rechenunsicherheit");
        assertEquals("FARBSOLO:HERZ", advisor.lastAnalysis().selectedAction());
    }

    @Test
    void aClearToutIsAnnounced() {
        Player bot = bot("Eichel-Unter, Gras-Unter, Herz-Unter, Eichel-Sau, Eichel-10, Gras-Sau, Schellen-Sau, Schellen-10");

        var choice = advisor.firstRound(bot, TYPES, information(bot, 0), false);

        assertEquals(GameType.WENZ, choice.contract().gameType());
        assertTrue(choice.contract().isTout(), advisor.lastAnalysis().bidText());
    }

    private static Player bot(String hand) {
        Player bot = new Player("1", "A");
        bot.setHand(karten(hand));
        return bot;
    }

    private static DecisionInformation information(Player bot, int vorhandSeat) {
        return new DecisionInformation(List.of("A", "B", "C", "D"), 0, bot.hand(), List.of(), null,
                vorhandSeat, SchafkopfConfig.defaults(), 1);
    }
}
