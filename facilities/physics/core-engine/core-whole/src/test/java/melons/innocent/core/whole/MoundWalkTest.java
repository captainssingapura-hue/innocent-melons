package melons.innocent.core.whole;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.State;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.tick.Ticker;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Shapes;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A walker and a mound: a great ball fixed in place with a dome of it above the ground, seven metres out and a
 * little over two high. The mound is a regular round thing, and its surface is its own outside. A walker walks up
 * onto it from the ground, over its top and down the other side, its feet on the ball all the way and never
 * under it; and it jumps on it and comes down on it again.
 */
class MoundWalkTest {

    private static final String SOMEONE = "someone";
    private static final String MOUND = "the mound";
    private static final double BALL = 1_224;
    private static final double SUNK = 1_004;

    private final Facts dry = new Facts() {

        @Override
        public Node material(final String provider, final Spot spot) {
            return new Shapes.Ellipsoid();
        }

        @Override
        public Node condition(final String provider, final Spot spot) {
            return new Conditions.Dry();
        }
    };
    private final Dispatcher dispatcher = new Dispatcher(new Core<>(new Loose()), new Walks(), dry);
    private final Walker someone = new Walker(SOMEONE).reaching(0);

    private Whole world(final Spot feet) {
        return new Whole(new State(new Ground(), new Ticker()).stood(
                new Rigid(MOUND, new Ellipsoid(2 * BALL), 2_400).anchored(), new Placed(new Spot(0, -SUNK, 0))))
                .walked(someone, new Standing(feet, 0));
    }

    /** How high the mound's top is over the ground at {@code along}, on the line through its middle. */
    private double top(final double along) {
        return Math.abs(along) < BALL ? Math.max(0, Math.sqrt(BALL * BALL - along * along) - SUNK) : 0;
    }

    @Test
    void itWalksUpOntoTheMoundOverItsTopAndDownTheOtherSide() {
        Whole whole = world(new Spot(0, 0, -1_000));
        double highest = 0;
        boolean stood = false;
        for (int tick = 0; tick < 840; tick++) {
            whole = dispatcher.ticked(whole, new Asking(new Asked(), Map.of(SOMEONE, new Wish(1, 0, 0, false, false))))
                    .whole();
            final Standing now = whole.standings().get(SOMEONE);
            assertEquals(top(now.feet().along()), now.feet().up(), 0.5, "its feet on the ball: " + now.feet());
            highest = Math.max(highest, now.feet().up());
            stood |= now.on().equals(Optional.of(MOUND));
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertTrue(stood, "it stood on the mound");
        assertEquals(BALL - SUNK, highest, 0.5, "over its very top");
        assertTrue(now.feet().along() > 900, "and down the other side: " + now.feet());
        assertEquals(Optional.of("the ground"), now.on());
    }

    @Test
    void jumpingOnTheMoundItComesDownOnTheMoundAgain() {
        Whole whole = world(new Spot(0, 0, -900));
        int landings = 0;
        for (int tick = 0; tick < 400; tick++) {
            final boolean aloft = !whole.standings().get(SOMEONE).afoot();
            whole = dispatcher.ticked(whole, new Asking(new Asked(), Map.of(SOMEONE,
                    new Wish(1, 0, 0, false, tick >= 150 && tick < 200)))).whole();
            final Standing now = whole.standings().get(SOMEONE);
            assertTrue(now.feet().up() > top(now.feet().along()) - 0.5, "never under its top: " + now.feet());
            landings += tick > 200 && aloft && now.afoot() ? 1 : 0;
        }
        assertEquals(1, landings, "one jump, one landing");
        assertEquals(Optional.of(MOUND), whole.standings().get(SOMEONE).on());
    }
}
