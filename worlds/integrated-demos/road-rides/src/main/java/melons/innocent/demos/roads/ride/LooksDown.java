package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Lookout;
import com.example.fxsuite.vulkan.flight.Below;

/**
 * What lies there, for whoever flies over it by itself.
 *
 * @param below  what lies below any spot, in the world's centimetres
 * @param crowns the trees there
 * @param wet    where there is water
 */
record LooksDown(Below below, Crowns crowns, Wet wet) implements Lookout {

    private static final double CM = 100;
    /** From how high it is looked down from, in the world's centimetres: over any mountain. */
    private static final double HIGHEST = 1_200_000;

    /** Nothing but level ground. */
    LooksDown() {
        this((across, along) -> 0, (across, along) -> 0, (across, along) -> false);
    }

    @Override
    public double tops(final Spot at) {
        final double across = at.across() * CM;
        final double along = at.along() * CM;
        return (new OverWater(below, wet).under(across, along, HIGHEST) + crowns.over(across, along)) / CM;
    }

    @Override
    public boolean clear(final Spot at) {
        final double across = at.across() * CM;
        final double along = at.along() * CM;
        return !wet.at(across, along) && crowns.over(across, along) == 0;
    }
}
