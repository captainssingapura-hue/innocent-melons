package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Flat pieces that bulge everywhere parted along straight lines, as they are seen from over them. */
public record Clip() {

    /** How far two edges may be apart and still be one, in centimetres. */
    private static final double TOUCH = 1e-7;
    /** Twice the least a piece takes up to be one, in square centimetres. */
    private static final double AREA = 1e-3;

    /** As much of a flat piece as is on the side where {@code side} is over nothing. */
    public List<Spot> part(final List<Spot> corners, final ToDoubleFunction<Spot> side) {
        final List<Spot> part = new ArrayList<>();
        for (int corner = 0; corner < corners.size(); corner++) {
            final Spot here = corners.get(corner);
            final Spot next = corners.get((corner + 1) % corners.size());
            final double one = side.applyAsDouble(here);
            final double other = side.applyAsDouble(next);
            // a corner on the line itself is of both sides, or what is beyond it would be lost
            if (one >= -TOUCH) {
                part.add(here);
            }
            if (one > TOUCH && other < -TOUCH || one < -TOUCH && other > TOUCH) {
                part.add(here.plus(next.minus(here).times(one / (one - other))));
            }
        }
        return part;
    }

    /** Whether there is anything of a piece, seen from over it: more than a hair's breadth of a line. */
    public boolean any(final List<Spot> corners) {
        return Math.abs(twice(corners)) > AREA;
    }

    /** Twice what a piece takes up seen from over it; less than nothing, where its corners go round the other way. */
    double twice(final List<Spot> corners) {
        double twice = 0;
        for (int corner = 0; corner < corners.size(); corner++) {
            final Spot here = corners.get(corner);
            final Spot next = corners.get((corner + 1) % corners.size());
            twice += here.across() * next.along() - next.across() * here.along();
        }
        return twice;
    }
}
