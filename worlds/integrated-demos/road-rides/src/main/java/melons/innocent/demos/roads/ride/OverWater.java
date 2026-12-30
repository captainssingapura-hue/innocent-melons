package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.flight.Below;

import java.util.Optional;

/**
 * What lies below, with water taken for ground where it stands over it: for what is seen from, and for how high what
 * flies is said to be, neither of which goes under it.
 *
 * @param land what lies below, water or none
 * @param wet  where there is water
 */
record OverWater(Below land, Wet wet) implements Below {

    @Override
    public double under(final double x, final double z) {
        return Math.max(land.under(x, z), wet.top(x, z).orElse(Double.NEGATIVE_INFINITY));
    }

    @Override
    public double under(final double x, final double z, final double from) {
        return Math.max(land.under(x, z, from), wet.top(x, z).orElse(Double.NEGATIVE_INFINITY));
    }

    @Override
    public double datum() {
        return land.datum();
    }

    @Override
    public Optional<double[]> onEarth(final double x, final double z) {
        return land.onEarth(x, z);
    }
}
