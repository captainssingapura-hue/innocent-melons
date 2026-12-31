package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.climate.Location;

import java.util.OptionalDouble;

/**
 * A peak somebody has named, where a map has it, which is seldom to the metre where the land is highest.
 *
 * @param at      where that is
 * @param latin   its name in Latin capitals, as signs are written; nothing, where it has none that can be
 * @param written its name as it is written there; nothing, where the map does not say
 * @param metres  how high it is over the sea, where the map says
 */
public record NamedPeak(Location at, String latin, String written, OptionalDouble metres) implements Scalar {

    public NamedPeak {
        if (at == null || latin == null || written == null || !Double.isFinite(metres.orElse(0))) {
            throw new IllegalArgumentException("a peak is somewhere, and is called something or nothing");
        }
    }
}
