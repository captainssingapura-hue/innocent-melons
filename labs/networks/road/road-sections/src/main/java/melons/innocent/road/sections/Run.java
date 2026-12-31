package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;

/**
 * How a road goes on from where it comes into a section to where it leaves it: how far, and what it has come to there.
 * Its bend and its slope change evenly all the way; so does its fall, but that it begins and ends changing gently, so
 * that both its edges leave as steep as they go on, unless it is said to be changing there already. At a fork it is
 * told along the edge that nothing leaves or joins.
 *
 * @param length how far it goes, in centimetres
 * @param bend   how sharply it bends where it leaves, to the right
 * @param slope  how it rises there
 * @param fall   how it falls across there, to the right
 * @param going  how fast its fall is changing where it comes in, in percent for each centimetre
 * @param ending and where it leaves
 */
public record Run(double length, Curvature bend, Grade slope, Crossfall fall, double going, double ending)
        implements Scalar {

    public Run {
        if (!(length > 0) || !Double.isFinite(length)) {
            throw new IllegalArgumentException("a road goes on some way, not " + length);
        }
    }

    /** One whose fall changes from rest to rest. */
    public Run(final double length, final Curvature bend, final Grade slope, final Crossfall fall) {
        this(length, bend, slope, fall, 0, 0);
    }
}
