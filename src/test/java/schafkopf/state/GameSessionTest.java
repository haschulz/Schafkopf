package schafkopf.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import schafkopf.model.Card;
import schafkopf.model.BettingState;
import schafkopf.model.Deck;
import schafkopf.model.GameType;
import schafkopf.model.Suit;
import schafkopf.ai.policy.PolicyGenome;

class GameSessionTest {
    @Test
    void botsBidAndHumanCanCompleteAWholeGameWithoutSeeingTheirHands() {
        Deck deck = new Deck();
        deck.shuffle(new Random(19003L));
        deck.cut(11);
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome());

        GameSession.Snapshot bidding = session.snapshot(Suit.EICHEL);
        assertEquals(GameSession.Stage.BIDDING, bidding.stage());
        assertEquals(GameSession.BiddingPhase.INTENT, bidding.biddingPhase());
        assertNull(bidding.contractName());
        assertTrue(bidding.seatCalls().stream().filter(java.util.Objects::nonNull)
            .allMatch(call -> List.of("Dad", "Auch", "Weiter").contains(call)));
        assertEquals(8, bidding.hand().size());
        assertEquals(List.of(8, 8, 8, 8), bidding.seats().stream()
                .map(GameSession.SeatSnapshot::cardsRemaining).toList());
        assertEquals(0, bidding.seats().stream().mapToInt(GameSession.SeatSnapshot::eyes).sum());
        assertTrue(bidding.bidOptions().isEmpty());
        GameSession.Snapshot contractChoice = session.submitHumanIntent(
                bidding.humanCanSayAuch() ? "Auch" : "Dad", Suit.EICHEL);
        assertEquals(GameSession.BiddingPhase.CONTRACT, contractChoice.biddingPhase());
        assertTrue(contractChoice.humanContractPending());
        GameSession.BidOption bid = contractChoice.bidOptions().stream()
                .filter(GameSession.BidOption::enabled)
                .filter(GameSession.BidOption::implemented)
                .findFirst()
                .orElseThrow();
        GameSession.Snapshot state = continueBettingWindows(session, session.announce(bid.id(), Suit.EICHEL));
        assertTrue(state.seatCalls().stream().filter(java.util.Objects::nonNull)
            .allMatch(call -> List.of("Dad", "Auch", "Weiter").contains(call)));

        int humanTurns = 0;
        boolean replayAvailable = false;
        while (state.stage() == GameSession.Stage.TRICK_PLAY) {
            if (state.bettingWindowOpen()) {
                state = session.continueAfterBettingWindow(Suit.EICHEL);
                continue;
            }
            assertTrue(state.yourTurn());
            assertFalse(state.legalCards().isEmpty());
            Card chosen = state.legalCards().get(0);
            state = session.playHumanCard(chosen, Suit.EICHEL);
            humanTurns++;
            if (state.lastCompletedTrick() != null) {
                assertEquals(4, state.lastCompletedTrick().cards().size());
                assertEquals(state.lastCompletedTrick().cards().stream()
                                .mapToInt(tableCard -> tableCard.card().points()).sum(),
                        state.lastCompletedTrick().points());
                replayAvailable = true;
            }
        }

