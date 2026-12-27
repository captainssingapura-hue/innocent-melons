package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

/**
 * The two ends of a line, which is straight between them seen from above.
 *
 * @param lower the lower station's wheel's middle on the ground: across, up and along, in centimetres
 * @param upper the upper one's
 */
public record Ends(Spot lower, Spot upper) implements Scalar {

    /** How long the line is over the ground, wheel to wheel. */
    public double length() {
        return Math.hypot(upper.across() - lower.across(), upper.along() - lower.along());
    }

    /** Which way it goes over the ground, as a unit. */
    public Spot goes() {
        return new Spot(upper.across() - lower.across(), 0, upper.along() - lower.along()).unit();
    }

    /** The spot so far along it, seen from above: as high as its lower end, whatever the land is there. */
    public Spot over(final double far) {
        return lower.plus(goes().times(far));
    }
}
