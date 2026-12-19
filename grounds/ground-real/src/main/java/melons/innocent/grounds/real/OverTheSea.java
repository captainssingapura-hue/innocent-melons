package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.flight.Below;

import java.util.Optional;

/**
 * What is below a flight over a piece of the Earth: as another says it, and knowing how high over the sea the level
 * is where its heights are nothing, so the flight can say its elevation as a map would.
 */
public record OverTheSea(Below below, double metres, Optional<Place> place) implements Below {

    /** A land so high over the sea that is no place of the Earth. */
    public OverTheSea(final Below below, final double metres) {
        this(below, metres, Optional.empty());
    }

    @Override
    public Optional<double[]> onEarth(final double x, final double z) {
        return place.map(where -> new double[] {where.north(z / 100), where.east(x / 100)});
    }


    @Override
    public double under(final double x, final double z) {
        return below.under(x, z);
    }

    @Override
    public double under(final double x, final double z, final double from) {
        return below.under(x, z, from);
    }

    @Override
    public double datum() {
        return metres * 100;
    }
}
