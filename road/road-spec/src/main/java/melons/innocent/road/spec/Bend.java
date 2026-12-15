package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

/** How a section of a road bends, the same all along it: straight, or round a curve. */
public sealed interface Bend extends Scalar {

    /** How sharply, one over the radius in centimetres: above nothing to the right, below it to the left. */
    double curvature();

    /** Straight on. */
    record Straight() implements Bend {

        @Override
        public double curvature() {
            return 0;
        }
    }

    /**
     * Round a curve.
     *
     * @param radius how far the road's line is from the curve's middle, in centimetres
     * @param toward which way it turns
     */
    record Curve(double radius, Side toward) implements Bend {

        public Curve {
            Measure.INSTANCE.above(radius, "a curve's radius");
            if (toward == null) {
                throw new IllegalArgumentException("a curve turns to one side");
            }
        }

        @Override
        public double curvature() {
            return toward.sign() / radius;
        }
    }
}
