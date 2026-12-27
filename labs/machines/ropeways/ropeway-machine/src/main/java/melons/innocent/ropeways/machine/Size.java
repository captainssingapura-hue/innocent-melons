package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * All that a tower's own shape goes by, wherever it stands: so that towers alike in it are the same shape, worked out
 * once. Its frame is a tower's: its foot at the origin, the line running ahead.
 *
 * @param high  how high over its foot it holds the rope
 * @param gauge how far apart the rope's two sides are
 */
public record Size(double high, double gauge) implements Scalar {

    /** How far its shaft reaches to each side, and how far down into the ground, as what is met. */
    private static final double SHAFT = 45;
    private static final double DOWN = 100;

    /** Its shaft, as what is in anybody's way. */
    public Bounds shaft() {
        return new Bounds(new Spot(-SHAFT, -DOWN, -SHAFT), new Spot(SHAFT, high, SHAFT));
    }
}
