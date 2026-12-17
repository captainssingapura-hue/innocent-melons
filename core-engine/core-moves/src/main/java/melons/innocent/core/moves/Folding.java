package melons.innocent.core.moves;

import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Hovering;

import java.util.Optional;

/**
 * A robot dog with folding propellers, as one tick leaves it.
 *
 * @param on      it on its feet or falling; as it was when it last was, while it flies
 * @param air     it held up by its propellers, while it flies
 * @param arms    its arms
 * @param gear    which of its speeds it flies at, 0 the slowest
 * @param cramped whether it was last asked to spread its arms where there is no room to
 */
public record Folding(OnFours on, Optional<Hovering> air, Arms arms, int gear, boolean cramped) {

    /** On its feet or falling, its arms folded, in the second of its gears. */
    public Folding(final OnFours on) {
        this(on, Optional.empty(), new Arms(), 1, false);
    }

    /** It carried along by what it is on; as it is, where it flies. */
    public Folding carried(final Carried by) {
        return flying() ? this : new Folding(on.carried(by), air, arms, gear, cramped);
    }

    /** Whether its propellers hold it up. */
    public boolean flying() {
        return air.isPresent();
    }

    /** The spot under its middle. */
    public Spot feet() {
        return air.map(Hovering::feet).orElse(on.middle());
    }

    /** Which way it faces, in degrees. */
    public double yaw() {
        return air.map(Hovering::yaw).orElse(on.yaw());
    }

    /** How it goes, every way. */
    public Spot going() {
        return air.map(Hovering::going).orElse(new Spot(on.going().across(),
                on.falling() ? Math.min(on.front().up(), on.rear().up()) : 0, on.going().along()));
    }
}
