package melons.innocent.testkit.curved;

import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import com.example.fxsuite.vulkan.onfoot.Stage;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.State;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The things tried here are regular things of regular shapes, fixed in place, and the surface on each is its own
 * shape's. The core's walker walks over the mound, its feet on the ball all the way; walks up each slope on its
 * slab's top, the steep one too; is barred by the boulder, which is too steep to walk up; and a melon let go over
 * the mound's flank comes down on it and goes off down it, for loose things meet these as they meet anything.
 */
class CurvesTest {

    private final Curves curves = new Curves();

    private Stage stage(final State things, final Spot feet, final double yaw) {
        final Stage stage = new OnThings(curves.world().core(), things, curves);
        stage.sized(new Bot().sizes());
        stage.set(feet, yaw);
        return stage;
    }

    @Test
    void everyThingIsFixedInPlaceAndOfARegularShape() {
        assertEquals(8, curves.names().size(), "a mound, a boulder, and two slopes each on two posts");
        for (final String name : curves.names()) {
            assertTrue(curves.thing(name).unmoving(), name);
        }
        assertTrue(curves.thing(Curves.MOUND).shape() instanceof Ellipsoid, "the mound is a great ball, mostly sunk");
    }

    @Test
    void theWalkerWalksOverTheMoundItsFeetOnTheBall() {
        final Stage stage = stage(curves.world().state(), new Spot(-2_000, 0, 100), 0);
        double highest = 0;
        boolean stood = false;
        for (int tick = 0; tick < 780; tick++) {
            final Standing now = stage.ticked(new Wish(1, 0, 0, false, false));
            final double from = now.feet().along() - 1_000;
            assertEquals(Math.abs(from) < 700 ? Math.sqrt(1_224.0 * 1_224 - from * from) - 1_004 : 0, now.feet().up(),
                    0.6, "on the ball: " + now.feet());
            highest = Math.max(highest, now.feet().up());
            stood |= now.on().equals(Optional.of(Curves.MOUND));
        }
        assertTrue(stood);
        assertEquals(220, highest, 0.6, "over its top");
    }

    @Test
    void itWalksUpEachSlopeOnItsSlabsTopTheSteepOneToo() {
        for (final String slope : new String[] {Curves.GENTLE, Curves.STEEP}) {
            final double across = slope.equals(Curves.GENTLE) ? 500 : 1_150;
            final double leans = Math.toRadians(slope.equals(Curves.GENTLE) ? 12 : 28);
            final double grade = Math.tan(leans);
            // its top ends where the slab does, a little short of which it is still on the top and not on its end
            final double ends = 600 + (slope.equals(Curves.GENTLE) ? 900 : 700) * Math.cos(leans) - 10;
            final Stage stage = stage(curves.world().state(), new Spot(across, 0, 300), 0);
            double highest = 0;
            for (int tick = 0; tick < 500; tick++) {
                final Standing now = stage.ticked(new Wish(1, 0, 0, false, false));
                if (now.on().equals(Optional.of(slope)) && now.feet().along() < ends) {
                    assertEquals(grade * (now.feet().along() - 600), now.feet().up(), 0.6, slope + ": " + now.feet());
                    highest = Math.max(highest, now.feet().up());
                }
            }
            assertTrue(highest > 150, slope + " walked well up: " + highest);
        }
    }

    @Test
    void theBoulderBarsItAndIsNeverWalkedInto() {
        final Stage stage = stage(curves.world().state(), new Spot(-500, 0, 300), 0);
        double furthest = 0;
        for (int tick = 0; tick < 480; tick++) {
            furthest = Math.max(furthest, stage.ticked(new Wish(1, 0, 0, false, false)).feet().along());
        }
        assertTrue(furthest < 900 - 100, "stopped at its near side, well short of its middle: " + furthest);
        assertTrue(furthest > 600, "having come up to it: " + furthest);
    }

    @Test
    void aMelonLetGoOverTheMoundsFlankGoesOffDownIt() {
        final Rigid melon = new Rigid("a melon", new Ellipsoid(36, 28, 26), 960);
        final Stage stage = stage(curves.world().state().stood(melon, new Placed(new Spot(-1_650, 260, 1_000))),
                new Spot(0, 0, 0), 0);
        for (int tick = 0; tick < 1_200; tick++) {
            stage.ticked(new Wish());
            final Spot at = stage.state().placed("a melon").orElseThrow().at();
            assertTrue(at.minus(new Spot(-2_000, -1_004, 1_000)).length() > 1_224 + 13 - 2, "never into it: " + at);
        }
        final Spot ends = stage.state().placed("a melon").orElseThrow().at();
        assertTrue(ends.across() > -1_450, "it has gone on down the flank: " + ends);
    }
}
