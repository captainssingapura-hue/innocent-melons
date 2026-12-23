package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

/**
 * A flat place that tiles are laid up in courses: where its foot's middle is, and the three ways it is said by, each
 * one long: along its foot, up it, and out of it.
 */
public record Bed(Spot foot, Spot aside, Spot up, Spot out) implements Scalar {

    /** The spot so far along the foot, so far up and so far out. */
    public Spot at(final double along, final double rising, final double off) {
        return foot.plus(aside.times(along)).plus(up.times(rising)).plus(out.times(off));
    }
}
