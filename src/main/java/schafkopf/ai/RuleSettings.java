package schafkopf.ai;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Which card rules a bot uses and in which order; the defaults live in the rule books. */
public record RuleSettings(Set<String> disabled, Map<String, List<String>> order) {
    public static final RuleSettings STANDARD = new RuleSettings(Set.of(), Map.of());

    public RuleSettings {
        disabled = Set.copyOf(disabled);
        order = Map.copyOf(order);
    }

    public RuleSettings without(String... ruleIds) {
        Set<String> next = new HashSet<>(disabled);
        next.addAll(Arrays.asList(ruleIds));
        return new RuleSettings(next, order);
    }

    /** Replaces the order of one rule book; rules not listed are not used by this bot. */
    public RuleSettings withOrder(String book, List<String> ruleIds) {
        Map<String, List<String>> next = new HashMap<>(order);
        next.put(book, List.copyOf(ruleIds));
        return new RuleSettings(disabled, next);
    }

    boolean enabled(String ruleId) {
        return !disabled.contains(ruleId);
    }

    Optional<List<String>> orderOf(String book) {
        return Optional.ofNullable(order.get(book));
    }
}
