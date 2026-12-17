package melons.innocent.lifts.spec;

import java.util.Optional;

/**
 * What a building says of its lifts besides what it must: each is kept as it is said, and what is not said is derived.
 *
 * @param doors  how their doors open
 * @param speed  how fast they go, in centimetres a second
 * @param use    what they are for; homes, where it does not say
 * @param lining what they are lined with; what goes with their use, where it does not say
 * @param opening how big a hole the building leaves at each landing; as suits the car, where it does not say
 */
public record Stated(Optional<Doors> doors, Optional<Double> speed, Optional<Use> use, Optional<Lining> lining,
                     Optional<Opening> opening) {

    /** Nothing. */
    public Stated() {
        this(Optional.empty(), Optional.empty());
    }

    /** Nothing of what they are for, nor of their lining. */
    public Stated(final Optional<Doors> doors, final Optional<Double> speed) {
        this(doors, speed, Optional.empty(), Optional.empty(), Optional.empty());
    }

    /** Nothing of the hole that is left for them. */
    public Stated(final Optional<Doors> doors, final Optional<Double> speed, final Optional<Use> use,
                  final Optional<Lining> lining) {
        this(doors, speed, use, lining, Optional.empty());
    }

    /** Only what they are for. */
    public Stated(final Use use) {
        this(Optional.empty(), Optional.empty(), Optional.of(use), Optional.empty());
    }
}
