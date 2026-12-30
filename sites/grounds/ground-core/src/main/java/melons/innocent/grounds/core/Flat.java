package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A flat piece of the top of some ground, level or leaning, that bulges everywhere: its corners in order round it, all
 * in one plane.
 */
public record Flat(List<Spot> corners) implements Scalar {

    private static final double TOUCH = 1e-6;

    public Flat {
        final double twice = new Clip().twice(corners);
        if (corners.size() < 3 || Math.abs(twice) < TOUCH) {
            throw new IllegalArgumentException("a piece of ground that takes up nothing: " + corners);
        }
        // all go round the one way, so whoever asks which side of an edge a spot is need not ask which way that goes
        corners = List.copyOf(twice > 0 ? corners : corners.reversed());
    }

    /** The plane it is in. */
    public Plane plane() {
        final Spot first = corners.getFirst();
        Spot square = new Spot(0, 0, 0);
        for (int corner = 1; corner + 1 < corners.size(); corner++) {
            square = square.plus(corners.get(corner + 1).minus(first).cross(corners.get(corner).minus(first)));
        }
        final double byAcross = -square.across() / square.up();
        final double byAlong = -square.along() / square.up();
        return new Plane(byAcross, byAlong, first.up() - byAcross * first.across() - byAlong * first.along());
    }

    /** How far within the edge that begins at a corner a spot is, seen from over it; less than nothing, beyond it. */
    public double within(final int corner, final double across, final double along) {
        final Spot from = corners.get(corner);
        final Spot to = corners.get((corner + 1) % corners.size());
        final double x = to.across() - from.across();
        final double z = to.along() - from.along();
        return (x * (along - from.along()) - z * (across - from.across())) / Math.hypot(x, z);
    }

    /** Whether a spot is over or under it. */
    public boolean holds(final double across, final double along) {
        for (int corner = 0; corner < corners.size(); corner++) {
            if (within(corner, across, along) < -TOUCH) {
                return false;
            }
        }
        return true;
    }

    /**
     * As much of {@code other} as is over or under this, laid on this: whatever lies flat on something is in the very
     * planes that that is in. Nothing, where the two are beside each other.
     */
    public Optional<Flat> under(final Flat other) {
        final Clip clip = new Clip();
        List<Spot> left = other.corners;
        for (int corner = 0; corner < corners.size(); corner++) {
            final int side = corner;
            left = clip.part(left, spot -> within(side, spot.across(), spot.along()));
        }
        final Plane plane = plane();
        return clip.any(left) ? Optional.of(new Flat(left.stream().map(spot -> new Spot(spot.across(), plane.high(spot
                .across(), spot.along()), spot.along())).toList())) : Optional.empty();
    }

    /** The box round it. */
    public Bounds round() {
        // by hand: a land with a road in it asks this of its pieces millions of times
        final Spot first = corners.getFirst();
        double west = first.across();
        double east = west;
        double low = first.up();
        double high = low;
        double south = first.along();
        double north = south;
        for (final Spot corner : corners) {
            west = Math.min(west, corner.across());
            east = Math.max(east, corner.across());
            low = Math.min(low, corner.up());
            high = Math.max(high, corner.up());
            south = Math.min(south, corner.along());
            north = Math.max(north, corner.along());
        }
        return new Bounds(new Spot(west, low, south), new Spot(east, high, north));
    }

    /** The same from {@code corner}. */
    public Flat from(final Spot corner) {
        return new Flat(corners.stream().map(one -> one.minus(corner)).toList());
    }

    /** The faces of all that is under it down to a level, each its corners in order round it. */
    public List<List<Spot>> down(final double level) {
        return over(corners.stream().map(one -> new Spot(one.across(), level, one.along())).toList());
    }

    /** The faces of all that is under it for so far straight down. */
    public List<List<Spot>> thick(final double thick) {
        return over(corners.stream().map(one -> one.minus(new Spot(0, thick, 0))).toList());
    }

    /** The faces of all that is between it and {@code foot}, which is under it and has as many corners. */
    List<List<Spot>> downTo(final Flat foot) {
        return over(foot.corners);
    }

    private List<List<Spot>> over(final List<Spot> foot) {
        final List<List<Spot>> faces = new ArrayList<>(List.of(corners, foot));
        for (int corner = 0; corner < corners.size(); corner++) {
            final int next = (corner + 1) % corners.size();
            faces.add(List.of(corners.get(corner), corners.get(next), foot.get(next), foot.get(corner)));
        }
        return faces;
    }
}
