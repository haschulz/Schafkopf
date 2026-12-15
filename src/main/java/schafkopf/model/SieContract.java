package schafkopf.model;

import java.util.Objects;

/** Automatically won solo contract when the caller holds every Ober and Unter. */
public final class SieContract implements GameContract {
    private final Player caller;

    public SieContract(Player caller) {
        this.caller = Objects.requireNonNull(caller, "Caller must not be null");
        if (!canAnnounce(caller)) {
            throw new IllegalArgumentException("Sie requires all four Ober and all four Unter");
        }
    }

    public static boolean canAnnounce(Player player) {
        if (player == null || player.hand().size() != 8) {
            return false;
        }
        for (Suit suit : Suit.values()) {
            if (!player.hasCard(new Card(suit, Rank.OBER))
                    || !player.hasCard(new Card(suit, Rank.UNTER))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Player caller() {
        return caller;
    }

    @Override
    public GameType gameType() {
        return GameType.SIE;
    }

    @Override
    public boolean isTrump(Card card, schafkopf.rules.RuleEngine rules) {
        return card.rank() == Rank.OBER || card.rank() == Rank.UNTER;
    }

    @Override
    public int getTrumpStrength(Card card) {
        if (!isTrump(card, null)) {
            return -1;
        }
        return StandardTrumpStrength.of(card);
    }

    @Override
    public int getSuitStrength(Card card) {
        return isTrump(card, null) ? -1 : StandardTrumpStrength.suitStrength(card);
    }

    @Override
    public String displayName() {
        return "Sie";
    }
}