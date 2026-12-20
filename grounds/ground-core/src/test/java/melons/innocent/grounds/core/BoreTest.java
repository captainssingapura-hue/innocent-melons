package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Faceted;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A void is asked the one way, whether it is dug or bored; and what is over a bore is as it was. */
class BoreTest {

    private final Random chance = new Random(7);
    private final Bore bend = new Bore(List.of(new Spot(1_000, 2_000, 0), new Spot(1_000, 2_000, 3_000), new Spot(1_800,
            2_100, 6_000)), 500);

    @Test
    void whatIsNearItsMiddleIsGoneAndNothingElse() {
        assertTrue(bend.gone(new Spot(1_000, 2_000, 1_500)));
        assertTrue(bend.gone(new Spot(1_000, 2_499, 1_500)), "up to its side");
        assertFalse(bend.gone(new Spot(1_000, 2_501, 1_500)), "and no further");
        assertFalse(bend.gone(new Spot(1_000, 9_000, 1_500)), "the land over it is there");
        assertTrue(bend.gone(new Spot(1_000, 2_000, -400)), "it goes on past its end");
        assertFalse(bend.gone(new Spot(1_000, 2_000, -501)), "but not far");
        assertEquals(500, bend.off(new Spot(1_000, 2_000, 0)).far(), 1e-9, "so there is no wall at it");
        assertEquals(500, bend.off(new Spot(1_000, 2_000, 3_000)).far(), 1e-9, "no wall where it bends");
        assertTrue(bend.from(new Spot(100, 200, 300)).gone(new Spot(900, 1_800, 1_200)));
    }

    @Test
    void theLandIsHollowThereAndItsTopIsAsItWas() {
        final Bounds over = new Bounds(new Spot(0, 0, 0), new Spot(8_000, 0, 8_000));
        final Surface bare = new Lined(over, 1_000, (x, z) -> 4_000 + 300 * Math.sin(x / 2_000) + 0.1 * z).surface();
        final Surface top = bare.with(List.of(bend));
        final Bounds box = new Bounds(new Spot(0, 0, 0), new Spot(8_000, 8_000, 8_000));
        final Heaped was = new Heaped(box, bare);
        final Heaped is = new Heaped(box, top);
        int in = 0;
        for (int k = 0; k < 20_000; k++) {
            final Spot spot = new Spot(8_000 * chance.nextDouble(), 5_000 * chance.nextDouble(), 8_000 * chance
                    .nextDouble());
            assertEquals(bare.high(spot.across(), spot.along()), top.high(spot.across(), spot.along()));
            assertEquals(was.off(spot).far() > 0 || bend.gone(spot), is.off(spot).far() > 0);
            in += bend.gone(spot) ? 1 : 0;
        }
        assertTrue(in > 100, "and it was looked at in it: " + in);
        assertTrue(new Seams(top).cells().isEmpty(), "nothing of the top is cut");
    }

    @Test
    void whatIsDugIsAskedInTheSameWay() {
        final Pad pit = new Pad(0, 0, 500, 800, 100, 1, 300);
        final Strip bed = new Strip(List.of(new Spot(0, 100, 0), new Spot(0, 160, 900)), List.of(new Spot(700, 130, 0),
                new Spot(720, 150, 900)));
        for (final Dug dug : List.of(pit, new Trench(new Formed(bed, new Slant(1, 400)).flats()))) {
            for (int k = 0; k < 20_000; k++) {
                final Spot spot = new Spot(2_600 * chance.nextDouble() - 1_300, 900 * chance.nextDouble(), 3_000
                        * chance.nextDouble() - 1_500);
                final double left = dug.high(spot.across(), spot.along());
                if (Math.abs(left - spot.up()) > 1e-6) {
                    assertEquals(spot.up() > left, dug.gone(spot));
                }
            }
        }
    }

    @Test
    void aStaveIsSolidBetweenItsTwoFacesWhicheverWayTheyLook() {
        final List<Spot> one = List.of(new Spot(0, 0, 0), new Spot(0, 100, 0), new Spot(50, 100, 0), new Spot(50, 0,
                0));
        final Faceted stave = new Faceted(new Stave(one, one.stream().map(spot -> spot.plus(new Spot(10, 0, 400)))
                .toList()).faces());
        assertTrue(stave.off(new Spot(30, 50, 200)).far() < 0);
        assertTrue(stave.off(new Spot(70, 50, 200)).far() > 0);
        assertTrue(stave.off(new Spot(30, 50, -10)).far() > 0);
    }
}
