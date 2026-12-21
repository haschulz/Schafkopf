package schafkopf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import schafkopf.model.Card;
import schafkopf.model.Rank;
import schafkopf.model.Suit;

/** Reads hands written like the scenario files: "Eichel-Ober, Herz-10, Gras-König". */
public final class TestKarten {
    private TestKarten() {
    }

    public static List<Card> karten(String text) {
        List<Card> karten = new ArrayList<>();
        for (String name : text.split(",")) {
            String[] parts = name.strip().split("-");
            Suit farbe = Arrays.stream(Suit.values())
                    .filter(value -> value.displayName().equals(parts[0])).findFirst().orElseThrow();
            Rank rang = Arrays.stream(Rank.values())
                    .filter(value -> value.displayName().equals(parts[1])).findFirst().orElseThrow();
            karten.add(new Card(farbe, rang));
        }
        return karten;
    }
}
