package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.flight.Below;

import java.util.Optional;

/**
 * What lies below, on the Earth where the sky over it is that of a place there, unless it says itself where it is.
 *
 * @param of   what lies below
 * @param over the sky over it
 */
record Sited(Below of, Skies over) implements Below {

    private static final double CM = 100;

    @Override
    public double under(final double x, final double z) {
        return of.under(x, z);
    }

    @Override
    public double under(final double x, final double z, final double from) {
        return of.under(x, z, from);
    }

    @Override
    public double datum() {
        return of.datum();
    }

    @Override
    public Optional<double[]> onEarth(final double x, final double z) {
        return of.onEarth(x, z).or(() -> Optional.of(over.site().offset(z / CM, x / CM)));
    }
}
