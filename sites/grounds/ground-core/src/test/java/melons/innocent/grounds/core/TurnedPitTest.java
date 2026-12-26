package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A pit facing any way: the same pit, turned about its middle, and nothing else changed. */
class TurnedPitTest {

    private final Random chance = new Random(5);

    @Test
    void aFacingIsOneLongAndHasItsRightAQuarterTurnOn() {
        assertThrows(IllegalArgumentException.class, () -> new Facing(1, 1));
        final Facing east = new Facing(1, 0);
        assertEquals(new Facing(0, -1), east.right(), "facing east, its right is south");
        assertEquals(new Facing(-1, 0), east.back());
        assertEquals(new Spot(1, 7, 0), east.outward(new Spot(0, 7, 1)), "its front, east on the land");
        final Facing some = new Facing(0.6, 0.8);
        for (int k = 0; k < 100; k++) {
            final Spot spot = new Spot(chance.nextDouble() - 0.5, chance.nextDouble(), chance.nextDouble() - 0.5);
            final Spot back = some.inward(some.outward(spot));
            assertEquals(0, back.minus(spot).length(), 1e-12, "turned and turned back, it is where it was");
            assertEquals(spot.length(), some.outward(spot).length(), 1e-12, "and turning moves it no further off");
        }
    }

    @Test
    void facingAsMadeItIsThePitItWas() {
        final Pad made = new Pad(300, -200, 500, 800, 100, 1, 300);
        assertEquals(new Facing(), made.facing());
        assertEquals(new Bounds(new Spot(-500, 100, -1_300), new Spot(1_100, 400, 900)), made.round());
        for (int k = 0; k < 5_000; k++) {
            final double x = 2_400 * chance.nextDouble() - 900;
            final double z = 3_000 * chance.nextDouble() - 1_700;
            final double was = Math.abs(x - 300) <= 800 && Math.abs(z + 200) <= 1_100 ? 100 + Math.max(0, Math.max(
                    Math.abs(x - 300) - 500, Math.abs(z + 200) - 800)) : Double.POSITIVE_INFINITY;
            assertEquals(was, made.high(x, z));
        }
    }

    @Test
    void turnedAQuarterItIsThePitWithItsWideAndDeepSwapped() {
        final Pad turned = new Pad(300, -200, 500, 800, 100, 1, 300, new Facing(1, 0));
        final Pad swapped = new Pad(300, -200, 800, 500, 100, 1, 300);
        assertEquals(swapped.round(), turned.round());
        for (int k = 0; k < 5_000; k++) {
            final Spot spot = new Spot(2_800 * chance.nextDouble() - 1_100, 600 * chance.nextDouble(), 2_800 * chance
                    .nextDouble() - 1_600);
            assertEquals(swapped.high(spot.across(), spot.along()), turned.high(spot.across(), spot.along()));
            if (swapped.holds(spot.across(), spot.along())) {
                assertEquals(swapped.off(spot).far(), turned.off(spot).far(), 1e-9);
                assertEquals(0, swapped.facing(spot.across(), spot.along()).minus(turned.facing(spot.across(), spot
                        .along())).length(), 1e-12);
            }
        }
    }

    @Test
    void turnedAnyWayItsFloorAndSidesAreItsOwnTurned() {
        final Facing facing = new Facing(0.6, 0.8);
        final Pad pit = new Pad(1_000, 2_000, 500, 800, 100, 0.5, 400, facing);
        for (int k = 0; k < 5_000; k++) {
            final double across = 2_200 * chance.nextDouble() - 1_100;
            final double along = 2_800 * chance.nextDouble() - 1_400;
            final Spot land = facing.outward(new Spot(across, 0, along));
            final double over = Math.max(0, Math.max(Math.abs(across) - 500, Math.abs(along) - 800));
            final double high = pit.high(1_000 + land.across(), 2_000 + land.along());
            if (Math.abs(across) <= 899 && Math.abs(along) <= 1_199) {
                assertEquals(100 + 0.5 * over, high, 1e-9, "as high, at a spot of its own frame, as unturned");
            } else if (Math.abs(across) > 901 || Math.abs(along) > 1_201) {
                assertEquals(Double.POSITIVE_INFINITY, high, "and nothing of it beyond");
            }
        }
        final List<Flat> flats = pit.flats();
        assertEquals(5, flats.size());
        final Spot corner = facing.outward(new Spot(500, 0, 800));
        assertTrue(flats.getFirst().corners().stream().anyMatch(one -> one.minus(new Spot(1_000 + corner.across(),
                100, 2_000 + corner.along())).length() < 1e-9), "its floor's corner where its own is, turned");
        final Bounds round = pit.round();
        for (final Flat flat : flats) {
            for (final Spot one : flat.corners()) {
                assertTrue(one.across() >= round.least().across() - 1e-9 && one.across() <= round.most().across()
                        + 1e-9 && one.along() >= round.least().along() - 1e-9 && one.along() <= round.most().along()
                        + 1e-9, "all of it within the box round it");
            }
        }
    }

    @Test
    void whatIsDugTurnedIsAskedInTheSameWay() {
        final Pad pit = new Pad(0, 0, 500, 800, 100, 1, 300, new Facing(-0.28, 0.96));
        int in = 0;
        for (int k = 0; k < 20_000; k++) {
            final Spot spot = new Spot(2_600 * chance.nextDouble() - 1_300, 900 * chance.nextDouble(), 3_000 * chance
                    .nextDouble() - 1_500);
            final double left = pit.high(spot.across(), spot.along());
            if (Math.abs(left - spot.up()) > 1e-6) {
                assertEquals(spot.up() > left, pit.gone(spot));
                in += pit.gone(spot) ? 1 : 0;
            }
        }
        assertTrue(in > 1_000, "and it was looked at in it: " + in);
    }
}
