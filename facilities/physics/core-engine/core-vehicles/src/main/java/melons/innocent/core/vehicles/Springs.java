package melons.innocent.core.vehicles;

import java.util.Optional;

/**
 * How an axle's wheels are held to the vehicle, and how far they may go: in metres and newtons.
 *
 * @param hung how they are held
 * @param rate how stiff the spring of either side is, at the wheel, newtons a metre; nought where it has none
 * @param bar  how stiff its anti-roll bar is, newton metres a radian of roll; nought where it has none
 * @param up   how far a wheel can rise from where it stands
 * @param down and how far it can fall
 * @param dampers how they are kept from bouncing, where that is not as the whole vehicle's {@link Handling} says
 */
public record Springs(Hung hung, double rate, double bar, double up, double down, Optional<Dampers> dampers) {

    /** How an axle's wheels are held. */
    public enum Hung {
        /** Each by itself: one goes up and the other does not. */
        APART,
        /** Both on one beam, sprung: as one goes up the other leans. */
        TOGETHER,
        /** Both on one beam that rocks about its middle, and has no springs. */
        ROCKING,
        /** Fixed: nothing gives but the tyres. */
        FIXED
    }

    public Springs {
        if (!(rate >= 0 && bar >= 0 && up >= 0 && down >= 0) || hung == null) {
            throw new IllegalArgumentException("springs are some way stiff and go some way: " + rate + ", " + bar + ", "
                    + up + ", " + down);
        }
    }

    /** Those damped as the whole vehicle is. */
    public Springs(final Hung hung, final double rate, final double bar, final double up, final double down) {
        this(hung, rate, bar, up, down, Optional.empty());
    }

    /** The same, as stiff as that. */
    public Springs stiff(final double wheel, final double roll) {
        return new Springs(hung, wheel, roll, up, down, dampers);
    }

    /** The same on dampers of its own. */
    public Springs on(final Dampers own) {
        return new Springs(hung, rate, bar, up, down, Optional.of(own));
    }
}
