package schafkopf.state;

import org.junit.jupiter.api.Test;
import schafkopf.ai.SimpleBot;
import schafkopf.model.Card;
import schafkopf.model.Player;
import schafkopf.model.Rank;
import schafkopf.model.SoloContract;
import schafkopf.model.Suit;
import schafkopf.model.Trick;
import schafkopf.rules.RuleEngine;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Regelvertrag 19.12.2026: Gegenspieler sind mit 30 Augen schneiderfrei, die Spielerpartei erst mit 31. */
class SchneiderGrenzeTest {
    private final RuleEngine rules = new RuleEngine();

    private GameResult finish(List<Card> defenderCards) {
        List<Player> players = List.of(new Player("1", "P1"), new Player("2", "P2"),
                new Player("3", "P3"), new Player("4", "P4"));
        SchafkopfGame game = new SchafkopfGame(players, rules, new SimpleBot(rules));
        game.setLogger(message -> { });
        game.setupContract(new SoloContract(players.get(0), Suit.EICHEL));
        List<Card> callerCards = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                Card card = new Card(suit, rank);
                if (!defenderCards.contains(card)) {
                    callerCards.add(card);
                }
            }
        }
        int number = 1;
        for (Card card : callerCards) {
            addTrick(game, players.get(0), card, number++);
        }
        for (Card card : defenderCards) {
            addTrick(game, players.get(1), card, number++);
        }
        return game.finishGame();
    }

    private void addTrick(SchafkopfGame game, Player winner, Card card, int number) {
        Trick trick = new Trick(number, winner);
        trick.addCard(winner, card);
        rules.evaluateTrickWinner(trick, game.gameContract());
        winner.addWonTrick(trick);
        game.completedTricks().add(trick);
    }

    private List<Card> defenderWith(int points) {
        return switch (points) {
            case 29 -> List.of(new Card(Suit.EICHEL, Rank.SAU), new Card(Suit.GRAS, Rank.SAU),
                    new Card(Suit.SCHELLEN, Rank.KOENIG), new Card(Suit.HERZ, Rank.OBER));
            case 30 -> List.of(new Card(Suit.EICHEL, Rank.SAU), new Card(Suit.GRAS, Rank.SAU),
                    new Card(Suit.SCHELLEN, Rank.KOENIG), new Card(Suit.HERZ, Rank.KOENIG));
            case 31 -> List.of(new Card(Suit.EICHEL, Rank.SAU), new Card(Suit.GRAS, Rank.ZEHN),
                    new Card(Suit.SCHELLEN, Rank.ZEHN));
            default -> throw new IllegalArgumentException("nicht vorbereitet: " + points);
        };
    }

    @Test
    void spielerpartei90Zu30IstKeinSchneider() {
        GameResult result = finish(defenderWith(30));

        assertEquals(90, result.callerTeamAugen());
        assertTrue(result.callerTeamWon());
        assertFalse(result.isSchneider());
    }

    @Test
    void spielerpartei91Zu29IstSchneider() {
        GameResult result = finish(defenderWith(29));

        assertEquals(91, result.callerTeamAugen());
        assertTrue(result.callerTeamWon());
        assertTrue(result.isSchneider());
    }

    @Test
    void gegenspieler90Zu30IstSchneider() {
        GameResult result = finishWithCallerCards(defenderWith(30));

        assertEquals(30, result.callerTeamAugen());
        assertFalse(result.callerTeamWon());
        assertTrue(result.isSchneider());
    }

    @Test
    void gegenspieler89Zu31IstKeinSchneider() {
        GameResult result = finishWithCallerCards(defenderWith(31));

        assertEquals(31, result.callerTeamAugen());
        assertFalse(result.callerTeamWon());
        assertFalse(result.isSchneider());
    }

    /** Der Spieler bekommt genau diese Karten, die Gegenspieler den Rest. */
    private GameResult finishWithCallerCards(List<Card> callerCards) {
        List<Card> defenderCards = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                Card card = new Card(suit, rank);
                if (!callerCards.contains(card)) {
                    defenderCards.add(card);
                }
            }
        }
        return finish(defenderCards);
    }
}
