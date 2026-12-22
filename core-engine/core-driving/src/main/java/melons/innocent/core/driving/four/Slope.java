package melons.innocent.core.driving.four;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Lie;

/**
 * How a road slopes under a car: how steeply it climbs and how steeply it falls across to the right, as angles; and
 * how its climb turns over along it, the climb a span ahead less the climb a span behind over the way between, which
 * is below nought over a crest and above it in a dip. In radians and metres.
 *
 * @param climb how steeply it climbs
 * @param bank  how steeply it falls across to the right
 * @param crest how fast its climb grows along it, radians a metre: below nought over a crest
 */
public record Slope(double climb, double bank, double crest) {

    /** {@code course} so far {@code along} it, its climb's turning over looked at {@code span} ahead and behind. */
    public Slope(final Course course, final double along, final double span) {
        final Lie here = course.at(along);
        final double ahead = Math.min(course.length(), along + span);
        final double behind = Math.max(0, along - span);
        this(Math.atan(here.climb()), Math.atan(here.tilt()), ahead > behind ? (Math.atan(course.at(ahead).climb())
                - Math.atan(course.at(behind).climb())) / (ahead - behind) : 0);
    }

    /** How hard the world pulls it back along the road, {@code pull} being the world's: below nought going down. */
    public double back(final double pull) {
        return pull * Math.sin(climb);
    }

    /** How hard the world presses it on the road, standing. */
    public double pressing(final double pull) {
        return pull * Math.cos(climb) * Math.cos(bank);
    }

    /** How hard the world pulls it across the road to the right, toward its low side. */
    public double down(final double pull) {
        return pull * Math.cos(climb) * Math.sin(bank);
    }
}
