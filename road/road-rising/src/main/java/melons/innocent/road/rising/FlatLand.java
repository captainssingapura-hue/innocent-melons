package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Elevation;

import java.util.OptionalDouble;

/** Land as flat as a table, where heights are told from, with no water on it: until there is any other. */
public record FlatLand() implements Datum, StatelessFunctionalObject {

    @Override
    public OptionalDouble height(final Elevation.Level level, final double x, final double z) {
        return level == Elevation.Level.GROUND ? OptionalDouble.of(0) : OptionalDouble.empty();
    }
}
