package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

/**
 * One tile where it lies: on which bed, hollow side up or down, in which column and course, and there how far aside
 * its middle line is, how far up its lower end, how high the middle of its arc is over the bed at its upper end, and
 * how it is tilted, its lower end the higher off the bed. A spot of it is said by how far round its arc it is, how far
 * up its length and how far into its clay from the hollow face.
 */
public record LaidTile(Arc arc, Bed bed, int on, boolean hollow, int column, int course, double aside, double low,
                       double middle, double tilt) implements Scalar {

    /** How long a tile is. */
    public double length() {
        return arc.tile().length();
    }

    /** The spot {@code round} its arc, {@code up} its length and {@code into} its clay. */
    public Spot at(final double round, final double up, final double into) {
        final double far = arc.inner() + into;
        return put(aside + far * Math.sin(round), up, middle + (hollow ? -far : far) * Math.cos(round));
    }

    /** The way straight out of its arc's middle, {@code round} the arc: which its face that is not hollow faces. */
    public Spot outward(final double round) {
        final double off = hollow ? -Math.cos(round) : Math.cos(round);
        return bed.aside().times(Math.sin(round)).plus(bed.up().times(off * Math.sin(tilt))).plus(bed.out().times(off
                * Math.cos(tilt)));
    }

    /** The way its lower end faces. */
    public Spot downward() {
        return bed.up().times(-Math.cos(tilt)).plus(bed.out().times(Math.sin(tilt)));
    }

    private Spot put(final double side, final double up, final double off) {
        return bed.at(side, low + up * Math.cos(tilt) + off * Math.sin(tilt), (length() - up) * Math.sin(tilt) + off
                * Math.cos(tilt));
    }

    /** How deep in its clay {@code spot} is, the shortest way out: less than nothing, outside it. */
    public double deep(final Spot spot) {
        final Spot from = spot.minus(bed.foot());
        final double rising = from.dot(bed.up()) - low;
        final double out = from.dot(bed.out()) - length() * Math.sin(tilt);
        final double up = rising * Math.cos(tilt) - out * Math.sin(tilt);
        final double off = rising * Math.sin(tilt) + out * Math.cos(tilt) - middle;
        final double side = from.dot(bed.aside()) - aside;
        final double far = Math.hypot(side, off);
        final double round = Math.abs(Math.atan2(side, hollow ? -off : off));
        return Math.min(Math.min(Math.min(far - arc.inner(), arc.outer() - far), (arc.half() - round) * far),
                Math.min(up, length() - up));
    }
}
