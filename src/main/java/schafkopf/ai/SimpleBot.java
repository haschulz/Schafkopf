package schafkopf.ai;

import schafkopf.model.Card;
import schafkopf.model.GameContract;
import schafkopf.model.GameType;
import schafkopf.model.PlayedCard;
import schafkopf.model.Player;
import schafkopf.model.Rank;
import schafkopf.model.RufspielContract;
import schafkopf.model.Suit;
import schafkopf.model.SuitCategory;
import schafkopf.model.Trick;
import schafkopf.ai.policy.PolicyGenome;
import schafkopf.ai.policy.DecisionTrace;
import schafkopf.rules.MoveExplanation;
import schafkopf.rules.RuleEngine;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class SimpleBot {
    private static final String DEFENDER_ROLE = "DEFENDER";
    private static final String SMALLEST_CARD = "B4.Kleinste";
    private record DecisionContext(GameMemory memory, List<Player> remainingPlayers, boolean complete) {
    }

    private record FollowContext(PlayedCard currentBest, DecisionContext decision) {
    }

    private record GenericLead(
            Player player, List<Card> legalMoves, GameContract contract, String requirement, GameMemory memory) {
    }

    private record GenericFollow(
            Player player, Trick trick, GameContract contract, List<Player> ownTeam, List<Card> legalMoves,
            List<Card> winningMoves, PlayedCard currentBest, boolean teammateWinning, String requirement,
            GameMemory memory, List<Player> remainingPlayers) {
    }

        public MoveExplanation chooseFromPublicInformation(
            Player player, Trick trick, RufspielContract contract, boolean calledSauPlayedBefore,
            int currentTrickNumber, GameMemory memory, List<Player> remainingPlayers
        ) {
        Player knownPartner = player.hasCard(contract.calledSau()) ? player : memory.confirmedPartner();
        if (knownPartner != null) {
            return chooseMove(player, trick, contract, knownPartner, calledSauPlayedBefore,
                currentTrickNumber, memory, remainingPlayers);
        }
        List<Card> legalMoves = rules.getLegalMoves(player, trick, contract,
            calledSauPlayedBefore, currentTrickNumber);
        String requirement = rules.explainRuleRequirement(player, trick, contract,
            calledSauPlayedBefore, currentTrickNumber);
        MoveExplanation recommendation = trick.playedCards().isEmpty()
            ? leadStrategy.chooseLeadMove(player, legalMoves, contract, null,
                calledSauPlayedBefore, requirement, memory)
            : chooseGenericMove(player, trick, contract, List.of(player), legalMoves,
                memory, remainingPlayers);
        String role = player.equals(contract.caller()) ? "RUFSPIEL_CALLER" : DEFENDER_ROLE;
        return rankLegalMoves(player, trick, contract, List.of(player), legalMoves, recommendation, role);
        }

    private final RuleEngine rules;
    private final boolean useMemoryEngine;
    private final RufspielLeadStrategy leadStrategy;
    private final PolicyGenome genome;
    private final Consumer<DecisionTrace> traceSink;
    private final RuleSettings ruleSettings;
    private final RuleBook<GenericLead> genericLeadBook;
    private final RuleBook<GenericFollow> genericFollowBook;

    public SimpleBot(RuleEngine rules) {
        this(rules, true, PolicyGenome.loadConfigured());
    }

    public SimpleBot(RuleEngine rules, boolean useMemoryEngine) {
        this(rules, useMemoryEngine, PolicyGenome.loadConfigured());
    }

    public SimpleBot(RuleEngine rules, boolean useMemoryEngine, PolicyGenome genome) {
        this(rules, useMemoryEngine, genome, ignored -> { });
    }

    public SimpleBot(
            RuleEngine rules,
            boolean useMemoryEngine,
            PolicyGenome genome,
            Consumer<DecisionTrace> traceSink
    ) {
        this(rules, useMemoryEngine, genome, traceSink, RuleSettings.STANDARD);
    }

    public SimpleBot(
            RuleEngine rules,
            boolean useMemoryEngine,
            PolicyGenome genome,
            Consumer<DecisionTrace> traceSink,
            RuleSettings ruleSettings
    ) {
        this.rules = rules;
        this.useMemoryEngine = useMemoryEngine;
        this.leadStrategy = new RufspielLeadStrategy(rules, useMemoryEngine, ruleSettings);
        this.genome = genome;
        this.traceSink = traceSink;
        this.ruleSettings = ruleSettings;
        this.genericLeadBook = buildGenericLeadBook();
        this.genericFollowBook = buildGenericFollowBook();
    }

    /** The same bot with another rule set, for example one rule switched off or a different order. */
    public SimpleBot withRules(RuleSettings settings) {
        return new SimpleBot(rules, useMemoryEngine, genome, traceSink, settings);
    }

    public RuleSettings ruleSettings() {
        return ruleSettings;
    }

    /**
     * Chooses the optimal card with full tactical reasoning, memory, card accounting,
     * signaling semantics, and threshold evaluation ("Erst gewinnen, dann nachdenken").
     */
    @SuppressWarnings("java:S107")
    public MoveExplanation chooseMove(
            Player player,
            Trick trick,
            RufspielContract contract,
            Player partner,
            boolean calledSauPlayedBefore,
            int currentTrickNumber,
            GameMemory memory,
            List<Player> remainingPlayers
    ) {
            return chooseRufspielMoveAndRank(player, trick, contract, partner, calledSauPlayedBefore,
                currentTrickNumber, new DecisionContext(memory, remainingPlayers, true));
            }

            private MoveExplanation decideRufspielMove(
                Player player,
                Trick trick,
                RufspielContract contract,
                Player partner,
                boolean calledSauPlayedBefore,
                int currentTrickNumber,
                DecisionContext context
            ) {
        List<Card> legalMoves = rules.getLegalMoves(player, trick, contract, calledSauPlayedBefore, currentTrickNumber);
        if (legalMoves.isEmpty()) {
            throw new IllegalStateException("Player " + player.name() + " has no legal moves!");
        }

        String ruleRequirement = rules.explainRuleRequirement(player, trick, contract, calledSauPlayedBefore, currentTrickNumber);

        // Forced move (only 1 card legal)
        if (legalMoves.size() == 1) {
            Card forcedCard = legalMoves.get(0);
            String reason = forcedCard.equals(contract.calledSau())
                    ? "Muss die gerufene Sau zwingend zugeben"
                    : "Einzige regelkonforme Karte";
            return RuleBook.tag("Z0", new MoveExplanation(player, forcedCard, ruleRequirement, reason, true));
        }

        // Leading the trick (Ausspiel)
        if (trick.playedCards().isEmpty()) {
            RufspielLeadStrategy strategy = context.complete()
                    ? leadStrategy : new RufspielLeadStrategy(rules, false, ruleSettings);
            return strategy.chooseLeadMove(player, legalMoves, contract, partner, calledSauPlayedBefore, ruleRequirement,
                    context.memory());
        }

        // Following the trick (Zugeben)
        return chooseFollowMove(player, trick, legalMoves, contract, partner, ruleRequirement, context);
    }

    /**
     * Backward-compatible overload without memory / remainingPlayers (creates temporary memory).
     */
    public MoveExplanation chooseMove(
            Player player,
            Trick trick,
            RufspielContract contract,
            Player partner,
            boolean calledSauPlayedBefore,
            int currentTrickNumber
    ) {
        GameMemory dummyMemory = new GameMemory(List.of(player, contract.caller(), partner), rules);
        return chooseRufspielMoveAndRank(player, trick, contract, partner, calledSauPlayedBefore,
            currentTrickNumber, new DecisionContext(dummyMemory, List.of(), false));
    }

        private MoveExplanation chooseRufspielMoveAndRank(
            Player player,
            Trick trick,
            RufspielContract contract,
            Player partner,
            boolean calledSauPlayedBefore,
            int currentTrickNumber,
            DecisionContext context
        ) {
        MoveExplanation recommendation = decideRufspielMove(player, trick, contract, partner,
            calledSauPlayedBefore, currentTrickNumber, context);
        List<Card> legalMoves = rules.getLegalMoves(player, trick, contract, calledSauPlayedBefore, currentTrickNumber);
        List<Player> callerTeam = List.of(contract.caller(), partner);
        List<Player> ownTeam = callerTeam.contains(player) ? callerTeam
            : context.memory().possibleOpponentsOf(contract.caller()).stream()
                .filter(member -> !member.equals(partner)).toList();
        return rankLegalMoves(player, trick, contract, ownTeam, legalMoves,
            recommendation, null);
        }

    private MoveExplanation chooseFollowMove(
            Player player,
            Trick trick,
            List<Card> legalMoves,
            RufspielContract contract,
            Player partner,
            String ruleRequirement,
            DecisionContext context
    ) {
        if (!context.complete()) {
            PlayedCard currentBest = rules.evaluateTrickWinner(trick);
            if (isTeammate(player, currentBest.player(), contract, partner)) {
                return chooseConservativeFollowMove(player, legalMoves, contract, ruleRequirement);
            }
        }
        return chooseFollowMoveWithContext(player, trick, legalMoves, contract, partner, ruleRequirement, context);
    }

    public MoveExplanation chooseMove(
            Player player,
            Trick trick,
            GameContract contract,
            List<Player> ownTeam,
            int currentTrickNumber
    ) {
        return chooseMove(player, trick, contract, ownTeam, currentTrickNumber, null);
        }

        public MoveExplanation chooseMove(
            Player player,
            Trick trick,
            GameContract contract,
            List<Player> ownTeam,
            int currentTrickNumber,
            String roleOverride
        ) {
            return chooseMove(player, trick, contract, ownTeam, currentTrickNumber,
                    roleOverride, null, List.of());
        }

        @SuppressWarnings("java:S107")
        public MoveExplanation chooseMove(
            Player player,
            Trick trick,
            GameContract contract,
            List<Player> ownTeam,
            int currentTrickNumber,
            String roleOverride,
            GameMemory memory,
            List<Player> remainingPlayers
        ) {
            List<Card> legalMoves = rules.getLegalMovesForContract(player, trick, contract, false, currentTrickNumber);
            MoveExplanation recommendation = chooseGenericMove(
                player, trick, contract, ownTeam, legalMoves, memory, remainingPlayers);
            return rankLegalMoves(player, trick, contract, ownTeam, legalMoves, recommendation, roleOverride);
            }

            private MoveExplanation chooseGenericMove(
                Player player,
                Trick trick,
                GameContract contract,
                List<Player> ownTeam,
                List<Card> legalMoves,
                GameMemory memory,
                List<Player> remainingPlayers
            ) {
        String requirement = rules.explainRuleRequirement(player, trick, contract);
        if (legalMoves.size() == 1) {
            return RuleBook.tag("Z0", new MoveExplanation(player, legalMoves.get(0), requirement,
                    "Einzige regelkonforme Karte", true));
        }

        if (trick.playedCards().isEmpty()) {
            return genericLeadBook.decide(
                    new GenericLead(player, legalMoves, contract, requirement, memory), ruleSettings);
        }

        PlayedCard currentBest = rules.evaluateTrickWinner(trick, contract);
        List<Card> winningMoves = legalMoves.stream()
                .filter(card -> canBeat(card, currentBest.card(), trick.leadCard(), contract))
                .toList();
        boolean teammateWinning = ownTeam.contains(currentBest.player());
        return genericFollowBook.decide(new GenericFollow(player, trick, contract, ownTeam, legalMoves,
                winningMoves, currentBest, teammateWinning, requirement, memory, remainingPlayers), ruleSettings);
    }

    private RuleBook<GenericFollow> buildGenericFollowBook() {
        return new RuleBook<>("ZUGEBEN_ALLEINSPIEL", List.of(
                new RuleBook.Rule<>("B.Bettel", "Bettel: Stich für den Spieler vermeiden bzw. erzwingen",
                        follow -> follow.contract().gameType() == GameType.BETTEL
                                ? Optional.of(chooseBettelFollow(follow.player(), follow.trick(), follow.legalMoves(),
                                        follow.winningMoves(), follow.currentBest(), follow.contract(),
                                        follow.requirement()))
                                : Optional.empty()),
                new RuleBook.Rule<>("B.Ramsch", "Ramsch: möglichst wenige Augen behalten",
                        follow -> follow.contract().gameType() == GameType.RAMSCH
                                ? Optional.of(chooseRamschFollow(follow.player(), follow.trick(), follow.legalMoves(),
                                        follow.winningMoves(), follow.currentBest(), follow.contract(),
                                        follow.requirement()))
                                : Optional.empty()),
                new RuleBook.Rule<>("N3", "Schmieren, wenn der Stich nachweislich der eigenen Partei gehört",
                        this::chooseSmearOnSafeTrick),
                new RuleBook.Rule<>("AS4", "Solist sticht in die erste freie Farbe mit dem kleinsten Unter",
                        this::chooseUnterEinstechen),
                new RuleBook.Rule<>("G7", "Aus ranggleichen Karten die kleinste zugeben",
                        this::chooseRanggleicheDiscard),
                new RuleBook.Rule<>(SMALLEST_CARD, "Kann oder soll nicht stechen: kleinste Karte zugeben",
                        this::chooseSmallestDiscard),
                new RuleBook.Rule<>("B5.Stechen", "Stich mit der günstigsten Gewinnkarte übernehmen",
                        this::chooseCheapestWinner)));
    }

    private Optional<MoveExplanation> chooseSmearOnSafeTrick(GenericFollow follow) {
        if (!follow.teammateWinning() || follow.memory() == null) {
            return Optional.empty();
        }
        List<Player> remainingOpponents = follow.remainingPlayers().stream()
                .filter(remaining -> !follow.ownTeam().contains(remaining)).toList();
        if (!follow.memory().isUnbeatableAgainst(follow.currentBest().card(), follow.player(), remainingOpponents)) {
            return Optional.empty();
        }
        Card smear = follow.legalMoves().stream().max(Comparator.comparingInt(Card::points)
                .thenComparingInt(card -> -sideSuitLength(follow.player(), card, follow.contract())))
                .orElseThrow();
        return Optional.of(new MoveExplanation(follow.player(), smear, follow.requirement(),
                "Schmiert auf nachweislich sicheren Partnerstich: " + smear.shortName(), true));
    }

    private Optional<MoveExplanation> chooseUnterEinstechen(GenericFollow follow) {
        GameContract contract = follow.contract();
        Card lead = follow.trick().leadCard();
        boolean soloistInMiddle = contract.gameType() == GameType.FARBSOLO
                && follow.player().equals(contract.caller())
                && follow.trick().playedCards().size() < 3
                && !follow.teammateWinning();
        boolean freeSuit = !contract.isTrump(lead, rules) && follow.legalMoves().stream()
                .noneMatch(card -> !contract.isTrump(card, rules) && card.suit() == lead.suit());
        // User decision 21.12.2026: "früh" means the first side suit the soloist cannot follow.
        boolean firstFreeSuit = follow.memory() == null || java.util.Arrays.stream(SuitCategory.values())
                .noneMatch(category -> category != SuitCategory.TRUMP
                        && follow.memory().isDefiniteVoid(follow.player(), category));
        if (!soloistInMiddle || !freeSuit || !firstFreeSuit) {
            return Optional.empty();
        }
        return follow.winningMoves().stream()
                .filter(card -> card.rank() == Rank.UNTER && contract.isTrump(card, rules))
                .min(Comparator.comparingInt(contract::getTrumpStrength))
                .map(unter -> new MoveExplanation(follow.player(), unter, follow.requirement(),
                        "Solist ist in " + lead.suit().displayName() + " frei und sticht mit dem kleinsten Unter "
                                + unter.shortName() + " ein: mit einem Unter geht man nicht unter",
                        true));
    }

    private Optional<MoveExplanation> chooseRanggleicheDiscard(GenericFollow follow) {
        if (!follow.teammateWinning() && !follow.winningMoves().isEmpty()) {
            return Optional.empty();
        }
        Card lowestSameRank = chooseLowestRanggleicheCard(follow.legalMoves(), follow.contract());
        if (lowestSameRank == null) {
            return Optional.empty();
        }
        return Optional.of(new MoveExplanation(follow.player(), lowestSameRank, follow.requirement(),
                "Gibt ranggleiche Fehlfarbe von unten zu: " + lowestSameRank.shortName()
                        + "; kleinere Karten gleicher Rangreihe werden signalklar zurückgehalten",
                true));
    }

    private Optional<MoveExplanation> chooseSmallestDiscard(GenericFollow follow) {
        if (!follow.teammateWinning() && !follow.winningMoves().isEmpty()) {
            return Optional.empty();
        }
        Card discard = follow.legalMoves().stream()
                .min(Comparator.comparingInt(Card::points))
                .orElse(follow.legalMoves().get(0));
        String reason = follow.teammateWinning()
                ? "Teammitglied führt -> legt die kleinste Karte"
                : "Kann den Stich nicht übernehmen -> legt die kleinste Karte";
        return Optional.of(new MoveExplanation(follow.player(), discard, follow.requirement(), reason, true));
    }

    private Optional<MoveExplanation> chooseCheapestWinner(GenericFollow follow) {
        GameContract contract = follow.contract();
        return follow.winningMoves().stream()
                .min(Comparator.comparingInt(Card::points)
                        .thenComparingInt(card -> contract.isTrump(card, rules)
                                ? contract.getTrumpStrength(card)
                                : contract.getSuitStrength(card)))
                .map(cheapestWinner -> new MoveExplanation(follow.player(), cheapestWinner, follow.requirement(),
                        "Übernimmt den Stich mit der günstigsten Gewinnkarte " + cheapestWinner.shortName(), true));
    }


    private int sideSuitLength(Player player, Card card, GameContract contract) {
        return (int) player.hand().stream()
                .filter(held -> held.suit() == card.suit() && !contract.isTrump(held, rules)).count();
    }

        private MoveExplanation rankLegalMoves(
            Player player,
            Trick trick,
            GameContract contract,
            List<Player> ownTeam,
            List<Card> legalMoves,
            MoveExplanation recommendation,
            String roleOverride
        ) {
        PlayedCard currentBest = trick.playedCards().isEmpty()
            ? null
            : rules.evaluateTrickWinner(trick, contract);
        boolean teammateWinning = currentBest != null && ownTeam.contains(currentBest.player());
        String prefix = "card." + contract.gameType().name() + ".";
        String role = roleOverride == null ? cardPolicyRole(player, contract, ownTeam) : roleOverride;
        String rolePrefix = prefix + role + ".";
            Map<String, Double> scores = new LinkedHashMap<>();
            Map<String, Map<String, Double>> featuresByAction = new LinkedHashMap<>();
            for (Card card : legalMoves) {
                Map<String, Double> features = cardFeatures(
                    card, player, trick, contract, currentBest, teammateWinning, recommendation.card());
                featuresByAction.put(card.shortName(), features);
                scores.put(card.shortName(), scoreCardFeatures(features, rolePrefix, prefix));
            }
        Card selected = recommendation.card();
            traceSink.accept(new DecisionTrace(
                genome.id(),
                DecisionTrace.Stage.CARD_PLAY,
                contract.gameType().name(),
                player.id(),
                legalMoves.stream().map(Card::shortName).toList(),
                selected.shortName(),
                scores,
                featuresByAction,
                recommendation.tacticalReasoning()));
        Map<String, Double> contributions = cardContributions(
            featuresByAction.get(selected.shortName()), rolePrefix, prefix);
        String decision = "Heuristikvorschlag ist maßgeblich; Genomscore nur Diagnose";
        String reasoning = recommendation.tacticalReasoning() + " | " + decision + ": "
                + summarizeContributions(contributions);
        return new MoveExplanation(player, selected, recommendation.ruleRequirement(), reasoning, true);
        }

    private double scoreCardFeatures(Map<String, Double> features, String rolePrefix, String gamePrefix) {
        return features.entrySet().stream()
                .mapToDouble(feature -> genome.weight(cardWeightKey(rolePrefix, gamePrefix, feature.getKey()))
                        * feature.getValue())
                .sum();
    }

    private Map<String, Double> cardContributions(
            Map<String, Double> features,
            String rolePrefix,
            String gamePrefix
    ) {
        Map<String, Double> contributions = new LinkedHashMap<>();
        features.forEach((name, value) -> contributions.put(name,
                genome.weight(cardWeightKey(rolePrefix, gamePrefix, name)) * value));
        return contributions;
    }

    private String cardWeightKey(String rolePrefix, String gamePrefix, String feature) {
        String roleKey = rolePrefix + feature;
        if (genome.weights().containsKey(roleKey)) {
            return roleKey;
        }
        String specificKey = gamePrefix + feature;
        return genome.weights().containsKey(specificKey) ? specificKey : "card." + feature;
    }

    private String cardPolicyRole(Player player, GameContract contract, List<Player> ownTeam) {
        if (contract.gameType() == GameType.RUFSPIEL) {
            if (player.equals(contract.caller())) {
                return "RUFSPIEL_CALLER";
            }
            return ownTeam.contains(player) ? "RUFSPIEL_PARTNER" : DEFENDER_ROLE;
        }
        if (contract.gameType() == GameType.RAMSCH) {
            return "RAMSCH_PLAYER";
        }
        if (contract.gameType() == GameType.KREUZBOCK) {
            return "KREUZBOCK_TEAM";
        }
        return player.equals(contract.caller()) ? "SOLOIST" : DEFENDER_ROLE;
    }

    private String summarizeContributions(Map<String, Double> contributions) {
        return contributions.entrySet().stream()
                .filter(entry -> entry.getValue() != 0.0)
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.comparingDouble(Math::abs)).reversed())
                .limit(3)
                .map(entry -> featureLabel(entry.getKey()) + " " + String.format("%+.2f", entry.getValue()))
                .collect(java.util.stream.Collectors.joining(", "));
    }

    private String featureLabel(String feature) {
        return switch (feature) {
            case "recommendation" -> "Heuristikvorschlag";
            case "points" -> "Augen";
            case "isTrump" -> "Trumpf";
            case "trumpStrength" -> "Trumpfstärke";
            case "winningTrick" -> "Stichgewinn";
            case "teammatePoints" -> "Partner-Augen";
            case "bettelWinning" -> "Bettel-Stichrisiko";
            case "ramschWinning" -> "Ramsch-Stichrisiko";
            default -> feature;
        };
    }

        @SuppressWarnings("java:S3776")
        private Map<String, Double> cardFeatures(
            Card card,
            Player player,
            Trick trick,
            GameContract contract,
            PlayedCard currentBest,
            boolean teammateWinning,
            Card recommendedCard
        ) {
        boolean isTrump = contract.isTrump(card, rules);
        boolean canWin = currentBest != null && canBeat(card, currentBest.card(), trick.leadCard(), contract);
        boolean bettelDeclarer = contract.gameType() == GameType.BETTEL && player.equals(contract.caller());
        boolean wouldGiveBettelTrick = bettelDeclarer && (canWin
            || (currentBest != null && currentBest.player().equals(contract.caller())));
        boolean farbWenz = contract.gameType() == GameType.FARBWENZ;
        boolean farbWenzSoloist = farbWenz && player.equals(contract.caller());
        boolean leading = trick.playedCards().isEmpty();
        return Map.ofEntries(
            Map.entry("recommendation", card.equals(recommendedCard) ? 1.0 : 0.0),
            Map.entry("points", card.points() / 11.0),
            Map.entry("isTrump", isTrump ? 1.0 : 0.0),
            Map.entry("trumpStrength", isTrump ? contract.getTrumpStrength(card) / 14.0 : 0.0),
            Map.entry("winningTrick", canWin ? 1.0 : 0.0),
            Map.entry("teammatePoints", teammateWinning ? card.points() / 11.0 : 0.0),
            Map.entry("bettelWinning", wouldGiveBettelTrick ? 1.0 : 0.0),
            Map.entry("ramschWinning", contract.gameType() == GameType.RAMSCH && canWin ? 1.0 : 0.0),
            Map.entry("farbwenzSoloistLeadTrump", farbWenzSoloist && leading && isTrump ? 1.0 : 0.0),
            Map.entry("farbwenzTrumpStrength", farbWenz && isTrump
                ? contract.getTrumpStrength(card) / 10.0 : 0.0),
            Map.entry("farbwenzWinningTrick", farbWenz && canWin ? 1.0 : 0.0),
            Map.entry("farbwenzSideSuitWinner", farbWenz && !isTrump
                && contract.getSuitStrength(card) >= 5 ? 1.0 : 0.0));
        }

    private RuleBook<GenericLead> buildGenericLeadBook() {
        return new RuleBook<>("AUSSPIEL_ALLEINSPIEL", List.of(
                new RuleBook.Rule<>("AW3", "Wenz-Spieler ohne Gegentrumpf: Zehn vor König, König sofort nach, wenn die Sau wegbleibt",
                        this::chooseZehnBeforeKoenig),
                new RuleBook.Rule<>("N5", "Farbsolo-Spieler untertreibt mit sicherem Trumpf aus eigener Kartenkenntnis",
                        this::chooseConcealedTrumpLead),
                new RuleBook.Rule<>("AW1", "Wenz-Spieler zieht zuerst die höchsten Unter (N9)",
                        lead -> chooseSoloistHighTrump(lead, true)),
                new RuleBook.Rule<>("AS1", "Alleinspieler zieht Trümpfe von oben herunter",
                        lead -> chooseSoloistHighTrump(lead, false)),
                new RuleBook.Rule<>("AG7", "Wenz-Gegner ohne Unter spielt eine Sau an",
                        lead -> Optional.ofNullable(chooseWenzDefenderSauLead(
                                lead.player(), lead.legalMoves(), lead.contract(), lead.requirement()))),
                new RuleBook.Rule<>("N4", "Gegner im Alleinspiel: langer Weg kurze Farbe, kurzer Weg lange Farbe",
                        lead -> Optional.ofNullable(chooseDefenderSideSuitLead(lead.player(), lead.legalMoves(),
                                lead.contract(), lead.requirement(), lead.memory()))),
                new RuleBook.Rule<>("B0.Kleinste", "Sonst die kleinste Karte", lead -> {
                    Card lowest = lead.legalMoves().stream()
                            .min(Comparator.comparingInt(Card::points)
                                    .thenComparingInt(lead.contract()::getSuitStrength))
                            .orElse(lead.legalMoves().get(0));
                    return Optional.of(new MoveExplanation(lead.player(), lowest, lead.requirement(),
                            "Eröffnet mit kleiner Karte " + lowest.shortName(), true));
                })));
    }

    private Optional<Card> highestLegalTrump(GenericLead lead) {
        if (lead.contract().gameType() == GameType.BETTEL || !lead.player().equals(lead.contract().caller())) {
            return Optional.empty();
        }
        return lead.legalMoves().stream()
                .filter(card -> lead.contract().isTrump(card, rules))
                .max(Comparator.comparingInt(lead.contract()::getTrumpStrength));
    }

    private Optional<MoveExplanation> chooseSoloistHighTrump(GenericLead lead, boolean wenz) {
        if ((lead.contract().gameType() == GameType.WENZ) != wenz) {
            return Optional.empty();
        }
        return highestLegalTrump(lead).map(highestTrump -> new MoveExplanation(
                lead.player(), highestTrump, lead.requirement(),
                "Soloist zieht den höchsten Trumpf " + highestTrump.shortName(), true));
    }

    private Optional<MoveExplanation> chooseConcealedTrumpLead(GenericLead lead) {
        if (lead.memory() == null || lead.contract().gameType() != GameType.FARBSOLO) {
            return Optional.empty();
        }
        Optional<Card> highest = highestLegalTrump(lead);
        if (highest.isEmpty()) {
            return Optional.empty();
        }
        MoveExplanation controlled = chooseControlledTrumpLead(lead.player(), lead.legalMoves(), lead.contract(),
                lead.requirement(), lead.memory(), highest.get());
        return controlled.card().equals(highest.get()) ? Optional.empty() : Optional.of(controlled);
    }

    private Optional<MoveExplanation> chooseZehnBeforeKoenig(GenericLead lead) {
        GameContract contract = lead.contract();
        Player player = lead.player();
        if (contract.gameType() != GameType.WENZ || !player.equals(contract.caller()) || lead.memory() == null) {
            return Optional.empty();
        }
        GameMemory memory = lead.memory();
        boolean opponentTrumpOutstanding = java.util.Arrays.stream(Suit.values())
                .flatMap(suit -> java.util.Arrays.stream(Rank.values()).map(rank -> new Card(suit, rank)))
                .anyMatch(card -> contract.isTrump(card, rules) && !memory.isCardPlayed(card)
                        && !player.hasCard(card));
        if (opponentTrumpOutstanding) {
            return Optional.empty();
        }
        Optional<MoveExplanation> nachspiel = koenigNachDurchgelassenerZehn(lead);
        if (nachspiel.isPresent()) {
            return nachspiel;
        }
        // User decision 21.12.2026: of several Zehn-König suits, the one with the most Luschen still out.
        return java.util.Arrays.stream(Suit.values())
                .filter(suit -> lead.legalMoves().contains(new Card(suit, Rank.ZEHN))
                        && player.hasCard(new Card(suit, Rank.KOENIG))
                        && luschenBeiGegnern(suit, player, memory) > 0)
                .max(Comparator.<Suit>comparingLong(suit -> luschenBeiGegnern(suit, player, memory))
                        .thenComparing(Comparator.reverseOrder()))
                .map(suit -> new MoveExplanation(player, new Card(suit, Rank.ZEHN), lead.requirement(),
                        "Kein Gegner hat noch Trumpf; die Zehn-König-Kombination in " + suit.displayName()
                                + " wird mit der Zehn aufgelöst, solange noch Luschen der Farbe im Spiel sind",
                        true));
    }

    private long luschenBeiGegnern(Suit suit, Player player, GameMemory memory) {
        return List.of(Rank.NEUN, Rank.ACHT, Rank.SIEBEN).stream()
                .map(rank -> new Card(suit, rank))
                .filter(card -> !memory.isCardPlayed(card) && !player.hasCard(card))
                .count();
    }

    /** DI 4.16: the Sau stayed away from the led Zehn, so the König of that suit follows at once. */
    private Optional<MoveExplanation> koenigNachDurchgelassenerZehn(GenericLead lead) {
        Player player = lead.player();
        List<Trick> won = player.wonTricks();
        if (won.isEmpty()) {
            return Optional.empty();
        }
        Trick last = won.get(won.size() - 1);
        Card led = last.leadCard();
        Card koenig = new Card(led.suit(), Rank.KOENIG);
        Card sau = new Card(led.suit(), Rank.SAU);
        if (!player.equals(last.leader()) || led.rank() != Rank.ZEHN || !lead.legalMoves().contains(koenig)
                || lead.memory().isCardPlayed(sau) || player.hasCard(sau)) {
            return Optional.empty();
        }
        return Optional.of(new MoveExplanation(player, koenig, lead.requirement(),
                "Die " + led.suit().displayName() + "-Sau ist bei der Zehn weggeblieben; der König wird sofort "
                        + "nachgespielt, bevor sich Gegner in der Farbe frei machen", true));
    }


    private MoveExplanation chooseWenzDefenderSauLead(
            Player player,
            List<Card> legalMoves,
            GameContract contract,
            String requirement
    ) {
        if (contract.gameType() != GameType.WENZ || player.equals(contract.caller())) {
            return null;
        }
        boolean noUnter = player.hand().stream().noneMatch(card -> card.rank() == Rank.UNTER);
        if (!noUnter) {
            return null;
        }
        Card wenzSau = legalMoves.stream()
                .filter(card -> !contract.isTrump(card, rules))
                .filter(card -> card.rank() == Rank.SAU)
                .min(Comparator.comparingInt(contract::getSuitStrength)
                        .thenComparingInt(card -> -sideSuitLength(player, card, contract)))
                .orElse(null);
        if (wenzSau == null) {
            return null;
        }
        return new MoveExplanation(player, wenzSau, requirement,
                "Wenz-Gegenspieler hat keinen Unter und spielt eine Sau an: "
                        + wenzSau.shortName() + "; zeigt Stärke und versucht einen Stich",
                true);
    }

    private MoveExplanation chooseDefenderSideSuitLead(
            Player player,
            List<Card> legalMoves,
            GameContract contract,
            String requirement,
            GameMemory memory
    ) {
        if (player.equals(contract.caller())
                || !List.of(GameType.FARBSOLO, GameType.FARBWENZ, GameType.WENZ, GameType.GEIER)
                        .contains(contract.gameType())) {
            return null;
        }
        Card sideSuitLead = legalMoves.stream()
                .filter(card -> !contract.isTrump(card, rules))
                .min(Comparator.comparingInt((Card card) -> leadLengthPreference(player, card, contract, memory))
                        .thenComparingInt(Card::points)
                        .thenComparingInt(contract::getSuitStrength))
                .orElse(null);
        if (sideSuitLead == null) {
            return null;
        }
        return new MoveExplanation(player, sideSuitLead, requirement,
                "Verteidigung eröffnet mit niedriger Fehlfarbe " + sideSuitLead.shortName(), true);
    }

    private int leadLengthPreference(Player player, Card card, GameContract contract, GameMemory memory) {
        if (memory == null) {
            return 0;
        }
        int length = sideSuitLength(player, card, contract);
        return memory.distanceAfter(player, contract.caller()) == 1 ? -length : length;
    }

        private MoveExplanation chooseControlledTrumpLead(
            Player player, List<Card> legalMoves, GameContract contract,
            String requirement, GameMemory memory, Card highestTrump
        ) {
        Card concealedWinner = legalMoves.stream()
            .filter(card -> contract.isTrump(card, rules))
            .filter(card -> memory.isUnbeatableAgainst(card, player, memory.possibleOpponentsOf(player)))
            .min(Comparator.comparingInt(contract::getTrumpStrength))
            .orElse(highestTrump);
        String reasoning = concealedWinner.equals(highestTrump)
            ? "Soloist zieht den höchsten Trumpf " + highestTrump.shortName()
            : "Untertreibt mit sicherem Trumpf aus eigener Kartenkenntnis: "
                + concealedWinner.shortName() + "; gegnerisches Schmieren bleibt unsicher";
        return new MoveExplanation(player, concealedWinner, requirement, reasoning, true);
        }

    private MoveExplanation chooseBettelFollow(
            Player player,
            Trick trick,
            List<Card> legalMoves,
            List<Card> winningMoves,
            PlayedCard currentBest,
            GameContract contract,
            String requirement
    ) {
        boolean isDeclarer = player.equals(contract.caller());
        boolean callerAlreadyWinning = currentBest.player().equals(contract.caller());
        if (isDeclarer || callerAlreadyWinning) {
            List<Card> nonWinningMoves = legalMoves.stream()
                    .filter(card -> !canBeat(card, currentBest.card(), trick.leadCard(), contract))
                    .toList();
            if (!nonWinningMoves.isEmpty()) {
                Card safest = nonWinningMoves.stream()
                        .min(Comparator.comparingInt(Card::points)
                                .thenComparingInt(contract::getSuitStrength))
                        .orElseThrow();
                return new MoveExplanation(player, safest, requirement,
                        "Bettel: vermeidet einen Stich für den Spieler", true);
            }
        }

        List<Card> candidates = winningMoves.isEmpty() ? legalMoves : winningMoves;
        Card choice = isDeclarer
                ? candidates.stream().min(Comparator.comparingInt(contract::getSuitStrength)).orElseThrow()
                : candidates.stream().min(Comparator.comparingInt(Card::points)).orElseThrow();
        return new MoveExplanation(player, choice, requirement,
                "Bettel: versucht, die Spielerpartei zum Stichgewinn zu zwingen", true);
    }

    private MoveExplanation chooseRamschFollow(
            Player player,
            Trick trick,
            List<Card> legalMoves,
            List<Card> winningMoves,
            PlayedCard currentBest,
            GameContract contract,
            String requirement
    ) {
        List<Card> nonWinningMoves = legalMoves.stream()
                .filter(card -> !canBeat(card, currentBest.card(), trick.leadCard(), contract))
                .toList();
        List<Card> candidates = winningMoves.isEmpty() ? legalMoves : nonWinningMoves;
        Comparator<Card> priority = winningMoves.isEmpty()
                ? Comparator.comparingInt(Card::points)
                : Comparator.comparingInt(Card::points).reversed();
        Card choice = candidates.stream().min(priority).orElse(legalMoves.get(0));
        return new MoveExplanation(player, choice, requirement,
                "Ramsch: versucht, möglichst wenige Augen zu behalten", true);
    }

    private MoveExplanation chooseFollowMoveWithContext(
            Player player,
            Trick trick,
            List<Card> legalMoves,
            RufspielContract contract,
            Player partner,
            String ruleRequirement,
            DecisionContext context
    ) {
        PlayedCard currentBest = rules.evaluateTrickWinner(trick);
        boolean teammateWinning = isTeammate(player, currentBest.player(), contract, partner);
        if (teammateWinning) {
                return choosePartnerWinningFollow(player, trick, legalMoves, contract, partner, ruleRequirement,
                    new FollowContext(currentBest, context));
        }
            return chooseOpponentWinningFollow(player, trick, legalMoves, contract, ruleRequirement,
                new FollowContext(currentBest, context));
            }

            private MoveExplanation choosePartnerWinningFollow(
                Player player,
                Trick trick,
                List<Card> legalMoves,
                RufspielContract contract,
                Player partner,
                String ruleRequirement,
                FollowContext context
            ) {
            PlayedCard currentBest = context.currentBest();
            if (!useMemoryEngine) {
                return chooseBaselineSmear(player, legalMoves, contract, ruleRequirement, currentBest);
            }

            GameMemory memory = context.decision().memory();
            List<Player> remainingPlayers = context.decision().remainingPlayers();
                boolean isTrickSafe = memory.isUnbeatableAgainst(currentBest.card(), player,
                    remainingPlayers.stream().filter(remaining ->
                        !isTeammate(player, remaining, contract, partner)).toList());
            boolean acuteRuffDanger = memory.acuteRuffDangerFromRemainingOpponents(
                trick, remainingPlayers, contract, partner);
            if (isTrickSafe) {
                MoveExplanation thresholdMove = chooseThresholdSmear(
                    player, trick, legalMoves, contract, partner, ruleRequirement, memory);
                if (thresholdMove != null) {
                return thresholdMove;
                }
            }
            if (acuteRuffDanger || !isTrickSafe) {
                return chooseSafeDiscard(player, legalMoves, contract, ruleRequirement, acuteRuffDanger);
            }
            return chooseSafeSmear(player, legalMoves, contract, ruleRequirement, currentBest);
            }

            private MoveExplanation chooseBaselineSmear(
                Player player, List<Card> legalMoves, RufspielContract contract, String ruleRequirement,
                PlayedCard currentBest
            ) {
            Card highestPoints = legalMoves.stream()
                .filter(card -> !card.equals(contract.calledSau()))
                .max(Comparator.comparingInt(Card::points))
                .orElse(legalMoves.get(0));
            String action = highestPoints.points() >= 10
                ? "Schmiert " + highestPoints.points() + " Augen (" + highestPoints.shortName()
                    + "), da Teampartner " + currentBest.player().name() + " führt"
                : "Legt zu (" + highestPoints.shortName() + "), Teampartner "
                    + currentBest.player().name() + " hat den Stich";
            return RuleBook.tag("N3", new MoveExplanation(player, highestPoints, ruleRequirement, action, true));
            }

            private MoveExplanation chooseThresholdSmear(
                Player player, Trick trick, List<Card> legalMoves, RufspielContract contract,
                Player partner, String ruleRequirement, GameMemory memory
            ) {
            int teamAugen = memory.getTeamPoints(player, contract, partner);
            int trickAugen = trick.totalPoints();
            Card thresholdWinnerCard = legalMoves.stream()
                .filter(card -> !card.equals(contract.calledSau()))
                .filter(card -> teamAugen + trickAugen + card.points() >= 61)
                .max(Comparator.comparingInt(Card::points))
                .orElse(null);
            if (thresholdWinnerCard == null) {
                return null;
            }
            int finalPoints = teamAugen + trickAugen + thresholdWinnerCard.points();
            String explanation = String.format(
                "GEWINNSCHWELLE ERREICHT! Team hat bisher %d Augen + %d im Stich + %d Augen (%s) = %d Augen (>= 61) -> Sieg sofort gesichert! ('Erst gewinnen, dann nachdenken')",
                teamAugen, trickAugen, thresholdWinnerCard.points(), thresholdWinnerCard.shortName(), finalPoints);
            return RuleBook.tag("N14", new MoveExplanation(
                player, thresholdWinnerCard, ruleRequirement, explanation, true));
            }

            private MoveExplanation chooseSafeDiscard(
                Player player, List<Card> legalMoves, RufspielContract contract,
                String ruleRequirement, boolean acuteRuffDanger
            ) {
            Card cheapestSafeCard = legalMoves.stream()
                .filter(card -> !card.equals(contract.calledSau()))
                .min(Comparator.comparingInt(Card::points))
                .orElse(legalMoves.get(0));
            String reason = acuteRuffDanger
                ? "Gegner in Nachhand ist nachweislich farbfrei (akute Abstich-Gefahr!) -> Bricht Schmieren ab und wirft kleine Karte "
                    + cheapestSafeCard.shortName() + " ab"
                : "Stich nicht garantiert sicher (Gegner sitzen noch dahinter) -> Schont hohe Punkte und legt "
                    + cheapestSafeCard.shortName() + " zu";
            return RuleBook.tag(SMALLEST_CARD, new MoveExplanation(
                player, cheapestSafeCard, ruleRequirement, reason, true));
            }

            private MoveExplanation chooseSafeSmear(
                Player player, List<Card> legalMoves, RufspielContract contract,
                    String ruleRequirement, PlayedCard currentBest
            ) {
            Card bestSmear = chooseBestSmearCard(player, legalMoves, contract, rules);
            String explanation = bestSmear.points() >= 10
                ? "Schmiert " + bestSmear.points() + " Augen (" + bestSmear.shortName()
                    + ") auf sicheren Stich von Teampartner " + currentBest.player().name()
                : "Legt zu (" + bestSmear.shortName() + "), Teampartner "
                    + currentBest.player().name() + " hat den Stich sicher";
            return RuleBook.tag("N3", new MoveExplanation(player, bestSmear, ruleRequirement, explanation, true));
            }

            private MoveExplanation chooseOpponentWinningFollow(
                Player player, Trick trick, List<Card> legalMoves, RufspielContract contract,
                String ruleRequirement, FollowContext context
            ) {
            PlayedCard currentBest = context.currentBest();
            List<Card> winningMoves = legalMoves.stream()
                .filter(candidate -> canBeat(candidate, currentBest.card(), trick.leadCard()))
                .toList();
            if (winningMoves.isEmpty()) {
                return chooseOpponentDiscard(player, legalMoves, contract, ruleRequirement);
            }
            Card cheapestWinner = winningMoves.stream()
                .min(Comparator.comparingInt(Card::points)
                    .thenComparingInt(card -> rules.isTrump(card)
                        ? rules.getTrumpStrength(card)
                        : rules.getSuitStrength(card)))
                .orElse(winningMoves.get(0));
            String action = rules.isTrump(cheapestWinner) && !rules.isTrump(trick.leadCard())
                ? "Sticht mit Trumpf " + cheapestWinner.shortName() + " ein, um Stich von Gegner "
                    + currentBest.player().name() + " abzuluchsen"
                : "Übersticht " + currentBest.player().name() + " mit höherer Karte "
                    + cheapestWinner.shortName();
            return RuleBook.tag("B5.Stechen", new MoveExplanation(
                player, cheapestWinner, ruleRequirement, action, true));
            }

            private MoveExplanation chooseOpponentDiscard(
                Player player, List<Card> legalMoves, RufspielContract contract, String ruleRequirement
            ) {
            if (useMemoryEngine) {
                Card tacticalDiscard = findTacticalFreispielenDiscard(player, legalMoves, contract, rules);
                if (tacticalDiscard != null) {
                return RuleBook.tag("B8.Freispielen", new MoveExplanation(player, tacticalDiscard, ruleRequirement,
                    "Kann Stich nicht übernehmen -> wirft einzelne " + tacticalDiscard.shortName()
                        + " ab, um sich in " + tacticalDiscard.suit().displayName()
                        + " freizuspielen (künftig stechen!)", true));
                }
            }
            Card cheapestDiscard = legalMoves.stream()
                .min(Comparator.comparingInt(Card::points))
                .orElse(legalMoves.get(0));
            return RuleBook.tag(SMALLEST_CARD, new MoveExplanation(player, cheapestDiscard, ruleRequirement,
                "Kann Stich nicht übernehmen -> gibt kleine Karte " + cheapestDiscard.shortName()
                    + " ab (keine Augen an Gegner)", true));
    }

    private MoveExplanation chooseConservativeFollowMove(
            Player player,
            List<Card> legalMoves,
            RufspielContract contract,
            String ruleRequirement
    ) {
        Card cheapestCard = legalMoves.stream()
                .filter(c -> !c.equals(contract.calledSau()))
                .min(Comparator.comparingInt(Card::points))
                .orElse(legalMoves.get(0));
        return RuleBook.tag("RS14", new MoveExplanation(player, cheapestCard, ruleRequirement,
                "Nachhand-Spieler unbekannt -> schont Augen und vermeidet riskantes Schmieren mit "
                        + cheapestCard.shortName(), true));
    }

    /**
     * Evaluates the best card to smear when a teammate has a safe trick.
     */
    private Card chooseBestSmearCard(Player player, List<Card> legalMoves, RufspielContract contract, RuleEngine rules) {
        List<Card> candidates = legalMoves.stream()
                .filter(c -> !c.equals(contract.calledSau()))
                .toList();

        // 1. Look for a 10 (especially unshielded 10 without the Ace)
        Card unshielded10 = candidates.stream()
                .filter(c -> !rules.isTrump(c) && c.rank() == Rank.ZEHN)
                .filter(c -> player.hand().stream().noneMatch(held ->
                        rules.isNonTrumpSuit(held, c.suit()) && held.rank() == Rank.SAU))
                .findFirst()
                .orElse(null);
        if (unshielded10 != null) {
            return unshielded10;
        }

        // 2. Any 10 (including Trump-10)
        Card any10 = candidates.stream()
                .filter(c -> c.rank() == Rank.ZEHN)
                .findFirst()
                .orElse(null);
        if (any10 != null) {
            return any10;
        }

        // 3. Farbsau (Ace) -> smear if player has no trumps left (cannot regain lead)
        boolean hasNoTrumps = player.hand().stream().noneMatch(rules::isTrump);
        if (hasNoTrumps) {
            Card farbSau = candidates.stream()
                    .filter(c -> !rules.isTrump(c) && c.rank() == Rank.SAU)
                    .findFirst()
                    .orElse(null);
            if (farbSau != null) {
                return farbSau;
            }
        }

        // 4. Highest points among remaining legal moves (König = 4 points, or Sau)
        return candidates.stream()
                .max(Comparator.comparingInt(Card::points))
                .orElse(candidates.get(0));
    }

    /**
     * Checks whether discarding a specific card makes the player completely void in that Fehlfarbe,
     * allowing them to ruff (stechen) in subsequent tricks.
     */
    private Card findTacticalFreispielenDiscard(Player player, List<Card> legalMoves, RufspielContract contract, RuleEngine rules) {
        for (Suit suit : List.of(Suit.EICHEL, Suit.GRAS, Suit.SCHELLEN)) {
            if (suit == contract.calledSuit()) continue; // Do not discard search suit frivolously

            List<Card> suitCardsInHand = player.hand().stream()
                    .filter(c -> rules.isNonTrumpSuit(c, suit))
                    .toList();

            // If player holds exactly 1 card of this suit, and it's 0 points (7, 8, 9) and legal to play:
            if (suitCardsInHand.size() == 1) {
                Card singleCard = suitCardsInHand.get(0);
                if (singleCard.points() == 0 && legalMoves.contains(singleCard)) {
                    return singleCard;
                }
            }
        }
        return null;
    }

    private boolean canBeat(Card candidate, Card bestSoFar, Card leadCard) {
        if (rules.isTrump(candidate)) {
            if (!rules.isTrump(bestSoFar)) {
                return true;
            }
            return rules.getTrumpStrength(candidate) > rules.getTrumpStrength(bestSoFar);
        } else {
            if (rules.isTrump(bestSoFar)) {
                return false;
            }
            if (candidate.suit() != leadCard.suit()) {
                return false;
            }
            return rules.getSuitStrength(candidate) > rules.getSuitStrength(bestSoFar);
        }
    }

    private boolean canBeat(Card candidate, Card bestSoFar, Card leadCard, GameContract contract) {
        boolean candidateIsTrump = contract.isTrump(candidate, rules);
        boolean bestIsTrump = contract.isTrump(bestSoFar, rules);
        if (candidateIsTrump) {
            return !bestIsTrump || contract.getTrumpStrength(candidate) > contract.getTrumpStrength(bestSoFar);
        }
        if (bestIsTrump || candidate.suit() != leadCard.suit()) {
            return false;
        }
        return contract.getSuitStrength(candidate) > contract.getSuitStrength(bestSoFar);
    }

    private boolean isTeammate(Player p1, Player p2, RufspielContract contract, Player partner) {
        if (p1.equals(p2)) return true;
        boolean p1IsCallerTeam = p1.equals(contract.caller()) || p1.equals(partner);
        boolean p2IsCallerTeam = p2.equals(contract.caller()) || p2.equals(partner);
        return p1IsCallerTeam == p2IsCallerTeam;
    }

    private Card chooseLowestRanggleicheCard(List<Card> legalMoves, GameContract contract) {
        List<Rank> lowRankGroup = List.of(Rank.NEUN, Rank.ACHT, Rank.SIEBEN);
        for (Card card : legalMoves) {
            if (contract.isTrump(card, rules)) {
                continue;
            }
            long groupCount = legalMoves.stream()
                    .filter(candidate -> candidate.suit() == card.suit())
                    .filter(candidate -> lowRankGroup.contains(candidate.rank()))
                    .count();
            if (groupCount >= 2) {
                return legalMoves.stream()
                        .filter(candidate -> candidate.suit() == card.suit())
                        .filter(candidate -> lowRankGroup.contains(candidate.rank()))
                        .min(Comparator.comparingInt(candidate -> candidate.rank().ordinal()))
                        .orElse(null);
            }
        }
        return null;
    }
}