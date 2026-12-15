package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * A way that is no road of the network, passing under a road: a river, a railway. The room it needs there is asked of
 * whatever carries the road over it. In centimetres.
 *
 * @param over     what is crossed, by name, its own on its road
 * @param at       how far along the road the two lines cross
 * @param angle    the angle between them, in degrees: 90 square across
 * @param wide     how wide the way is to be kept clear, square across it
 * @param level    how high the way is: a waterway's highest water for passage
 * @param headroom how much room it needs over that
 * @param bridge   what carries the road over it
 */
public record Crossing(String over, double at, double angle, double wide, double level, double headroom,
                       Given<Carrier> bridge) implements Scalar {

    public Crossing {
        Measure.INSTANCE.named(over, "what is crossed");
        Measure.INSTANCE.least(at, "how far along it is crossed");
        Measure.INSTANCE.above(wide, "a way's width");
        Measure.INSTANCE.some(level, "a way's level");
        Measure.INSTANCE.least(headroom, "headroom");
        Objects.requireNonNull(bridge, "bridge");
        if (!(angle > 0 && angle < 180)) {
            throw new IllegalArgumentException("two ways cross at an angle between 0 and 180 degrees, not " + angle);
        }
        if (bridge.stated().filter(c -> !(c instanceof Carrier.Bridge) && !(c instanceof Carrier.Kept)).isPresent()) {
            throw new IllegalArgumentException("a road is carried over " + over + " on a bridge, not " + bridge);
        }
    }

    /**
     * How long the road goes without anything standing under it, {@code road} wide: the way's width, and as much again
     * as the road's two edges meet it apart.
     */
    public double opening(final double road) {
        final double a = Math.toRadians(angle);
        return wide / StrictMath.sin(a) + road * Math.abs(StrictMath.cos(a) / StrictMath.sin(a));
    }
}
