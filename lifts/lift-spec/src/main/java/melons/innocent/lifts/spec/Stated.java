package melons.innocent.lifts.spec;

import java.util.Optional;

/**
 * What a building says of its lifts besides what it must: each is kept as it is said, and what is not said is derived.
 *
 * @param doors how their doors open
 * @param speed how fast they go, in centimetres a second
 */
public record Stated(Optional<Doors> doors, Optional<Double> speed) {

    /** Nothing. */
    public Stated() {
        this(Optional.empty(), Optional.empty());
    }
}
