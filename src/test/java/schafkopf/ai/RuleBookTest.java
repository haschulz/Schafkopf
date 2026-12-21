package schafkopf.ai;

import org.junit.jupiter.api.Test;
import schafkopf.ai.policy.PolicyGenome;
import schafkopf.config.SchafkopfConfig;
import schafkopf.model.Card;
import schafkopf.model.Player;
import schafkopf.model.Rank;
import schafkopf.model.RufspielContract;
import schafkopf.model.SoloContract;
import schafkopf.model.Suit;
import schafkopf.model.Trick;
import schafkopf.model.WenzContract;
import schafkopf.rules.MoveExplanation;
import schafkopf.rules.RuleEngine;
import schafkopf.state.Phase;
import schafkopf.state.SchafkopfGame;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleBookTest {
    private final RuleEngine rules = new RuleEngine();

    private static List<Player> table() {
        return List.of(new Player("1", "Sepp"), new Player("2", "Hans"),
                new Player("3", "Franz"), new Player("4", "Du"));
    }

    private static RuleBook<Player> book(Player player, Card first, Card second) {
        return new RuleBook<>("TEST", List.of(
                new RuleBook.Rule<>("T1", "erste", ignored -> Optional.of(
                        new MoveExplanation(player, first, "", "erste Regel", true))),
                new RuleBook.Rule<>("T2", "zweite", ignored -> Optional.of(
                        new MoveExplanation(player, second, "", "zweite Regel", true)))));
    }

    @Test
    void firstEnabledRuleDecidesAndNamesItselfInTheExplanation() {
        Player player = table().get(0);
        Card eichel7 = new Card(Suit.EICHEL, Rank.SIEBEN);
        Card gras7 = new Card(Suit.GRAS, Rank.SIEBEN);
        RuleBook<Player> book = book(player, eichel7, gras7);

        MoveExplanation standard = book.decide(player, RuleSettings.STANDARD);
        MoveExplanation withoutFirst = book.decide(player, RuleSettings.STANDARD.without("T1"));
        MoveExplanation reordered = book.decide(player,
                RuleSettings.STANDARD.withOrder("TEST", List.of("T2", "T1")));

        assertEquals(eichel7, standard.card());
        assertTrue(standard.tacticalReasoning().startsWith("[T1] "));
        assertEquals(gras7, withoutFirst.card());
        assertTrue(withoutFirst.tacticalReasoning().startsWith("[T2] "));
        assertEquals(gras7, reordered.card());
    }

    @Test
    void unknownRuleInCustomOrderIsRejectedAndNoProposalIsAnError() {
        Player player = table().get(0);
        RuleBook<Player> book = book(player, new Card(Suit.EICHEL, Rank.SIEBEN), new Card(Suit.GRAS, Rank.SIEBEN));

        RuleSettings unknownOrder = RuleSettings.STANDARD.withOrder("TEST", List.of("X9"));
        RuleSettings allOff = RuleSettings.STANDARD.without("T1", "T2");
        List<RuleBook.Rule<Player>> duplicates = List.of(
                new RuleBook.Rule<>("T1", "a", ignored -> Optional.empty()),
                new RuleBook.Rule<>("T1", "b", ignored -> Optional.empty()));

        assertThrows(IllegalArgumentException.class, () -> book.decide(player, unknownOrder));
        assertThrows(IllegalStateException.class, () -> book.decide(player, allOff));
        assertThrows(IllegalArgumentException.class, () -> new RuleBook<>("DOPPELT", duplicates));
    }

    @Test
    void everyBotCardDecisionNamesItsRule() {
        for (long seed = 1; seed <= 12; seed++) {
            for (int variant = 0; variant < 4; variant++) {
                List<Player> players = table();
                SchafkopfGame game = new SchafkopfGame(players, rules,
                        new SimpleBot(rules, true, PolicyGenome.baseline()), SchafkopfConfig.defaults());
                game.setLogger(null);
                game.dealRandom(seed);
                Player caller = players.get((int) (seed % 4));
                switch (variant) {
                    case 0 -> game.autoDetermineRufspiel();
                    case 1 -> game.setupContract(new SoloContract(caller, Suit.values()[(int) (seed % 4)]));
                    case 2 -> game.setupContract(new WenzContract(caller));
                    default -> game.setupContract(new WenzContract(caller, Suit.values()[(int) (seed % 4)]));
                }
                while (game.phase() == Phase.TRICK_PLAY) {
                    String reasoning = game.playBotTurn().tacticalReasoning();
                    assertTrue(reasoning.matches("(?s)\\[[A-Za-z0-9.]+\\] .*"),
                            "Begründung ohne Regelkennung: " + reasoning);
                }
            }
        }
    }

    @Test
    void callerKeepsTheCalledSuitOutOfHisLeadButTheRulesAllowIt() {
        List<Player> players = table();
        Player caller = players.get(0);
        caller.setHand(List.of(new Card(Suit.EICHEL, Rank.NEUN), new Card(Suit.EICHEL, Rank.SIEBEN),
                new Card(Suit.GRAS, Rank.NEUN), new Card(Suit.GRAS, Rank.SIEBEN), new Card(Suit.SCHELLEN, Rank.ACHT)));
        RufspielContract contract = new RufspielContract(caller, Suit.EICHEL);
        List<Card> legal = rules.getLegalMoves(caller, new Trick(1, caller), contract, false, 1);
        GameMemory memory = new GameMemory(players, rules, contract);

        MoveExplanation standard = new RufspielLeadStrategy(rules, true)
                .chooseLeadMove(caller, legal, contract, null, false, "", memory);
        MoveExplanation withoutRs5 = new RufspielLeadStrategy(rules, true, RuleSettings.STANDARD.without("RS5"))
                .chooseLeadMove(caller, legal, contract, null, false, "", memory);

        assertTrue(legal.contains(new Card(Suit.EICHEL, Rank.NEUN)));
        assertNotEquals(Suit.EICHEL, standard.card().suit());
        assertTrue(standard.tacticalReasoning().contains("RS5"));
        assertEquals(Suit.EICHEL, withoutRs5.card().suit());
    }

    @Test
    void callerWithThreeCardsOfTheCalledSuitMayStillLeadIt() {
        List<Player> players = table();
        Player caller = players.get(0);
        caller.setHand(List.of(new Card(Suit.EICHEL, Rank.NEUN), new Card(Suit.EICHEL, Rank.SIEBEN),
                new Card(Suit.EICHEL, Rank.ACHT), new Card(Suit.GRAS, Rank.SIEBEN)));
        RufspielContract contract = new RufspielContract(caller, Suit.EICHEL);
        List<Card> legal = rules.getLegalMoves(caller, new Trick(1, caller), contract, false, 1);

        MoveExplanation move = new RufspielLeadStrategy(rules, true).chooseLeadMove(
                caller, legal, contract, null, false, "", new GameMemory(players, rules, contract));

        assertEquals(Suit.EICHEL, move.card().suit());
        assertTrue(!move.tacticalReasoning().contains("RS5"));
    }

    @Test
    void wenzSoloistLeadsTheTenOnlyWhenNoOpponentHasTrumpLeft() {
        List<Player> players = table();
        Player caller = players.get(0);
        WenzContract contract = new WenzContract(caller);
        Card zehn = new Card(Suit.HERZ, Rank.ZEHN);
        caller.setHand(List.of(new Card(Suit.GRAS, Rank.UNTER), zehn, new Card(Suit.HERZ, Rank.KOENIG),
                new Card(Suit.EICHEL, Rank.SAU)));
        GameMemory memory = new GameMemory(players, rules, contract);
        SimpleBot bot = new SimpleBot(rules, true, PolicyGenome.baseline());

        MoveExplanation outstanding = bot.chooseMove(caller, new Trick(1, caller), contract, List.of(caller), 1,
                null, memory, players.subList(1, 4));
        assertTrue(outstanding.tacticalReasoning().startsWith("[AW1]"));

        Trick played = new Trick(1, players.get(1));
        for (Card unter : List.of(new Card(Suit.EICHEL, Rank.UNTER), new Card(Suit.HERZ, Rank.UNTER),
                new Card(Suit.SCHELLEN, Rank.UNTER))) {
            memory.recordCardPlayed(players.get(1), unter, played, contract);
        }
        MoveExplanation free = bot.chooseMove(caller, new Trick(2, caller), contract, List.of(caller), 2,
                null, memory, players.subList(1, 4));

        assertEquals(zehn, free.card());
        assertTrue(free.tacticalReasoning().startsWith("[AW3]"));
        assertTrue(bot.withRules(RuleSettings.STANDARD.without("AW3")).chooseMove(caller, new Trick(2, caller),
                contract, List.of(caller), 2, null, memory, players.subList(1, 4))
                .tacticalReasoning().startsWith("[AW1]"));
    }

    @Test
    void soloistUsesTheSmallestUnterOnlyBeforeTheLastPosition() {
        List<Player> players = table();
        Player caller = players.get(0);
        SoloContract contract = new SoloContract(caller, Suit.HERZ);
        caller.setHand(List.of(new Card(Suit.GRAS, Rank.UNTER), new Card(Suit.SCHELLEN, Rank.UNTER),
                new Card(Suit.HERZ, Rank.SIEBEN), new Card(Suit.EICHEL, Rank.SAU)));
        SimpleBot bot = new SimpleBot(rules, true, PolicyGenome.baseline());

        Trick middle = new Trick(1, players.get(3));
        middle.addCard(players.get(3), new Card(Suit.GRAS, Rank.SAU));
        MoveExplanation inMiddle = bot.chooseMove(caller, middle, contract, List.of(caller), 1, null,
                new GameMemory(players, rules, contract), List.of(players.get(1), players.get(2)));

        Trick last = new Trick(1, players.get(1));
        last.addCard(players.get(1), new Card(Suit.GRAS, Rank.SAU));
        last.addCard(players.get(2), new Card(Suit.GRAS, Rank.SIEBEN));
        last.addCard(players.get(3), new Card(Suit.GRAS, Rank.NEUN));
        MoveExplanation inLast = bot.chooseMove(caller, last, contract, List.of(caller), 1, null,
                new GameMemory(players, rules, contract), List.of());

        assertEquals(new Card(Suit.SCHELLEN, Rank.UNTER), inMiddle.card());
        assertTrue(inMiddle.tacticalReasoning().startsWith("[AS4]"));
        assertEquals(new Card(Suit.HERZ, Rank.SIEBEN), inLast.card());
        assertTrue(inLast.tacticalReasoning().startsWith("[B5.Stechen]"));
    }

    @Test
    void soloistUsesTheUnterOnlyForTheFirstFreeSuit() {
        List<Player> players = table();
        Player caller = players.get(0);
        SoloContract contract = new SoloContract(caller, Suit.HERZ);
        caller.setHand(List.of(new Card(Suit.GRAS, Rank.UNTER), new Card(Suit.SCHELLEN, Rank.UNTER),
                new Card(Suit.HERZ, Rank.SIEBEN), new Card(Suit.HERZ, Rank.SAU)));
        GameMemory memory = new GameMemory(players, rules, contract);
        Trick earlier = new Trick(1, players.get(3));
        earlier.addCard(players.get(3), new Card(Suit.SCHELLEN, Rank.NEUN));
        memory.recordCardPlayed(caller, new Card(Suit.HERZ, Rank.ACHT), earlier, contract);

        Trick second = new Trick(2, players.get(3));
        second.addCard(players.get(3), new Card(Suit.GRAS, Rank.SAU));
        MoveExplanation later = new SimpleBot(rules, true, PolicyGenome.baseline()).chooseMove(caller, second,
                contract, List.of(caller), 2, null, memory, List.of(players.get(1), players.get(2)));

        assertFalse(later.tacticalReasoning().startsWith("[AS4]"),
                "AS4 gilt nur für die erste freie Farbe (Nutzer 21.12.2026): " + later.tacticalReasoning());
    }

    @Test
    void wenzSoloistFollowsADuckedTenWithTheKingAtOnce() {
        List<Player> players = table();
        Player caller = players.get(0);
        WenzContract contract = new WenzContract(caller);
        Card koenig = new Card(Suit.HERZ, Rank.KOENIG);
        caller.setHand(List.of(new Card(Suit.GRAS, Rank.UNTER), koenig, new Card(Suit.EICHEL, Rank.SAU)));
        GameMemory memory = new GameMemory(players, rules, contract);
        Trick unter = new Trick(1, players.get(1));
        for (Card card : List.of(new Card(Suit.EICHEL, Rank.UNTER), new Card(Suit.HERZ, Rank.UNTER),
                new Card(Suit.SCHELLEN, Rank.UNTER))) {
            memory.recordCardPlayed(players.get(1), card, unter, contract);
        }
        Trick ducked = new Trick(2, caller);
        ducked.addCard(caller, new Card(Suit.HERZ, Rank.ZEHN));
        memory.recordCardPlayed(caller, new Card(Suit.HERZ, Rank.ZEHN), new Trick(2, caller), contract);
        caller.addWonTrick(ducked);

        MoveExplanation next = new SimpleBot(rules, true, PolicyGenome.baseline()).chooseMove(caller,
                new Trick(3, caller), contract, List.of(caller), 3, null, memory, players.subList(1, 4));

        assertEquals(koenig, next.card(), "DI 4.16: " + next.tacticalReasoning());
        assertTrue(next.tacticalReasoning().startsWith("[AW3]"));
    }

    @Test
    void wenzSoloistResolvesTheTenKingSuitWithTheMostLowCardsStillOut() {
        List<Player> players = table();
        Player caller = players.get(0);
        WenzContract contract = new WenzContract(caller);
        caller.setHand(List.of(new Card(Suit.GRAS, Rank.UNTER), new Card(Suit.EICHEL, Rank.ZEHN),
                new Card(Suit.EICHEL, Rank.KOENIG), new Card(Suit.HERZ, Rank.ZEHN),
                new Card(Suit.HERZ, Rank.KOENIG)));
        GameMemory memory = new GameMemory(players, rules, contract);
        Trick played = new Trick(1, players.get(1));
        for (Card card : List.of(new Card(Suit.EICHEL, Rank.UNTER), new Card(Suit.HERZ, Rank.UNTER),
                new Card(Suit.SCHELLEN, Rank.UNTER), new Card(Suit.EICHEL, Rank.NEUN),
                new Card(Suit.EICHEL, Rank.ACHT))) {
            memory.recordCardPlayed(players.get(1), card, played, contract);
        }

        MoveExplanation lead = new SimpleBot(rules, true, PolicyGenome.baseline()).chooseMove(caller,
                new Trick(2, caller), contract, List.of(caller), 2, null, memory, players.subList(1, 4));

        assertEquals(new Card(Suit.HERZ, Rank.ZEHN), lead.card(),
                "AW3, Nutzer 21.12.2026: Herz hat noch drei Luschen im Spiel, Eichel nur eine");
    }
}
