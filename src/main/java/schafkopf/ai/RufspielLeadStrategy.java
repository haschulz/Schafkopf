package schafkopf.ai;

import schafkopf.model.Card;
import schafkopf.model.Player;
import schafkopf.model.Rank;
import schafkopf.model.RufspielContract;
import schafkopf.model.Suit;
import schafkopf.model.SuitCategory;
import schafkopf.rules.MoveExplanation;
import schafkopf.rules.RuleEngine;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class RufspielLeadStrategy {
        private record LeadContext(
                        Player player,
                        List<Card> legalMoves,
                        RufspielContract contract,
                        Player partner,
                        boolean calledSauPlayedBefore,
                        String ruleRequirement,
                        GameMemory memory
        ) {
                private boolean isCaller() {
                        return player.equals(contract.caller());
                }

                private boolean isPartner() {
                        return player.equals(partner);
                }

                private boolean isDefender() {
                        return !isCaller() && !isPartner();
                }
        }

    /** Name of the rule book; use it with {@link RuleSettings#withOrder} to reorder the rules of one bot. */
    public static final String BOOK = "RUFSPIEL_AUSSPIEL";

    private final RuleEngine rules;
    private final boolean useMemoryEngine;
    private final RuleSettings settings;
    private final RuleBook<LeadContext> leadRules;

    public RufspielLeadStrategy(RuleEngine rules, boolean useMemoryEngine) {
        this(rules, useMemoryEngine, RuleSettings.STANDARD);
    }

    public RufspielLeadStrategy(RuleEngine rules, boolean useMemoryEngine, RuleSettings settings) {
        this.rules = rules;
        this.useMemoryEngine = useMemoryEngine;
        this.settings = settings;
        this.leadRules = new RuleBook<>(BOOK, List.of(
                new RuleBook.Rule<>("RS7.Sau", "Gerufener spielt die Ruf-Sau von vorn, wenn kaum Gegnertrumpf bleibt",
                        this::choosePartnerSauLead),
                new RuleBook.Rule<>("RG1", "Gegenspieler sucht die Ruf-Sau so früh wie möglich",
                        this::chooseCalledSuitSearchLead),
                new RuleBook.Rule<>("RS7.Trumpf", "Gerufener zeigt dem Rufer den höchsten Trumpf",
                        this::choosePartnerTrumpLead),
                new RuleBook.Rule<>("RS1.Kontrolle", "Rufer zieht den höchsten noch ausstehenden Trumpf",
                        this::chooseCallerControlTrumpLead),
                new RuleBook.Rule<>("N6", "Rufer: nach dem hohen Trumpf der niedrigste, damit der Partner sich zeigt",
                        this::chooseCallerLowTrumpLead),
                new RuleBook.Rule<>("RS1", "Spieler spielt Trumpf, höchsten zuerst",
                        this::chooseCallerHighTrumpLead),
                new RuleBook.Rule<>("B1.PartnerFrei", "Farbe anspielen, in der der bekannte Partner nachweislich frei ist",
                        this::choosePartnerVoidLead),
                new RuleBook.Rule<>("RG5", "Ruffarbe frei: Farbe ohne eigene Sau anspielen (Dillig 3.4)",
                        this::chooseRuffarbeFreeSideSuitLead),
                new RuleBook.Rule<>("RG7", "Gegenspieler mit Trumpfübermacht zieht Trumpf",
                        this::chooseDefenderTrumpPowerLead),
                new RuleBook.Rule<>("N8.Sau", "Eigene Farbsau, möglichst aus kurzer Farbe",
                        this::chooseOwnSauLead),
                new RuleBook.Rule<>("N1.Fehlfarbe", "Nichtspieler spielt Farbe, nicht Trumpf",
                        this::chooseSafeDefenderLead),
                new RuleBook.Rule<>("B0.Kleinste", "Sonst die kleinste Karte",
                        context -> Optional.of(chooseFallbackLead(context)))));
    }

    public MoveExplanation chooseLeadMove(
            Player player,
            List<Card> legalMoves,
            RufspielContract contract,
            Player partner,
            boolean calledSauPlayedBefore,
            String ruleRequirement,
            GameMemory memory) {
        List<Card> moves = withoutSelfSearch(player, legalMoves, contract, calledSauPlayedBefore);
        boolean selfSearchAvoided = moves.size() != legalMoves.size();
        LeadContext context = new LeadContext(player, moves, contract, partner, calledSauPlayedBefore,
                ruleRequirement, memory);
        MoveExplanation decision = leadRules.decide(context, settings);
        if (!selfSearchAvoided) {
            return decision;
        }
        return new MoveExplanation(decision.player(), decision.card(), decision.ruleRequirement(),
                decision.tacticalReasoning() + " | RS5/N2: Rufer sucht die Ruf-Sau nicht selbst", decision.isLegal());
    }

    /** RS5/N2 is a rule of thumb: the caller keeps the called suit unless he holds three or more of it. */
    private List<Card> withoutSelfSearch(
            Player player, List<Card> legalMoves, RufspielContract contract, boolean calledSauPlayedBefore) {
        if (!settings.enabled("RS5") || !player.equals(contract.caller()) || calledSauPlayedBefore) {
            return legalMoves;
        }
        long calledSuitCards = player.hand().stream()
                .filter(card -> rules.isNonTrumpSuit(card, contract.calledSuit())).count();
        if (calledSuitCards >= 3) {
            return legalMoves;
        }
        List<Card> others = legalMoves.stream()
                .filter(card -> !rules.isNonTrumpSuit(card, contract.calledSuit())).toList();
        return others.isEmpty() ? legalMoves : others;
    }


    private Optional<MoveExplanation> choosePartnerSauLead(LeadContext context) {
        if (!context.isPartner() || !context.legalMoves().contains(context.contract().calledSau())) {
            return Optional.empty();
        }

        int remainingTrumps = context.memory().remainingTrumpsCount();
        long ownTrumps = context.player().hand().stream().filter(rules::isTrump).count();
        boolean lateGame = remainingTrumps - ownTrumps <= 0;
        boolean verySafeOnTrumps = remainingTrumps <= 4;
        if (!lateGame && !verySafeOnTrumps) {
            return Optional.empty();
        }

        return Optional.of(new MoveExplanation(
                context.player(),
                context.contract().calledSau(),
                context.ruleRequirement(),
                "Mitspieler spielt die gerufene Sau von vorn an (spätes Spiel / Gegner kaum Trumpf): Stich sicher einholen",
                true));
    }

    private Optional<MoveExplanation> chooseCalledSuitSearchLead(LeadContext context) {
        if (!context.isDefender() || context.calledSauPlayedBefore()) {
            return Optional.empty();
        }

        return context.legalMoves().stream()
                .filter(card -> rules.isNonTrumpSuit(card, context.contract().calledSuit()))
                .min(Comparator.comparingInt(Card::points))
                .map(card -> new MoveExplanation(
                        context.player(),
                        card,
                        context.ruleRequirement(),
                        "Nicht-Spieler sucht die Ruf-Sau mit " + card.shortName()
                                + ", um Klarheit zu schaffen und die Partnerschaft aufzudecken",
                        true));
    }

    private List<Card> leadTrumps(LeadContext context) {
        if (!context.isCaller() && !context.isPartner()) {
            return List.of();
        }
        return context.legalMoves().stream().filter(rules::isTrump).toList();
    }

    private Card highestOf(List<Card> trumps) {
        return trumps.stream().max(Comparator.comparingInt(rules::getTrumpStrength)).orElse(null);
    }

    private Optional<MoveExplanation> choosePartnerTrumpLead(LeadContext context) {
        List<Card> trumps = leadTrumps(context);
        if (trumps.isEmpty() || !context.isPartner()) {
            return Optional.empty();
        }
        Card highestTrump = highestOf(trumps);
        return Optional.of(new MoveExplanation(context.player(), highestTrump, context.ruleRequirement(),
                "Zeigt dem Rufer den höchsten eigenen Trumpf: " + highestTrump.shortName()
                        + "; Signalkonvention, keine Garantie über fremde Hände", true));
    }

    private Optional<MoveExplanation> chooseCallerControlTrumpLead(LeadContext context) {
        List<Card> trumps = leadTrumps(context);
        if (trumps.isEmpty() || !context.isCaller()) {
            return Optional.empty();
        }
        Card highestTrump = highestOf(trumps);
        if (!useMemoryEngine || !context.memory().isHighestRemainingTrump(highestTrump)) {
            return Optional.empty();
        }
        return Optional.of(new MoveExplanation(
                context.player(),
                highestTrump,
                context.ruleRequirement(),
                "Zieht höchsten verbliebenen Trumpf (" + highestTrump.shortName()
                        + ") von vorn: Volle Kontrolle & zieht Trümpfe",
                true));
    }

    private Optional<MoveExplanation> chooseCallerLowTrumpLead(LeadContext context) {
        List<Card> trumps = leadTrumps(context);
        if (trumps.isEmpty() || !context.isCaller() || !useMemoryEngine) {
            return Optional.empty();
        }
        int remainingTrumps = context.memory().remainingTrumpsCount();
        if (trumps.size() < 2 || remainingTrumps <= trumps.size()) {
            return Optional.empty();
        }
        Card smallTrump = trumps.stream()
                .min(Comparator.comparingInt(rules::getTrumpStrength))
                .orElse(trumps.get(0));
        return Optional.of(new MoveExplanation(
                context.player(),
                smallTrump,
                context.ruleRequirement(),
                "Rufer spielt kleinen Trumpf (" + smallTrump.shortName()
                        + ") von vorn: Signal an Partner ('Zeig deine Muskeln'), mit hohem Trumpf zu stechen",
                true));
    }

    private Optional<MoveExplanation> chooseCallerHighTrumpLead(LeadContext context) {
        List<Card> trumps = leadTrumps(context);
        if (trumps.isEmpty() || !context.isCaller()) {
            return Optional.empty();
        }
        Card highestTrump = highestOf(trumps);
        return Optional.of(new MoveExplanation(
                context.player(),
                highestTrump,
                context.ruleRequirement(),
                "Rufer zieht Trumpf an (" + highestTrump.shortName()
                        + "), um den Gegnern die Trümpfe zu ziehen",
                true));
    }


    private Optional<MoveExplanation> choosePartnerVoidLead(LeadContext context) {
        if (!useMemoryEngine) {
            return Optional.empty();
        }

                Player knownTeammate = null;
                if (context.isCaller()) {
                        knownTeammate = context.partner();
                } else if (context.isPartner()) {
                        knownTeammate = context.contract().caller();
                }
        if (knownTeammate == null) {
            return Optional.empty();
        }

        for (Suit suit : List.of(Suit.EICHEL, Suit.GRAS, Suit.SCHELLEN)) {
            Optional<MoveExplanation> decision = choosePartnerVoidLeadInSuit(context, knownTeammate, suit);
            if (decision.isPresent()) {
                return decision;
            }
        }
        return Optional.empty();
    }

    private Optional<MoveExplanation> choosePartnerVoidLeadInSuit(
            LeadContext context,
            Player knownTeammate,
            Suit suit
    ) {
        SuitCategory category = SuitCategory.fromSuit(suit);
        if (!context.memory().isDefiniteVoid(knownTeammate, category)
                || context.memory().isDefiniteVoid(knownTeammate, SuitCategory.TRUMP)) {
            return Optional.empty();
        }

        Card suitSau = new Card(suit, Rank.SAU);
        if (!context.memory().isCardPlayed(suitSau) && !context.player().hasCard(suitSau)) {
            List<Player> possibleHolders = context.memory().getPossibleHolders(suitSau, context.player());
            boolean heldByOpponent = !possibleHolders.isEmpty()
                    && possibleHolders.stream().allMatch(player ->
                            !isTeammate(player, context.player(), context.contract(), context.partner()));
            Card smallLead = lowestCardInSuit(context.legalMoves(), suit);
            if (smallLead != null && heldByOpponent) {
                String holderDescription = possibleHolders.size() == 1
                        ? possibleHolders.get(0).name()
                        : "Gegner";
                return Optional.of(new MoveExplanation(
                        context.player(),
                        smallLead,
                        context.ruleRequirement(),
                        String.format(
                                "Treibt mit %s die gegnerische %s-Sau heraus (liegt sicher bei %s): Partner %s ist farbfrei und sticht sie mit Trumpf ab!",
                                smallLead.shortName(), suit.displayName(), holderDescription, knownTeammate.name()),
                        true));
            }
        }

        Card leadSuitCard = lowestCardInSuit(context.legalMoves(), suit);
        if (leadSuitCard == null) {
            return Optional.empty();
        }
        return Optional.of(new MoveExplanation(
                context.player(),
                leadSuitCard,
                context.ruleRequirement(),
                "Spielt " + leadSuitCard.shortName() + " an: Partner " + knownTeammate.name()
                        + " ist nachweislich " + suit.displayName()
                        + "-frei und kann mit Trumpf billig einstechen!",
                true));
    }

    private Card lowestCardInSuit(List<Card> cards, Suit suit) {
        return cards.stream()
                .filter(card -> rules.isNonTrumpSuit(card, suit))
                .min(Comparator.comparingInt(Card::points))
                .orElse(null);
    }

    private Optional<MoveExplanation> chooseDefenderTrumpPowerLead(LeadContext context) {
        long trumpCount = context.player().hand().stream().filter(rules::isTrump).count();
        if (!context.isDefender() || trumpCount < 4) {
            return Optional.empty();
        }

        return context.legalMoves().stream()
                .filter(rules::isTrump)
                .max(Comparator.comparingInt(rules::getTrumpStrength))
                .filter(card -> rules.getTrumpStrength(card) >= 10)
                .map(card -> new MoveExplanation(
                        context.player(),
                        card,
                        context.ruleRequirement(),
                        "Gegenspieler hat Trumpfübermacht (" + trumpCount
                                + " Trümpfe) und übernimmt das Spiel: Zieht Trumpf an!",
                        true));
    }

    private Optional<MoveExplanation> chooseOwnSauLead(LeadContext context) {
        return context.legalMoves().stream()
                .filter(card -> !rules.isTrump(card) && card.rank() == Rank.SAU)
                .min(Comparator.comparingLong(card -> context.player().hand().stream()
                        .filter(held -> held.suit() == card.suit() && !rules.isTrump(held)).count()))
                .map(card -> new MoveExplanation(
                        context.player(),
                        card,
                        context.ruleRequirement(),
                        "Spielt eigene Farbsau von vorn an (" + card.shortName()
                                + "), kurze Farbe als Heuristik; Abstich bleibt möglich",
                        true));
    }

    private Optional<MoveExplanation> chooseSafeDefenderLead(LeadContext context) {
        if (!context.isDefender()) {
            return Optional.empty();
        }

        return context.legalMoves().stream()
                .filter(card -> !rules.isTrump(card))
                .min(Comparator.comparingLong((Card card) -> leadLengthPreference(context, card))
                        .thenComparingInt(Card::points))
                .map(card -> new MoveExplanation(
                        context.player(),
                        card,
                        context.ruleRequirement(),
                        "Nicht-Spieler meidet Trumpf und eröffnet mit Fehlfarbe " + card.shortName(),
                        true));
    }

    private MoveExplanation chooseFallbackLead(LeadContext context) {
        Card lowest = context.legalMoves().stream()
                .min(Comparator.comparingInt(Card::points))
                .orElse(context.legalMoves().get(0));
        return new MoveExplanation(
                context.player(),
                lowest,
                context.ruleRequirement(),
                "Eröffnet mit kleiner Karte " + lowest.shortName(),
                true);
    }

        private long leadLengthPreference(LeadContext context, Card card) {
                long length = context.player().hand().stream()
                                .filter(held -> held.suit() == card.suit() && !rules.isTrump(held)).count();
                return context.memory().distanceAfter(context.player(), context.contract().caller()) == 1 ? -length : length;
        }

    private boolean isTeammate(
            Player p1,
            Player p2,
            RufspielContract contract,
            Player partner) {
        if (p1.equals(p2))
            return true;

        boolean p1IsCallerTeam = p1.equals(contract.caller()) || p1.equals(partner);
        boolean p2IsCallerTeam = p2.equals(contract.caller()) || p2.equals(partner);

        return p1IsCallerTeam == p2IsCallerTeam;
    }

    private Optional<MoveExplanation> chooseRuffarbeFreeSideSuitLead(LeadContext context) {
        if (!context.isDefender()) {
            return Optional.empty();
        }

        boolean ruffarbeFree = context.player().hand().stream()
                .noneMatch(card -> rules.isNonTrumpSuit(card, context.contract().calledSuit()));
        if (!ruffarbeFree) {
            return Optional.empty();
        }

        Card candidate = context.legalMoves().stream()
                .filter(card -> !rules.isTrump(card))
                .filter(card -> context.player().hand().stream()
                        .noneMatch(held -> held.suit() == card.suit() && held.rank() == Rank.SAU))
                .min(Comparator.comparingInt(Card::points)
                        .thenComparingInt(card -> (int) context.player().hand().stream()
                                .filter(held -> held.suit() == card.suit()
                                        && rules.isNonTrumpSuit(held, card.suit())).count())
                        .thenComparingInt(rules::getSuitStrength))
                .orElse(null);
        if (candidate == null) {
            return Optional.empty();
        }

        return Optional.of(new MoveExplanation(
                context.player(),
                candidate,
                context.ruleRequirement(),
                "Nichtspieler ist die Ruffarbe frei und spielt eine Farbe an, deren Sau er nicht hat: "
                        + candidate.shortName() + "; ein Partner kann den Stich übernehmen und suchen",
                true));
    }
}