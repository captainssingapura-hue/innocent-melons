package melons.innocent.figures.walked;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.tick.Ticker;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Stood;
import melons.innocent.core.walk.Under;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Walking;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Surfaces;

import java.util.List;
import java.util.Optional;

/**
 * A walker as big as a figure, walked by the core's own walking engine on level ground with no window: how it
 * stands after so many ticks of being asked the same.
 *
 * @param walker how the walker is described
 */
record Stepped(Walker walker) {

    private static final Spot NOWHERE = new Spot(0, 0, 0);

    /** A walker so big, going as {@code gait} does, holding {@code holds}. */
    Stepped(final Biped sizes, final Leaf<?> gait, final List<Leaf<?>> holds) {
        this(new Walker("the figure", sizes).going(gait).holding(holds));
    }

    /** How it stands after {@code ticks} ticks asked {@code wish}, from standing at the middle. */
    Standing after(final int ticks, final Wish wish) {
        final Walks walks = new Walks();
        final Ticker ticker = new Ticker();
        final Under level = (spot, reach) -> spot.up() >= 0 && spot.up() <= reach
                ? Optional.of(new Stood("the ground", 0, new Spot(0, 1, 0), NOWHERE, new Surfaces.Level(),
                        new Conditions.Dry())) : Optional.empty();
        Walking walking = new Walking(walker, new Standing(NOWHERE, 0, NOWHERE, Optional.of("the ground"), 0), level,
                new Gravity());
        for (int tick = 0; tick < ticks; tick++) {
            walking = walks.simulated(walking, ticker.at(tick), List.of(wish)).state();
        }
        return walking.standing();
    }
}
