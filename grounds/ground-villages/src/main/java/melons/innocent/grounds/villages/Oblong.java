package melons.innocent.grounds.villages;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

import java.util.ArrayList;
import java.util.List;

/**
 * An oblong of ground, turned any way: where its middle is, the two ways it lies by, each one long and level, and how
 * far it reaches along each, either way. How high it is, is nothing to it.
 */
public record Oblong(Spot middle, Spot right, Spot ahead, double wide, double deep) {

    /** From {@code least} to {@code most} across and along in the frame {@code stands}. */
    Oblong(final Frame stands, final Spot least, final Spot most) {
        this(stands.outward(least.plus(most).times(0.5)), stands.turned().turned(new Spot(1, 0, 0)), stands.turned()
                .turned(new Spot(0, 0, 1)), (most.across() - least.across()) / 2, (most.along() - least.along()) / 2);
    }

    /** Lying as the land does, so far from its middle each way. */
    public Oblong(final double across, final double along, final double wide, final double deep) {
        this(new Spot(across, 0, along), new Spot(1, 0, 0), new Spot(0, 0, 1), wide, deep);
    }

    /** How far off it a spot is, on the level: nothing, on it. */
    public double off(final Spot spot) {
        final Spot from = spot.minus(middle);
        return Math.hypot(Math.max(0, Math.abs(along(from, right)) - wide), Math.max(0, Math.abs(along(from, ahead))
                - deep));
    }

    /** How far from its middle its corners are. */
    double reach() {
        return Math.hypot(wide, deep);
    }

    /** Whether there is less than {@code room} between it and {@code other}. */
    public boolean meets(final Oblong other, final double room) {
        final Spot between = other.middle.minus(middle);
        for (final Spot way : List.of(right, ahead, other.right, other.ahead)) {
            if (Math.abs(along(between, way)) >= half(way) + other.half(way) + room) {
                return false;
            }
        }
        return true;
    }

    /** How far it reaches from its middle along a way, one long. */
    private double half(final Spot way) {
        return wide * Math.abs(along(right, way)) + deep * Math.abs(along(ahead, way));
    }

    private double along(final Spot from, final Spot way) {
        return from.across() * way.across() + from.along() * way.along();
    }

    /** Spots all over it, its edges among them, no two beside each other further apart than {@code apart}. */
    public List<Spot> spots(final double apart) {
        final int columns = (int) Math.ceil(2 * wide / apart);
        final int rows = (int) Math.ceil(2 * deep / apart);
        final List<Spot> all = new ArrayList<>();
        for (int row = 0; row <= rows; row++) {
            for (int column = 0; column <= columns; column++) {
                all.add(middle.plus(right.times(wide * (2.0 * column / columns - 1))).plus(ahead.times(deep * (2.0 * row
                        / rows - 1))));
            }
        }
        return all;
    }
}
