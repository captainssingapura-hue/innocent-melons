package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.climate.Location;

import java.util.stream.DoubleStream;

/**
 * A small lake that no map has the shore of: a bowl as long and as wide as is said of it.
 *
 * @param name    what it is called
 * @param middle  where it is
 * @param length  how long it is, in metres
 * @param width   how wide it is across that, in metres
 * @param way     which way its length lies, in degrees from north
 * @param surface how high its water stands, in metres over the sea
 * @param deepest how deep it is at its deepest, in metres
 */
public record Tarn(String name, Location middle, double length, double width, double way, double surface,
                   double deepest) implements Scalar {

    public Tarn {
        if (name == null || middle == null || !DoubleStream.of(length, width, way, surface, deepest).allMatch(
                Double::isFinite) || length <= 0 || width <= 0 || deepest <= 0) {
            throw new IllegalArgumentException("no lake is " + length + " m by " + width + " m and " + deepest
                    + " m deep");
        }
    }
}
