package melons.innocent.core.flying;

import java.util.Optional;
import java.util.OptionalDouble;

import melons.innocent.core.motion.Spot;

/**
 * What is kept in mind for whoever flies, from tick to tick: each part is had and seen to by the one way of helping
 * that needs it.
 *
 * @param there   the spot it is kept over; nowhere, where it is told to go
 * @param high    how high it is kept
 * @param heading which way it is kept pointing
 * @param goes    how fast it is kept going over the ground, whichever way it points
 * @param makes   how much faster it has to be made to go than it seemed, to its right and ahead, for what pushes it
 *                that nobody reckoned with
 */
public record Kept(Optional<Spot> there, OptionalDouble high, OptionalDouble heading, Optional<Spot> goes, Spot makes) {

    /** Nothing. */
    public Kept() {
        this(Optional.empty(), OptionalDouble.empty(), OptionalDouble.empty(), Optional.empty(), new Spot(0, 0, 0));
    }

    /** The same kept over {@code spot}, made to go so. */
    Kept over(final Optional<Spot> spot, final Spot made) {
        return new Kept(spot, high, heading, Optional.empty(), made);
    }

    /** The same kept going so, over no spot. */
    Kept going(final Spot so) {
        return new Kept(Optional.empty(), high, heading, Optional.of(so), makes);
    }

    /** The same kept so high. */
    Kept high(final OptionalDouble so) {
        return new Kept(there, so, heading, goes, makes);
    }

    /** The same kept pointing so. */
    Kept heading(final OptionalDouble so) {
        return new Kept(there, high, so, goes, makes);
    }
}