        assertEquals(GameSession.Stage.FINISHED, state.stage());
        assertEquals(8, humanTurns);
        assertEquals(0, state.seats().stream().mapToInt(GameSession.SeatSnapshot::cardsRemaining).sum());
        assertEquals(120, state.seats().stream().mapToInt(GameSession.SeatSnapshot::eyes).sum());
        assertTrue(replayAvailable);
        assertNotNull(state.lastCompletedTrick());
        assertNotNull(state.resultSummary());
        int callerSeat = session.finishedGame().gameContract().caller().id().equals("1") ? 0
            : session.finishedGame().gameContract().caller().id().equals("2") ? 1
            : session.finishedGame().gameContract().caller().id().equals("3") ? 2 : 3;
        assertEquals(callerSeat, state.contractCallerSeat());
        GameSession.Outcome outcome = session.outcome();
        assertEquals(120, outcome.seatOutcomes().stream().mapToInt(GameSession.SeatOutcome::eyes).sum());
        for (int seat = 0; seat < 4; seat++) {
            var player = session.finishedGame().players().get(seat);
            assertEquals(player.totalAugen(), outcome.seatOutcomes().get(seat).eyes());
            boolean callerSide = session.finishedGame().result().callerTeam().contains(player);
            assertEquals(callerSide == session.finishedGame().result().callerTeamWon(),
                outcome.seatOutcomes().get(seat).won());
        }
    }

    @Test
    void oneWenzToutCardAdvancesBotsOnlyToTheNextHumanTurn() {
        Deck deck = new Deck();
        deck.shuffle(new Random(1L));
        deck.cut(6);
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome());

        GameSession.Snapshot state = announceHumanContract(session, "WENZ_TOUT", Suit.EICHEL);
        state = continueBettingWindows(session, state);
        assertEquals(GameSession.Stage.TRICK_PLAY, state.stage());
        assertTrue(state.yourTurn());
        assertEquals(1, state.trickNumber());

        state = session.playHumanCard(state.legalCards().get(0), Suit.EICHEL);
        state = continueBettingWindows(session, state);

        assertEquals(GameSession.Stage.TRICK_PLAY, state.stage());
        assertTrue(state.yourTurn());
        assertTrue(state.trickNumber() <= 2);
        assertEquals(7, state.hand().size());
    }

        @Test
        void botIntentCallDoesNotCommitOrRevealTheContract() {
        List<Card> strongWenzHand = List.of(
            new Card(Suit.EICHEL, schafkopf.model.Rank.UNTER),
            new Card(Suit.GRAS, schafkopf.model.Rank.UNTER),
            new Card(Suit.HERZ, schafkopf.model.Rank.UNTER),
            new Card(Suit.SCHELLEN, schafkopf.model.Rank.UNTER),
            new Card(Suit.EICHEL, schafkopf.model.Rank.SAU),
            new Card(Suit.GRAS, schafkopf.model.Rank.SAU),
            new Card(Suit.SCHELLEN, schafkopf.model.Rank.SAU),
            new Card(Suit.EICHEL, schafkopf.model.Rank.SIEBEN));
        List<Card> remaining = new Deck().cards().stream()
            .filter(card -> !strongWenzHand.contains(card)).toList();
        List<List<Card>> hands = List.of(
            remaining.subList(0, 8), remaining.subList(8, 16), strongWenzHand, remaining.subList(16, 24));
        PolicyGenome wenzGenome = PolicyGenome.baseline()
            .withWeight("bid.FARBSOLO.threshold", 100.0)
            .withWeight("bid.FARBWENZ.threshold", 100.0)
            .withWeight("bid.WENZ.threshold", 0.0)
            .withWeight("bid.WENZ.topTrumps", 3.0)
            .withWeight("bid.BETTEL.threshold", 100.0);
        GameSession session = new GameSession(hands, wenzGenome, 2);

        GameSession.Snapshot snapshot = session.snapshot(Suit.EICHEL);

        assertEquals(GameSession.BiddingPhase.INTENT, snapshot.biddingPhase());
        assertEquals("Dad", snapshot.seatCalls().get(2));
        assertNull(snapshot.contractName());
        assertEquals(List.of("Dad"), snapshot.bidMessages().stream().map(GameSession.BidMessage::text).toList());

        GameSession.Snapshot contractPhase = session.submitHumanIntent("Auch", Suit.EICHEL);

        assertEquals(GameSession.BiddingPhase.CONTRACT, contractPhase.biddingPhase());
        assertTrue(contractPhase.humanContractPending());
        assertEquals(GameType.FARBWENZ, contractPhase.contractType());
        List<GameSession.BidMessage> intentMessages = contractPhase.bidMessages().subList(0, 4);
        assertEquals(List.of(2, 3, 0, 1), intentMessages.stream().map(GameSession.BidMessage::seat).toList());
        assertEquals(List.of(2, 3, 0, 1).stream().map(seat -> contractPhase.seatCalls().get(seat)).toList(),
            intentMessages.stream().map(GameSession.BidMessage::text).toList());
        assertTrue(contractPhase.bidMessages().subList(4, contractPhase.bidMessages().size()).stream()
            .anyMatch(message -> !List.of("Dad", "Auch", "Weiter").contains(message.text())));
        assertTrue(contractPhase.bidOptions().stream()
            .filter(GameSession.BidOption::enabled)
            .noneMatch(option -> option.id().startsWith("SAUSPIEL_")
                || option.id().matches("FARBWENZ_(EICHEL|GRAS|HERZ|SCHELLEN)")));
        assertTrue(contractPhase.bidOptions().stream()
            .anyMatch(option -> option.id().equals("WENZ") && option.enabled()));
        assertTrue(contractPhase.bidOptions().stream()
            .anyMatch(option -> option.id().equals("WENZ_TOUT") && option.enabled()));
        assertTrue(contractPhase.bidOptions().stream()
            .anyMatch(option -> option.id().startsWith("SOLO_") && option.enabled()));

        int firstContractResponse = contractPhase.bidMessages().size();
        GameSession.Snapshot wenzRaised = session.announce("WENZ", Suit.EICHEL);
        assertTrue(wenzRaised.bidMessages().get(firstContractResponse).text().contains("Wenz"));
        assertTrue(wenzRaised.bidMessages().subList(firstContractResponse + 1, wenzRaised.bidMessages().size())
            .stream().noneMatch(message -> message.text().contains("Sauspiel")
                || message.text().contains("Farbwenz")
                || message.text().equals("Wenz!")));
        }

    @Test
    void botAutomaticallyAnnouncesSieAndWinsWithoutPlayingCards() {
        List<Card> sieCards = java.util.Arrays.stream(Suit.values())
                .flatMap(suit -> java.util.stream.Stream.of(
                        new Card(suit, schafkopf.model.Rank.OBER),
                        new Card(suit, schafkopf.model.Rank.UNTER)))
                .toList();
        List<Card> remaining = new Deck().cards().stream().filter(card -> !sieCards.contains(card)).toList();
        List<List<Card>> hands = List.of(
                remaining.subList(0, 8), remaining.subList(8, 16), sieCards, remaining.subList(16, 24));
        GameSession session = new GameSession(hands, quietBiddingGenome(), 0);

        assertEquals("Dad", session.snapshot(Suit.EICHEL).seatCalls().get(2));
        GameSession.Snapshot result = session.pass(Suit.EICHEL);

        assertEquals(GameSession.Stage.FINISHED, result.stage());
        assertEquals(GameType.SIE, result.contractType());
        assertTrue(result.bidMessages().stream().anyMatch(message -> message.text().equals("Sie!")));
        assertTrue(session.finishedGame().completedTricks().isEmpty());
        assertTrue(session.finishedGame().result().callerTeamWon());
        int perOpponent = 520 * session.stakeMultiplier();
        assertEquals(List.of(-perOpponent, -perOpponent, 3 * perOpponent, -perOpponent),
            session.outcome().seatPoints());
        assertEquals(0, result.seats().stream().mapToInt(GameSession.SeatSnapshot::eyes).sum());
        assertEquals(List.of(8, 8, 8, 8), result.seats().stream()
            .map(GameSession.SeatSnapshot::cardsRemaining).toList());
        GameSession restored = GameSession.restore(session.saveState(), quietBiddingGenome());
        assertEquals(GameSession.Stage.FINISHED, restored.snapshot(Suit.EICHEL).stage());
        assertEquals(session.outcome().seatPoints(), restored.outcome().seatPoints());
        assertEquals(result.bidMessages(), restored.snapshot(Suit.EICHEL).bidMessages());
        assertTrue(restored.finishedGame().completedTricks().isEmpty());
    }

        @Test
        void humanSieIsAutomaticAndIncludesStockAndKlopfen() {
        List<Card> sieCards = java.util.Arrays.stream(Suit.values())
            .flatMap(suit -> java.util.stream.Stream.of(
                new Card(suit, schafkopf.model.Rank.OBER),
                new Card(suit, schafkopf.model.Rank.UNTER)))
            .toList();
        List<Card> remaining = new Deck().cards().stream().filter(card -> !sieCards.contains(card)).toList();
        List<List<Card>> hands = List.of(
            remaining.subList(0, 8), remaining.subList(8, 16), remaining.subList(16, 24), sieCards);
        GameSession session = new GameSession(hands, quietBiddingGenome(), 3, true, 2);

        GameSession.Snapshot snapshot = session.snapshot(Suit.EICHEL);
        assertEquals(GameSession.Stage.FINISHED, snapshot.stage());
        assertEquals("Dad", snapshot.seatCalls().get(3));
        assertTrue(snapshot.bidMessages().stream().anyMatch(message -> message.seat() == 3
            && message.text().equals("Sie!")));
        assertTrue(snapshot.completedTricks().isEmpty());
        int perOpponent = 520 * session.stakeMultiplier();
        assertEquals(List.of(-perOpponent, -perOpponent, -perOpponent, 3 * perOpponent),
            session.outcome().seatPoints());
        var payment = new schafkopf.economy.Tariff().calculatePayment(session.finishedGame());
        assertEquals(8, payment.laufendeCount());
        assertEquals(0, payment.schneiderCents());
        assertEquals(0, payment.schwarzCents());
        assertEquals(perOpponent, payment.totalCentsPerPlayer());
        assertEquals(session.outcome().seatPoints(),
            GameSession.restore(session.saveState(), quietBiddingGenome()).outcome().seatPoints());
        }

        @Test
        void sieBotOverbidsHumanSoloToutAfterBothIntentCalls() {
        List<Card> sieCards = java.util.Arrays.stream(Suit.values())
            .flatMap(suit -> java.util.stream.Stream.of(
                new Card(suit, schafkopf.model.Rank.OBER),
                new Card(suit, schafkopf.model.Rank.UNTER)))
            .toList();
        List<Card> remaining = new Deck().cards().stream().filter(card -> !sieCards.contains(card)).toList();
        GameSession session = new GameSession(List.of(sieCards, remaining.subList(0, 8),
            remaining.subList(8, 16), remaining.subList(16, 24)), quietBiddingGenome(), 3);

        GameSession.Snapshot choice = session.submitHumanIntent("Dad", Suit.EICHEL);
        assertTrue(choice.humanContractPending());
        assertEquals("Auch", choice.seatCalls().get(0));
        assertNull(choice.contractName());
        GameSession restored = GameSession.restore(session.saveState(), quietBiddingGenome());
        GameSession.Snapshot finished = restored.announce("SOLO_TOUT_EICHEL", Suit.EICHEL);
        assertEquals(GameSession.Stage.FINISHED, finished.stage());
        assertEquals(GameType.SIE, finished.contractType());
        assertEquals(List.of("Ich probiere Solo-Tout.", "Sie!"), finished.bidMessages().subList(4, 6).stream()
            .map(GameSession.BidMessage::text).toList());
        assertTrue(finished.completedTricks().isEmpty());
        }

    @Test
    void offersOnlyApprovedGameTypesAndToutVariants() {
        Deck deck = new Deck();
        deck.shuffle(new Random(19004L));
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome());

        GameSession.Snapshot intent = session.snapshot(Suit.EICHEL);
        assertTrue(intent.bidOptions().isEmpty());
        GameSession.Snapshot contractPhase = session.submitHumanIntent("Dad", Suit.EICHEL);

        List<GameSession.BidOption> options = contractPhase.bidOptions();
        List<String> optionIds = options.stream().filter(GameSession.BidOption::implemented)
                .map(GameSession.BidOption::id)
                .toList();

        assertTrue(optionIds.containsAll(List.of(
                "SOLO_TOUT_EICHEL", "WENZ_TOUT", "SOLO_EICHEL", "WENZ",
                "FARBWENZ_EICHEL", "FARBWENZ_TOUT_EICHEL")));
        assertTrue(optionIds.stream().allMatch(optionId -> optionId.matches(
                "(SOLO_TOUT_(EICHEL|GRAS|HERZ|SCHELLEN)|WENZ_TOUT|SOLO_(EICHEL|GRAS|HERZ|SCHELLEN)|WENZ|"
                        + "FARBWENZ_(EICHEL|GRAS|HERZ|SCHELLEN)|FARBWENZ_TOUT_(EICHEL|GRAS|HERZ|SCHELLEN)|"
                        + "SAUSPIEL(_(EICHEL|GRAS|HERZ|SCHELLEN))?)")));
        assertEquals(List.of("GEIER", "BETTEL", "RAMSCH", "KREUZBOCK"), options.stream()
            .filter(option -> !option.implemented()).map(GameSession.BidOption::id).toList());
        assertTrue(options.stream().filter(option -> !option.implemented()).allMatch(GameSession.BidOption::enabled));
        assertThrows(IllegalArgumentException.class, () -> session.announce("GEIER", Suit.EICHEL));
        assertEquals(GameSession.Stage.BIDDING, session.snapshot(Suit.EICHEL).stage());
    }

        @Test
        void selectingHerzSoloCreatesFarbsoloWithHerzTrump() {
        Deck deck = new Deck();
        deck.shuffle(new Random(19010L));
        PolicyGenome quietGenome = quietBiddingGenome();
        GameSession session = new GameSession(deck.deal4x8(), quietGenome, 3);

        GameSession.Snapshot contractPhase = session.submitHumanIntent("Dad", Suit.HERZ);

        GameSession.BidOption herzSolo = contractPhase.bidOptions().stream()
            .filter(option -> option.id().equals("SOLO_HERZ"))
            .findFirst()
            .orElseThrow();
        assertTrue(herzSolo.enabled());

        GameSession.Snapshot state = continueBettingWindows(
            session, session.announce(herzSolo.id(), Suit.HERZ));

        assertEquals(GameType.FARBSOLO, state.contractType());
        assertEquals(Suit.HERZ, state.contractSuit());
        }

    @Test
    void farbwenzIsOfferedAndTheFirstCallIsSpiele() {
        Deck deck = new Deck();
        // No bot holds a defensible game in this deal.
        deck.shuffle(new Random(2L));
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome(), 3);

        GameSession.Snapshot bidding = session.snapshot(Suit.EICHEL);
        assertTrue(bidding.humanCanSayDad());
        GameSession.Snapshot contractPhase = session.submitHumanIntent("Dad", Suit.EICHEL);
        GameSession.BidOption farbwenz = contractPhase.bidOptions().stream()
                .filter(option -> option.id().equals("FARBWENZ_EICHEL"))
                .findFirst()
                .orElseThrow();
        assertTrue(farbwenz.enabled());

        GameSession.Snapshot state = session.announce(farbwenz.id(), Suit.EICHEL);
        assertEquals("Dad", state.seatCalls().get(3));
        assertFalse(state.message().contains("Solo"));
        assertEquals(3, state.bidMessages().get(0).seat());
        assertEquals("Dad", state.bidMessages().get(0).text());
        assertTrue(state.bidMessages().stream().anyMatch(message -> message.text().contains("Farbwenz")));
        assertEquals(state.bidMessages(), GameSession.restore(session.saveState(), PolicyGenome.baseline())
            .snapshot(Suit.EICHEL).bidMessages());
    }

    @Test
    void intentCallAndContractPhaseSurviveSessionRestore() {
        Deck deck = new Deck();
        deck.shuffle(new Random(19005L));
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome(), 3);
        GameSession.Snapshot intent = session.snapshot(Suit.EICHEL);
        assertTrue(intent.humanCallPending());
        assertTrue(intent.humanCanSayDad());
        assertNull(intent.contractName());
        assertTrue(intent.bidOptions().isEmpty());

        GameSession.Snapshot contractPhase = session.submitHumanIntent("Dad", Suit.EICHEL);
        GameSession restored = restore(session);
        GameSession.Snapshot restoredSnapshot = restored.snapshot(Suit.EICHEL);

        assertEquals(GameSession.BiddingPhase.CONTRACT, restoredSnapshot.biddingPhase());
        assertTrue(restoredSnapshot.humanContractPending());
        assertEquals(contractPhase.seatCalls(), restoredSnapshot.seatCalls());
        assertEquals(contractPhase.bidMessages(), restoredSnapshot.bidMessages());
        assertEquals(contractPhase.bidOptions(), restoredSnapshot.bidOptions());
    }

    @Test
    void allPassWaitsForAnExplicitNoGamePolicy() {
        Deck deck = new Deck();
        deck.shuffle(new Random(19006L));
        PolicyGenome quietGenome = quietBiddingGenome().withWeight("klopfen.threshold", Double.MAX_VALUE);
        GameSession session = new GameSession(deck.deal4x8(), quietGenome, 3);

        GameSession.Snapshot state = session.pass(Suit.EICHEL);

        assertEquals(GameSession.Stage.BIDDING, state.stage());
        assertTrue(state.awaitingNoGameChoice());
        assertNull(state.contractType());
        assertTrue(GameSession.restore(session.saveState(), quietGenome)
            .snapshot(Suit.EICHEL).awaitingNoGameChoice());
        assertEquals(GameSession.NoGameSelectionResult.NOT_IMPLEMENTED,
            session.selectNoGamePolicy(schafkopf.config.SchafkopfConfig.NoGamePolicy.RAMSCH));
        assertTrue(session.snapshot(Suit.EICHEL).awaitingNoGameChoice());
        assertEquals(GameSession.NoGameSelectionResult.STOCK_ADDED,
            session.selectNoGamePolicy(schafkopf.config.SchafkopfConfig.NoGamePolicy.STOCK));
        assertEquals(1, session.stockDoubles());

        Deck throwInDeck = new Deck();
        throwInDeck.shuffle(new Random(19007L));
        GameSession throwIn = new GameSession(throwInDeck.deal4x8(), quietGenome, 3);
        throwIn.pass(Suit.EICHEL);
        assertEquals(GameSession.NoGameSelectionResult.ZAMMWERFEN,
            throwIn.selectNoGamePolicy(schafkopf.config.SchafkopfConfig.NoGamePolicy.ZAMMWERFEN));
        assertEquals(0, throwIn.stockDoubles());

        Deck maxStockDeck = new Deck();
        maxStockDeck.shuffle(new Random(19008L));
        GameSession maxStock = new GameSession(maxStockDeck.deal4x8(), quietGenome, 3, false, 5);
        maxStock.pass(Suit.EICHEL);
        assertEquals(GameSession.NoGameSelectionResult.STOCK_MAXED,
            maxStock.selectNoGamePolicy(schafkopf.config.SchafkopfConfig.NoGamePolicy.STOCK));
        assertEquals(5, maxStock.stockDoubles());

        Deck reachingMaxDeck = new Deck();
        reachingMaxDeck.shuffle(new Random(19009L));
        GameSession reachingMax = new GameSession(reachingMaxDeck.deal4x8(), quietGenome, 3, false, 4);
        reachingMax.pass(Suit.EICHEL);
        assertEquals(GameSession.NoGameSelectionResult.STOCK_MAXED,
            reachingMax.selectNoGamePolicy(schafkopf.config.SchafkopfConfig.NoGamePolicy.STOCK));
        assertEquals(5, reachingMax.stockDoubles());
    }

    @Test
    void restoredSessionContinuesExactlyWhereItWasInterrupted() {
        for (long seed = 1; seed <= 12; seed++) {
            Deck deck = new Deck();
            deck.shuffle(new Random(seed));
            GameSession original = new GameSession(deck.deal4x8(), PolicyGenome.baseline(), (int) (seed % 4));

            assertSameTable(original.snapshot(Suit.EICHEL), restore(original).snapshot(Suit.EICHEL));

                GameSession.Snapshot state = continueBettingWindows(original,
                    startHumanGameIfPossible(original, Suit.EICHEL));
            int turn = 0;
            while (state.stage() == GameSession.Stage.TRICK_PLAY) {
                if (state.bettingWindowOpen()) {
                    state = original.continueAfterBettingWindow(Suit.EICHEL);
                    assertSameTable(state, restore(original).snapshot(Suit.EICHEL));
                    continue;
                }
                GameSession restored = restore(original);
                assertSameTable(state, restored.snapshot(Suit.EICHEL));
                Card card = state.legalCards().get(turn++ % state.legalCards().size());
                state = original.playHumanCard(card, Suit.EICHEL);
                assertSameTable(state, restored.playHumanCard(card, Suit.EICHEL));
            }

            GameSession finished = restore(original);
            assertEquals(GameSession.Stage.FINISHED, finished.snapshot(Suit.EICHEL).stage());
            assertEquals(original.outcome(), finished.outcome());
        }
    }

    @Test
    void biddingStartsAtVorhandAndVorhandLeadsTheFirstTrick() {
        List<String> names = List.of("Sepp", "Hans", "Franz", "Du");
        for (int vorhand = 0; vorhand < 4; vorhand++) {
            Deck deck = new Deck();
            deck.shuffle(new Random(40L + vorhand));
            GameSession session = new GameSession(deck.deal4x8(), PolicyGenome.baseline(), vorhand);
            int humanPosition = (3 - vorhand + 4) % 4;

            List<String> callsBeforeHuman = session.snapshot(Suit.EICHEL).seatCalls();
            for (int position = 0; position < 4; position++) {
                int seat = (vorhand + position) % 4;
                assertEquals(position < humanPosition, callsBeforeHuman.get(seat) != null,
                        "Vorhand " + vorhand + ", seat " + seat);
            }

            GameSession.Snapshot state = session.pass(Suit.EICHEL);
            assertTrue(state.seatCalls().stream().allMatch(java.util.Objects::nonNull));
            if (state.awaitingNoGameChoice()) {
                assertEquals(GameSession.Stage.BIDDING, state.stage());
                assertEquals(GameSession.NoGameSelectionResult.STOCK_ADDED,
                        session.selectNoGamePolicy(schafkopf.config.SchafkopfConfig.NoGamePolicy.STOCK));
                continue;
            }
            state = continueBettingWindows(session, state);
            List<GameSession.TableCard> firstCards = state.completedTricks().isEmpty()
                    ? state.tableCards() : state.completedTricks().get(0).cards();
            if (!firstCards.isEmpty()) {
                assertEquals(names.get(vorhand), firstCards.get(0).playerName());
            } else {
                assertEquals(3, vorhand);
                assertTrue(state.yourTurn());
            }
        }
        assertEquals(1, GameSession.cutterSeat(3));
        assertEquals(3, GameSession.cutterSeat(1));
    }

    @Test
    void humanKlopfenDoublesTheStakeAndSurvivesRestore() {
        Deck deck = new Deck();
        // No bot holds a Klopf hand (SL 2) in this deal.
        deck.shuffle(new Random(733L));
        PolicyGenome quietGenome = PolicyGenome.baseline().withWeight("klopfen.threshold", 100.0);
        GameSession session = new GameSession(deck.deal4x8(), quietGenome, 3, true);

        assertEquals(2, session.stakeMultiplier());
        assertEquals(2, GameSession.restore(session.saveState(), quietGenome).stakeMultiplier());
    }

    @Test
    void restoredSessionKeepsStockAndKlopferSeparate() {
        Deck deck = new Deck();
        deck.shuffle(new Random(732L));
        PolicyGenome quietGenome = PolicyGenome.baseline().withWeight("klopfen.threshold", 100.0);
        GameSession session = new GameSession(deck.deal4x8(), quietGenome, 3, true, 4);

        GameSession.Snapshot restored = GameSession.restore(session.saveState(), quietGenome)
                .snapshot(Suit.EICHEL);

        assertEquals(16, restored.stake().stockFactor());
        assertEquals(4, restored.stake().stockDoubles());
        assertEquals(List.of("4"), restored.stake().klopferIds());
        assertEquals(32, restored.stake().totalMultiplier());
    }

    @Test
    void legacySessionMultiplierIsRestoredAsUnattributedKlopfen() {
        Deck deck = new Deck();
        deck.shuffle(new Random(735L));
        PolicyGenome quietGenome = PolicyGenome.baseline().withWeight("klopfen.threshold", 100.0);
        GameSession session = new GameSession(deck.deal4x8(), quietGenome, 3, true);
        String legacyState = session.saveState().replace("version=3", "version=1");

        BettingState.StakeBreakdown restored = GameSession.restore(legacyState, quietGenome)
                .stakeBreakdown();

        assertEquals(1, restored.additionalKlopfer());
        assertEquals(1, restored.klopferCount());
        assertEquals(1, restored.stockFactor());
        assertEquals(2, restored.totalMultiplier());
    }

    @Test
    void kontraAndRetourAreRoleAndCardWindowBound() {
        Deck deck = new Deck();
        deck.shuffle(new Random(733L));
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome(), 1);
        GameSession.Snapshot state = announceHumanContract(session, "WENZ_TOUT", Suit.EICHEL);

        assertTrue(state.bettingWindowOpen());
        assertTrue(session.canCallKontra(1));
        assertFalse(session.canCallKontra(session.humanSeat()));
        assertFalse(session.canCallRetour(session.humanSeat()));
        assertTrue(session.callKontra(1));
        assertFalse(session.canCallRetour(session.humanSeat()));
        state = session.snapshot(Suit.EICHEL);
        while (state.bettingWindowOpen() && !session.canCallRetour(session.humanSeat())) {
            state = session.continueAfterBettingWindow(Suit.EICHEL);
        }
        assertTrue(session.canCallRetour(session.humanSeat()));
        assertFalse(session.canCallRetour(2));
        assertTrue(session.callRetour(session.humanSeat()));
        assertFalse(session.canCallKontra(1));
        assertEquals(4, session.stakeMultiplier());
        assertTrue(session.stakeBreakdown().kontra());
        assertTrue(session.stakeBreakdown().retour());
    }

    @Test
    void bettingCallsCloseBeforeTheSecondCardIsPlayed() {
        Deck deck = new Deck();
        deck.shuffle(new Random(734L));
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome(), 0);
        announceHumanContract(session, "WENZ_TOUT", Suit.EICHEL);

        GameSession.Snapshot state = session.continueAfterBettingWindow(Suit.EICHEL);
        assertTrue(state.bettingWindowOpen());
        state = session.continueAfterBettingWindow(Suit.EICHEL);

        assertFalse(state.bettingWindowOpen());
        assertFalse(session.canCallKontra(1));
        assertFalse(session.canCallRetour(session.humanSeat()));
    }

    @Test
    void secondKontraWindowOpensWhenHumanFollowsTheFirstCard() {
        Deck deck = new Deck();
        deck.shuffle(new Random(736L));
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome(), 2);
        announceHumanContract(session, "WENZ_TOUT", Suit.EICHEL);

        GameSession.Snapshot state = session.continueAfterBettingWindow(Suit.EICHEL);

        assertEquals(1, state.tableCards().size());
        assertTrue(state.yourTurn());
        assertTrue(state.bettingWindowOpen());
    }

    @Test
    void corruptSavedGameIsRejected() {
        Deck deck = new Deck();
        deck.shuffle(new Random(3L));
        GameSession session = new GameSession(deck.deal4x8(), PolicyGenome.baseline());
        session.pass(Suit.EICHEL);
        String saved = session.saveState().replace("version=3", "version=99");
        PolicyGenome genome = PolicyGenome.baseline();

        assertThrows(IllegalArgumentException.class, () -> GameSession.restore(saved, genome));
    }

    private static GameSession restore(GameSession session) {
        return GameSession.restore(session.saveState(), PolicyGenome.baseline());
    }

    private static PolicyGenome quietBiddingGenome() {
        return PolicyGenome.baseline()
                .withWeight("bid.handScore", 0.0)
                .withWeight("bid.riskPenalty", 0.0)
                .withWeight("bid.zockerRiskRelief", 0.0)
                .withWeight("bid.expectedValueCents", 0.0)
                .withWeight("bid.FARBSOLO.threshold", 1000.0)
                .withWeight("bid.FARBWENZ.threshold", 1000.0)
                .withWeight("bid.WENZ.threshold", 1000.0)
                .withWeight("bid.BETTEL.threshold", 1000.0)
                .withWeight("bid.GEIER.threshold", 1000.0);
    }

    private static GameSession.Snapshot announceHumanContract(GameSession session, String optionId, Suit suit) {
        GameSession.Snapshot intent = session.snapshot(suit);
        String call = intent.humanCanSayAuch() ? "Auch" : "Dad";
        GameSession.Snapshot contractPhase = session.submitHumanIntent(call, suit);
        assertTrue(contractPhase.humanContractPending());
        assertTrue(contractPhase.bidOptions().stream()
                .anyMatch(option -> option.id().equals(optionId) && option.enabled() && option.implemented()));
        return session.announce(optionId, suit);
    }

    private static GameSession.Snapshot startHumanGameIfPossible(GameSession session, Suit suit) {
        GameSession.Snapshot intent = session.snapshot(suit);
        GameSession.Snapshot contractPhase = session.submitHumanIntent(
                intent.humanCanSayAuch() ? "Auch" : "Dad", suit);
        if (!contractPhase.humanContractPending()) {
            return contractPhase;
        }
        GameSession.BidOption option = contractPhase.bidOptions().stream()
                .filter(GameSession.BidOption::enabled)
                .filter(GameSession.BidOption::implemented)
                .findFirst()
                .orElse(null);
        return option == null ? session.pass(suit) : session.announce(option.id(), suit);
    }

    private static GameSession.Snapshot continueBettingWindows(
            GameSession session, GameSession.Snapshot state
    ) {
        while (state.bettingWindowOpen()) {
            state = session.continueAfterBettingWindow(Suit.EICHEL);
        }
        return state;
    }

    private static void assertSameTable(GameSession.Snapshot expected, GameSession.Snapshot actual) {
        assertEquals(expected.stage(), actual.stage());
        assertEquals(expected.hand(), actual.hand());
        assertEquals(expected.legalCards(), actual.legalCards());
        assertEquals(expected.tableCards(), actual.tableCards());
        assertEquals(expected.completedTricks(), actual.completedTricks());
        assertEquals(expected.seats(), actual.seats());
        assertEquals(expected.seatCalls(), actual.seatCalls());
        assertEquals(expected.contractName(), actual.contractName());
        assertEquals(expected.bidOptions(), actual.bidOptions());
        assertEquals(expected.message(), actual.message());
        assertEquals(expected.contractCallerSeat(), actual.contractCallerSeat());
        assertEquals(expected.humanCallPending(), actual.humanCallPending());
        assertEquals(expected.awaitingNoGameChoice(), actual.awaitingNoGameChoice());
        assertEquals(expected.stake(), actual.stake());
        assertEquals(expected.bettingWindowOpen(), actual.bettingWindowOpen());
    }

    @Test
    void farbwenzToutAndSoloToutRemainNeutralUntilFinalAnnouncement() {
        Deck deck = new Deck();
        deck.shuffle(new Random(19044L));
        GameSession session = new GameSession(deck.deal4x8(), quietBiddingGenome(), 3);

        GameSession.Snapshot choice = session.submitHumanIntent("Dad", Suit.GRAS);
        assertTrue(choice.humanContractPending());
        GameSession.Snapshot farbwenzTout = session.announce("FARBWENZ_TOUT_GRAS", Suit.GRAS);

        assertTrue(farbwenzTout.bidMessages().stream()
                .anyMatch(message -> message.text().equals("Gut, dann spiele ich Gras-Farbwenz-Tout!"))
                || farbwenzTout.stage() == GameSession.Stage.BIDDING);
    }
}