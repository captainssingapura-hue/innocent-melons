package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ground with a cutting in it, taken only as far as a box goes, answers for that box as all of it does. */
class AsFarAsTest {

    private static final double HALF = 300;

    private final Random chance = new Random(5);

    /** A bending, climbing cutting of flat pieces, ten metres wide. */
    private Trench cutting() {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int k = 0; k < 12; k++) {
            final double way = 0.08 * k;
            final Spot at = new Spot(1_500 + 40 * k * k, 380 + 12 * k, 400 + 600 * k);
            final Spot side = new Spot(500 * Math.cos(way), 15, -500 * Math.sin(way));
            left.add(at.minus(side));
            right.add(at.plus(side));
        }
        return new Trench(new Formed(new Strip(left, right), new Slant(1, 900)).flats());
    }

    private Heaped land() {
        final Bounds box = new Bounds(new Spot(0, 0, 0), new Spot(8_000, 2_000, 8_000));
        return new Heaped(box, new Lined(new Bounds(new Spot(0, 0, 0), new Spot(8_000, 0, 8_000)), 100, (x, z) -> 700
                + 0.05 * x + 60 * Math.sin(x / 900)).surface().with(List.of(cutting())));
    }

    @Test
    void theSameOfAllThatIsInTheBox() {
        final Heaped land = land();
        int dug = 0;
        for (int box = 0; box < 60; box++) {
            final Spot middle = new Spot(1_000 + 6_000 * chance.nextDouble(), 350 + 500 * chance.nextDouble(), 1_000
                    + 6_000 * chance.nextDouble());
            final Bounds place = new Bounds(middle, HALF);
            final Heaped there = land.within(place);
            for (int k = 0; k < 40; k++) {
                final Spot spot = middle.plus(new Spot(any(), any(), any()));
                final Form.Off all = land.off(spot);
                final Form.Off some = there.off(spot);
                // as far as the box's nearest side, what it says is what is there
                if (all.far() < side(place, spot)) {
                    assertEquals(all.far(), some.far(), 1e-9, "at " + spot);
                    assertEquals(0, all.out().minus(some.out()).length(), 1e-9, "at " + spot);
                } else {
                    assertTrue(some.far() >= side(place, spot), "at " + spot);
                }
                dug += land.top().high(spot.across(), spot.along()) < land.top().bare(spot.across(), spot.along())
                        ? 1 : 0;
            }
        }
        assertTrue(dug > 200, "many of them in the cutting: " + dug);
    }

    private double any() {
        return HALF * (2 * chance.nextDouble() - 1);
    }

    private double side(final Bounds box, final Spot spot) {
        final Spot from = spot.minus(box.middle());
        return HALF - Math.max(Math.abs(from.across()), Math.max(Math.abs(from.up()), Math.abs(from.along())));
    }

    @Test
    void whatSeveralAreMadeOfIsAsNearAsTheyAre() {
        final Several all = new Several(cutting().flats(), 0);
        for (int k = 0; k < 500; k++) {
            final Spot spot = new Spot(8_000 * chance.nextDouble(), 1_500 * chance.nextDouble(), 8_000 * chance
                    .nextDouble());
            final double nearest = all.pieces().stream().mapToDouble(piece -> piece.off(spot).far()).min()
                    .orElseThrow();
            assertEquals(all.off(spot).far(), nearest, 1e-9);
        }
    }
}
