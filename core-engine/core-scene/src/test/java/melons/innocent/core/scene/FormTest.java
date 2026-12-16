package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shapes by themselves, against what can be told by hand and, for the spiral ramp, against looking at some
 * millions of spots of it one by one. That each holds to the laws of a shape is for {@link Laws}.
 */
class FormTest {

    private final Random chance = new Random(3);
    private final Spiral ramp = new Spiral(540, 860, 25, 350, 2.25);

    private void is(final Form form, final Spot spot, final double far, final Spot out) {
        final Form.Off off = form.off(spot);
        assertEquals(far, off.far(), 1e-6, "from " + spot);
        assertEquals(0, off.out().minus(out).length(), 1e-4, "from " + spot + " the way " + off.out());
    }

    @Test
    void aBoxAndABallAreToldByHand() {
        final Form box = new Boxed(new Bounds(new Spot(-10, 0, -20), new Spot(10, 40, 20)));
        is(box, new Spot(0, 70, 0), 30, new Spot(0, 1, 0));
        is(box, new Spot(13, 44, 0), 5, new Spot(0.6, 0.8, 0));
        is(box, new Spot(-7, 20, 0), -3, new Spot(-1, 0, 0));
        is(box, new Spot(0, 40, 0), 0, new Spot(0, 1, 0));
        final Form ball = new Ball(new Spot(5, 5, 5), 10);
        is(ball, new Spot(5, 25, 5), 10, new Spot(0, 1, 0));
        is(ball, new Spot(5, 5, 1), -6, new Spot(0, 0, -1));
    }

    /** The spot of the ramp so far out, so many turns round, so far under its top. */
    private Spot on(final double out, final double turn, final double under) {
        final double round = turn * 2 * Math.PI;
        return new Spot(Math.sin(round) * out, ramp.top(round) - under, Math.cos(round) * out);
    }

    @Test
    void theRampsTopIsWhereItClimbsToAndFacesAsItClimbs() {
        for (double turn = 0.1; turn < 2.2; turn += 0.13) {
            final Form.Off off = ramp.off(on(700, turn, 0));
            assertEquals(0, off.far(), 1e-6);
            // as steep as it climbs on a way round 7 m from the middle
            assertEquals(Math.atan2(350, 2 * Math.PI * 700), Math.acos(off.out().up()), 1e-3);
            assertTrue(ramp.off(on(700, turn, -1)).far() > 0.99 * Math.cos(Math.atan2(350, 2 * Math.PI * 540)));
            assertTrue(ramp.off(on(700, turn, 1)).far() < 0);
        }
        is(ramp, on(530, 1, 10), 10, new Spot(0, 0, -1));
        is(ramp, on(880, 1, 10), 20, new Spot(0, 0, 1));
    }

    @Test
    void theRampIsAsFarOffAsLookingAtAllOfItSays() {
        for (int ask = 0; ask < 60; ask++) {
            final Spot spot = new Spot((chance.nextDouble() - 0.5) * 2_400, chance.nextDouble() * 1_200 - 200,
                    (chance.nextDouble() - 0.5) * 2_400);
            final Form.Off off = ramp.off(spot);
            double least = Double.POSITIVE_INFINITY;
            for (double turn = 0; turn <= 2.25; turn += 0.0005) {
                for (double out = 540; out <= 860; out += 8) {
                    least = Math.min(least, Math.min(on(out, turn, 0).minus(spot).length(),
                            on(out, turn, 25).minus(spot).length()));
                }
                for (double under = 0; under <= 25; under += 2.5) {
                    least = Math.min(least, Math.min(on(540, turn, under).minus(spot).length(),
                            on(860, turn, under).minus(spot).length()));
                }
            }
            for (double out = 540; out <= 860; out += 4) {
                for (double under = 0; under <= 25; under += 2.5) {
                    least = Math.min(least, Math.min(on(out, 0, under).minus(spot).length(),
                            on(out, 2.25, under).minus(spot).length()));
                }
            }
            assertTrue(Math.abs(off.far()) <= least + 1e-6, spot + ": " + off + " and not " + least);
            // what was looked at is no more than 4.5 cm from the very nearest
            assertTrue(least <= Math.hypot(off.far(), 4.5) + 1e-6, spot + ": " + off + " and not " + least);
        }
    }

    /** A box given by its faces is the box, and a wedge is told by hand. */
    @Test
    void aSolidOfFlatFacesIsAsFarOffAsItIs() {
        final Bounds bounds = new Bounds(new Spot(-10, 0, -20), new Spot(10, 40, 20));
        final Form box = new Boxed(bounds);
        final Form faces = new Faceted(faces(bounds, 40));
        for (int ask = 0; ask < 5_000; ask++) {
            final Spot spot = new Spot(chance.nextDouble() * 100 - 50, chance.nextDouble() * 120 - 40,
                    chance.nextDouble() * 120 - 60);
            assertEquals(box.off(spot).far(), faces.off(spot).far(), 1e-9, spot.toString());
            if (box.off(spot).far() > 0) {
                assertEquals(0, box.off(spot).out().minus(faces.off(spot).out()).length(), 1e-9, spot.toString());
            }
        }
        // its top falls from 40 at the one side to nothing at the other: one to a half
        final Form wedge = new Faceted(faces(bounds, 0));
        final Spot out = new Spot(40, 20, 0).unit();
        is(wedge, new Spot(0, 20, 0).plus(out.times(7)), 7, out);
        is(wedge, new Spot(0, 20, 0).minus(out.times(3)), -3, out);
        assertEquals(List.of(), new Laws(new Plain(bounds, wedge), 400).problems());
    }

    /** The six faces of {@code box}, its top at its far side so high. */
    private List<List<Spot>> faces(final Bounds box, final double high) {
        final Spot a = box.least();
        final Spot b = box.most();
        final List<Spot> low = List.of(a, new Spot(b.across(), 0, a.along()), new Spot(b.across(), 0, b.along()),
                new Spot(a.across(), 0, b.along()));
        final List<Spot> top = List.of(new Spot(a.across(), 40, a.along()), new Spot(b.across(), high, a.along()),
                new Spot(b.across(), high, b.along()), new Spot(a.across(), 40, b.along()));
        final List<List<Spot>> faces = new ArrayList<>(List.of(low, top));
        for (int side = 0; side < 4; side++) {
            faces.add(List.of(low.get(side), low.get((side + 1) % 4), top.get((side + 1) % 4), top.get(side)));
        }
        return faces;
    }
}
