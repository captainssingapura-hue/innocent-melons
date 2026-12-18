package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.flight.Below;

/**
 * What is below a flight over a piece of the Earth: as another says it, and knowing how high over the sea the level
 * is where its heights are nothing, so the flight can say its elevation as a map would.
 */
public record OverTheSea(Below below, double metres) implements Below {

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
