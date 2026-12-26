package melons.innocent.figures.posed;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A walker as big as a figure walked by the core's own walking engine on level ground, with no window and no world
 * but the ground: every tick it is asked the same, and how it stands at each is kept, for a figure to hold.
 *
 * @param walker how the walker is described
 */
record Walked(Walker walker) {

    private static final Spot NOWHERE = new Spot(0, 0, 0);

    /** A walker as big as {@code built}'s figure, going as {@code gait} does, holding {@code holds}. */
    Walked(final Built built, final Leaf<?> gait, final List<Leaf<?>> holds) {
        this(new Walker("the figure", built.sizes()).going(gait).holding(holds));
    }

    /** How it stands at each of {@code ticks} ticks, asked {@code wish} at each, from standing at the middle. */
    List<Standing> walked(final int ticks, final Wish wish) {
        final Walks walks = new Walks();
        final Ticker ticker = new Ticker();
        final Under level = (spot, reach) -> spot.up() >= 0 && spot.up() <= reach
                ? Optional.of(new Stood("the ground", 0, new Spot(0, 1, 0), NOWHERE, new Surfaces.Level(),
                        new Conditions.Dry())) : Optional.empty();
        Walking walking = new Walking(walker, new Standing(NOWHERE, 0, NOWHERE, Optional.of("the ground"), 0), level,
                new Gravity());
        final List<Standing> kept = new ArrayList<>();
        for (int tick = 0; tick < ticks; tick++) {
            walking = walks.simulated(walking, ticker.at(tick), List.of(wish)).state();
            kept.add(walking.standing());
        }
        return kept;
    }
}
