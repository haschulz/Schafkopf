package schafkopf.ai;

import schafkopf.rules.MoveExplanation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Ordered list of named card rules. The first enabled rule that proposes a card decides, and the
 * explanation starts with that rule's ID so every move can be traced back to the catalogue.
 */
public final class RuleBook<C> {
    public record Rule<C>(String id, String label, Function<C, Optional<MoveExplanation>> logic) {
    }

    private final String name;
    private final Map<String, Rule<C>> rules = new LinkedHashMap<>();

    public RuleBook(String name, List<Rule<C>> defaultOrder) {
        this.name = name;
        for (Rule<C> rule : defaultOrder) {
            if (rules.put(rule.id(), rule) != null) {
                throw new IllegalArgumentException("Regel doppelt im Regelbuch " + name + ": " + rule.id());
            }
        }
    }

    public String name() {
        return name;
    }

    public List<String> defaultOrder() {
        return List.copyOf(rules.keySet());
    }

    public String label(String ruleId) {
        return rules.get(ruleId).label();
    }

    public MoveExplanation decide(C context, RuleSettings settings) {
        for (Rule<C> rule : effectiveOrder(settings)) {
            if (!settings.enabled(rule.id())) {
                continue;
            }
            Optional<MoveExplanation> proposal = rule.logic().apply(context);
            if (proposal.isPresent()) {
                return tag(rule.id(), proposal.get());
            }
        }
        throw new IllegalStateException("Regelbuch " + name + " hat keine Karte vorgeschlagen");
    }

    private List<Rule<C>> effectiveOrder(RuleSettings settings) {
        Optional<List<String>> custom = settings.orderOf(name);
        if (custom.isEmpty()) {
            return new ArrayList<>(rules.values());
        }
        List<Rule<C>> ordered = new ArrayList<>();
        for (String id : custom.get()) {
            Rule<C> rule = rules.get(id);
            if (rule == null) {
                throw new IllegalArgumentException("Unbekannte Regel " + id + " im Regelbuch " + name);
            }
            ordered.add(rule);
        }
        return ordered;
    }

    public static MoveExplanation tag(String ruleId, MoveExplanation explanation) {
        return new MoveExplanation(explanation.player(), explanation.card(), explanation.ruleRequirement(),
                "[" + ruleId + "] " + explanation.tacticalReasoning(), explanation.isLegal());
    }
}
