package melons.innocent.core.free;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.touch.Hold;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is near a spot among solids that stand in one another. */
class SolidsTest {

    private Plain block(final double wide, final double high) {
        return new Plain(new Bounds(new Spot(-wide / 2, 0, -wide / 2), new Spot(wide / 2, high, wide / 2)));
    }

    private Solids round(final Scene scene) {
        return new Solids(scene, new Spot(0, 0, 0), 40, "land"::equals, of -> new Hold(1, 0, 1, 0, 0, 0));
    }

    @Test
    void whatIsBuriedInAnotherIsNotNearThoughItsOwnTopIsUnderTheSpot() {
        final Solids solids = round(new Scene().changes().rooted("land", block(4_000, 100), new Frame()).rooted("slab",
                block(300, 60), new Frame()).scene());
        final Spot over = new Spot(0, 3, 0);
        assertEquals(1, solids.near(over, 10).size(), "the slab lies in the land");
        assertEquals(2, solids.nearest(over, 10, any -> true).orElseThrow().far(), 1e-9);
        assertTrue(solids.nearest(over, 1.5, any -> true).isEmpty());
    }

    @Test
    void theNearestIsTheNearestOfAllThatAreNear() {
        final Random chance = new Random(11);
        var changes = new Scene().changes().rooted("land", block(8_000, 10), new Frame());
        for (int k = 0; k < 60; k++) {
            changes = changes.rooted("block " + k, block(100 + chance.nextInt(500), 50 + chance.nextInt(600)), new
                    Frame( new Spot(chance.nextInt(3_000) - 1_500, 0, chance.nextInt(3_000) - 1_500), new Turn(new
                            Spot(0, 1, 0), chance.nextDouble(3))));
        }
        final Solids solids = round(changes.scene());
        for (int k = 0; k < 200; k++) {
            final Spot spot = new Spot(chance.nextDouble(-15, 15), chance.nextDouble(0, 9), chance.nextDouble(-15, 15));
            final List<Near> level = solids.near(spot, 12).stream().filter(near -> near.out().up() > 0.9).toList();
            assertEquals(level.stream().min(Comparator.comparingDouble(Near::far)), solids.nearest(spot, 12, near ->
                    near .out().up() > 0.9));
        }
    }
}
