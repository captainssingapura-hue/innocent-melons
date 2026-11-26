package melons.innocent.core.whole;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.Slab;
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
 * A walker and a ramp in a world: a slab that leans, which is ground to a walker where it is come onto along the
 * way its top faces and a side where it is run into. A ramp nearly as steep as a walker climbs is walked up, its
 * own slope not barring whoever is on it. Jumping as it runs up a ramp, and jumping onto a ramp from the ground
 * before it, a walker comes down on the ramp and is never under its top. Come at from beside, where its top is
 * higher than a step, the ramp's side stops it.
 */
class SlopesTest {

    private static final String SOMEONE = "someone";
    private static final String RAMP = "the ramp";
    /** Where the ramp's foot is along, how long its top is, and how wide. */
    private static final double FOOT = 300;
    private static final double LONG = 900;
    private static final double WIDE = 400;

    private final Facts dry = new Facts() {
        @Override
        public Node material(final String provider, final Spot spot) {
            return new Shapes.Box();
        }

        @Override
        public Node condition(final String provider, final Spot spot) {
            return new Conditions.Dry();
        }
    };
    private final Dispatcher dispatcher = new Dispatcher(new Core<>(new Loose()), new Walks(), dry);
    private final Walker someone = new Walker(SOMEONE).reaching(0);

    /** A world with a ramp so steep ahead of the walker, its foot on the ground, and the walker at {@code feet}. */
    private Whole world(final double degrees, final Spot feet, final double yaw) {
        final Turn leans = new Turn(new Spot(1, 0, 0), -Math.toRadians(degrees));
        // the lower edge of its top lies on the ground at its foot
        final Spot lower = leans.turned(new Spot(0, 10, -LONG / 2));
        final State things = new State(new Ground(), new Ticker()).stood(
                new Rigid(RAMP, new Slab(new Box(WIDE, 20, LONG)), 2_400),
                new Placed(new Spot(0, 0, FOOT).minus(lower), leans));
        return new Whole(things).walked(someone, new Standing(feet, yaw));
    }

    private Given ticked(final Whole whole, final Wish wish) {
        return dispatcher.ticked(whole, new Asking(new Asked(), Map.of(SOMEONE, wish)));
    }

    /** How high the ramp's top is over a spot so far along, where the ramp is so steep. */
    private double top(final double degrees, final double along) {
        return Math.tan(Math.toRadians(degrees)) * (along - FOOT);
    }

    @Test
    void aRampNearlyAsSteepAsItClimbsIsWalkedUpItsOwnSlopeNotBarringWhoeverIsOnIt() {
        Whole whole = world(40, new Spot(0, 0, 0), 0);
        for (int tick = 0; tick < 240; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, false, false)).whole();
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertEquals(Optional.of(RAMP), now.on());
        assertTrue(now.feet().up() > 250, "two and a half metres up it and more: " + now.feet());
        assertEquals(top(40, now.feet().along()), now.feet().up(), 0.01, "its feet on the ramp's top");
    }

    @Test
    void jumpingAsItRunsUpARampItComesDownOnTheRampAndIsNeverUnderItsTop() {
        for (final double degrees : new double[] {12, 25, 35}) {
            Whole whole = world(degrees, new Spot(0, 0, 0), 0);
            int landings = 0;
            double clear = 0;
            for (int tick = 0; tick < 150; tick++) {
                // running at it; a jump gathered as it comes to the ramp's foot, let go a little way up it
                final boolean aloft = !whole.standings().get(SOMEONE).afoot();
                whole = ticked(whole, new Wish(1, 0, 0, true, tick >= 30 && tick < 70)).whole();
                final Standing now = whole.standings().get(SOMEONE);
                final double over = now.feet().up() - Math.max(0, top(degrees, now.feet().along()));
                assertTrue(over > -0.01, "never under the ramp's top: " + now.feet() + " on " + degrees);
                clear = Math.max(clear, over);
                landings += tick > 70 && aloft && now.afoot() ? 1 : 0;
            }
            final Standing now = whole.standings().get(SOMEONE);
            assertTrue(clear > 25, "it left the ramp: " + clear + " on " + degrees);
            assertEquals(1, landings, "and came down once, on " + degrees);
            assertEquals(Optional.of(RAMP), now.on(), "on the ramp, at " + now.feet());
        }
    }

    @Test
    void jumpingFromTheGroundBeforeARampItComesDownOnTheRamp() {
        Whole whole = world(25, new Spot(0, 0, -300), 0);
        boolean flown = false;
        for (int tick = 0; tick < 200; tick++) {
            // let go a pace before the ramp's foot, so it is in the air as the ramp comes up under it
            whole = ticked(whole, new Wish(1, 0, 0, true, tick >= 20 && tick < 78)).whole();
            final Standing now = whole.standings().get(SOMEONE);
            flown = flown || !now.afoot() && now.feet().along() > FOOT;
            assertTrue(now.feet().up() - Math.max(0, top(25, now.feet().along())) > -0.01,
                    "never under the ramp's top: " + now.feet());
        }
        assertTrue(flown, "it was in the air over the ramp");
        assertEquals(Optional.of(RAMP), whole.standings().get(SOMEONE).on());
    }

    @Test
    void comeAtFromBesideWhereItsTopIsHigherThanAStepTheRampsSideStopsIt() {
        // four metres up its length the top is at the walker's chest: it walks at the ramp's side
        Whole whole = world(25, new Spot(-600, 0, FOOT + 400), 90);
        for (int tick = 0; tick < 480; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, false, false)).whole();
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertEquals(Optional.of("the ground"), now.on());
        assertEquals(-WIDE / 2 - 32, now.feet().across(), 0.5, "stopped with its side at the ramp's");
    }
}
