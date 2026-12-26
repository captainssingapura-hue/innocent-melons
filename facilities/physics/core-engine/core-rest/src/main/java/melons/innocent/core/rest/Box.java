package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Shapes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A box, the first shape a thing in the world at rest may have, and the first the core engine reckons with of the
 * shapes physics knows: so far across, so far up and so far along, in centimetres, about its own middle.
 *
 * @param across how far across it is, side to side
 * @param up     how high it is
 * @param along  how far along it is
 */
public record Box(double across, double up, double along) implements ShapeImpl<Shapes.Box> {

    /** How far over a face a spot may be and still count as on it, in centimetres. */
    private static final double OVER = 2;

    /** How much of a face must be turned upward for it to be a surface at all, of one. */
    private static final double UPWARD = 0.02;

    public Box {
        if (!(across > 0) || !(up > 0) || !(along > 0)) {
            throw new IllegalArgumentException("a box of some size each way: " + across + ", " + up + ", " + along);
        }
    }

    @Override
    public Shapes.Box kind() {
        return new Shapes.Box();
    }

    /** How far its faces are from its middle, each way. */
    public Spot half() {
        return new Spot(across / 2, up / 2, along / 2);
    }

    /** Its eight corners from its middle, as it was made. */
    public List<Spot> corners() {
        final List<Spot> corners = new ArrayList<>();
        for (int corner = 0; corner < 8; corner++) {
            corners.add(new Spot((corner & 1) == 0 ? -across / 2 : across / 2,
                    (corner & 2) == 0 ? -up / 2 : up / 2, (corner & 4) == 0 ? -along / 2 : along / 2));
        }
        return corners;
    }

    @Override
    public double room() {
        return across * up * along / 1_000_000;
    }

    @Override
    public double reaches() {
        return half().length();
    }

    @Override
    public double turnsHard(final Spot along, final double kilograms) {
        final double twelfth = kilograms / 12;
        return twelfth * (up * up + this.along * this.along) * along.across() * along.across()
                + twelfth * (across * across + this.along * this.along) * along.up() * along.up()
                + twelfth * (across * across + up * up) * along.along() * along.along();
    }

    @Override
    public Optional<Within> within(final Spot spot) {
        final Spot half = half();
        Optional<Within> nearest = Optional.empty();
        for (final Spot way : List.of(new Spot(1, 0, 0), new Spot(0, 1, 0), new Spot(0, 0, 1))) {
            final double along = spot.dot(way);
            final double deep = way.dot(half) - Math.abs(along);
            if (deep <= 0) {
                return Optional.empty();
            }
            if (nearest.isEmpty() || deep < nearest.get().deep()) {
                nearest = Optional.of(new Within(deep, along < 0 ? way.times(-1) : way));
            }
        }
        return nearest;
    }

    /** Its faces that are turned at all upward, each as far as it goes: the nearest under the spot. */
    @Override
    public Optional<Topped> under(final Spot spot, final Spot down, final double reach) {
        Optional<Topped> nearest = Optional.empty();
        for (final Spot faces : List.of(new Spot(1, 0, 0), new Spot(-1, 0, 0), new Spot(0, 1, 0),
                new Spot(0, -1, 0), new Spot(0, 0, 1), new Spot(0, 0, -1))) {
            final Optional<Topped> met = faced(spot, down, reach, faces);
            if (met.isPresent() && (nearest.isEmpty() || met.get().below() < nearest.get().below())) {
                nearest = met;
            }
        }
        return nearest;
    }

    /** The face of it facing as {@code faces} says, under {@code spot}: none where it is not turned upward. */
    private Optional<Topped> faced(final Spot spot, final Spot down, final double reach, final Spot faces) {
        final double against = -down.dot(faces);
        if (against < UPWARD) {
            return Optional.empty();
        }
        final Spot half = half();
        final double below = (spot.dot(faces) - Math.abs(faces.dot(half))) / against;
        final Spot at = spot.plus(down.times(below));
        double within = Double.POSITIVE_INFINITY;
        for (final Spot way : List.of(new Spot(1, 0, 0), new Spot(0, 1, 0), new Spot(0, 0, 1))) {
            if (Math.abs(way.dot(faces)) < 0.5) {
                within = Math.min(within, Math.abs(way.dot(half)) - Math.abs(at.dot(way)));
            }
        }
        return below < -OVER || below > reach || within < 0 ? Optional.empty()
                : Optional.of(new Topped(at, faces, within, below));
    }
}
