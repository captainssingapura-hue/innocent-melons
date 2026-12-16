package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * How far two boxes are apart, however each is turned: what can be told by hand is as told; a search from one to the
 * other, going each time to the nearest spot of the other, comes to the same; and it is the same either way round, and
 * with the two turned and moved together.
 */
class ApartTest {

    private final Random chance = new Random(5);
    private final Apart apart = new Apart();

    private Spot spot(final double reach) {
        return new Spot((chance.nextDouble() - 0.5) * reach, (chance.nextDouble() - 0.5) * reach,
                (chance.nextDouble() - 0.5) * reach);
    }

    private Frame frame(final double reach) {
        return new Frame(spot(reach), new Turn(spot(1), chance.nextDouble() * 6));
    }

    private Place box(final double reach) {
        final Spot half = new Spot(1 + chance.nextDouble() * 80, 1 + chance.nextDouble() * 80,
                1 + chance.nextDouble() * 80);
        return new Place(new Bounds(half.times(-1), half), frame(reach));
    }

    /** The nearest spot of {@code place} to {@code spot}. */
    private Spot nearest(final Place place, final Spot spot) {
        final Spot in = place.stands().inward(spot);
        final Bounds box = place.box();
        return place.stands().outward(new Spot(
                Math.clamp(in.across(), box.least().across(), box.most().across()),
                Math.clamp(in.up(), box.least().up(), box.most().up()),
                Math.clamp(in.along(), box.least().along(), box.most().along())));
    }

    @Test
    void whatCanBeToldByHandIsAsTold() {
        final Bounds cube = new Bounds(new Spot(0, 0, 0), 50);
        final Place one = new Place(cube);
        assertEquals(100, apart.between(one, new Place(cube, new Frame(new Spot(200, 0, 0)))), 1e-9);
        assertEquals(0, apart.between(one, new Place(cube, new Frame(new Spot(100, 0, 0)))), 1e-9);
        assertEquals(0, apart.between(one, new Place(cube, new Frame(new Spot(20, 10, 0), 30))), 1e-9);
        // a cube on its corner edge reaches the half of its square's corner to corner toward the other
        assertEquals(200 - 50 - 50 * Math.sqrt(2),
                apart.between(one, new Place(cube, new Frame(new Spot(200, 0, 0), 45))), 1e-9);
        assertEquals(30, apart.between(new Place(new Spot(0, 80, 0)), one), 1e-9);
    }

    @Test
    void goingToAndFroBetweenTheTwoComesToTheSame() {
        for (int pair = 0; pair < 3_000; pair++) {
            final Place one = box(400);
            final Place other = box(400);
            Spot here = one.middle();
            for (int step = 0; step < 4_000; step++) {
                final Spot there = nearest(one, nearest(other, here));
                if (there.minus(here).length() < 1e-9) {
                    break;
                }
                here = there;
            }
            final double found = nearest(other, here).minus(here).length();
            final double told = apart.between(one, other);
            assertTrue(told <= found + 1e-6, "pair " + pair + ": " + told + " against " + found);
            assertEquals(found, told, 0.5, "pair " + pair);
        }
    }

    @Test
    void itIsTheSameEitherWayRoundAndTurnedTogether() {
        for (int pair = 0; pair < 3_000; pair++) {
            final Place one = box(400);
            final Place other = box(400);
            final double told = apart.between(one, other);
            assertEquals(told, apart.between(other, one), 1e-7);
            final Frame whole = frame(10_000);
            assertEquals(told, apart.between(new Place(one.box(), whole.with(one.stands())),
                    new Place(other.box(), whole.with(other.stands()))), 1e-6);
            assertTrue(apart.within(one, other, told + 1e-7));
            assertTrue(told == 0 || !apart.within(one, other, told - 1e-7));
        }
    }
}
