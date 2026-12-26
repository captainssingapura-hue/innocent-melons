package melons.innocent.road.standard.defaults;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

import java.util.Objects;

/**
 * What the common standard says: the last to be asked, so it has an answer for every type of carrier. One left out
 * does not compile.
 *
 * @param earth  on the ground
 * @param deck   on a deck
 * @param trench between walls
 * @param tunnel in a tunnel
 * @param <T>    what is said
 */
public record Common<T>(T earth, T deck, T trench, T tunnel) implements Scalar {

    public Common {
        Objects.requireNonNull(earth, "earth");
        Objects.requireNonNull(deck, "deck");
        Objects.requireNonNull(trench, "trench");
        Objects.requireNonNull(tunnel, "tunnel");
    }

    /** What it says for {@code on}. */
    public T on(final CarrierType on) {
        return switch (on) {
            case EARTH -> earth;
            case DECK -> deck;
            case TRENCH -> trench;
            case TUNNEL -> tunnel;
        };
    }
}
