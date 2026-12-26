package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Surface;
import melons.innocent.testkit.umbrella.AtWork;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A garden installed on a turntable that is mounted on a shuttle, ridden with no window: the garden is the one that
 * stands anywhere, and whoever stands on it is carried as it is, moved and turned, by the scene alone.
 */
class RiddenTest {

    private static final double TICK = 1.0 / 120;
    private static final Path FIGURE = new Path("the figure");
    private static final Path GARDEN = new Path(Ride.GARDEN);

    private final Ride ride = new Ride();

    /** The scene after each second of {@code script}, begun {@code at}. */
    private List<Scene> rode(final int figure, final String at, final String script) {
        final InScene setting = new InScene(ride.scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(figure);
        final Roaming going = new AtWork(setting, engines, scene -> { }, ride::movers).told(new Flying((x, z) -> 0,
                at, new KeptOut(setting), engines)).roaming(new Scripted(script), Optional.empty(),
                new Skies(new Asked(0)));
        final List<Scene> each = new ArrayList<>();
        for (int tick = 1; !going.over(); tick++) {
            going.stepped(TICK);
            if (tick % 120 == 0) {
                each.add(setting.scene());
            }
        }
        return each;
    }

    private Surface surface() {
        return ride.laid().pieces(ride.garden()).all().getFirst().top().getFirst();
    }

    @Test
    void theGardenIsTheOneThatStandsAnywhereAndTheSceneAloneSaysWhereItIsAsItIsMovedAndTurned() {
        final Scene first = ride.scene();
        assertEquals(new Path(Ride.TABLE, "table"), first.thing(Ride.GARDEN).attached().parent().orElseThrow());
        assertEquals(new Path(Ride.SHUTTLE, "deck"), first.thing(Ride.TABLE).attached().parent().orElseThrow());
        final Frame set = first.thing(Ride.GARDEN).attached().stands();
        final List<Scene> each = rode(0, "0,-30,0,20", ":20");
        final Scene last = each.getLast();
        assertEquals(set, last.thing(Ride.GARDEN).attached().stands(), "where it was set on the turntable, to the bit");
        final Spot before = first.frame(GARDEN).outward(new Spot(0, 0, 0));
        final Spot after = last.frame(GARDEN).outward(new Spot(0, 0, 0));
        assertTrue(after.along() - before.along() > 2_000, "gone with the shuttle: " + after);
        assertEquals(before.up(), after.up(), 1e-6, "at the height it was set at");
        final Spot ahead = last.frame(GARDEN).outward(new Spot(0, 0, 100)).minus(after);
        assertTrue(Math.abs(ahead.across()) > 5 || ahead.along() < 99, "and turned with the turntable: " + ahead);
        assertEquals(100, ahead.length(), 1e-6, "neither stretched nor tilted");
        assertEquals(0, ahead.up(), 1e-6);
    }

    @Test
    void whoeverLandsOnItIsCarriedWithItStandingOnItsGroundWhereTheyLanded() {
        for (int figure = 0; figure < 2; figure++) {
            final String landing = figure == 0 ? "CONTROL:1.2" : "F;:1.5";
            final List<Scene> each = rode(figure, "-3,-2,0,3", landing + ";:16");
            final Scene landed = each.get(3);
            final Scene last = each.getLast();
            assertTrue(last.thing("the figure").attached().parent().orElseThrow().toString().startsWith(Ride.GARDEN),
                    "attached to the garden: " + last.thing("the figure").attached().parent());
            // in the garden's own frame it has not moved, and it is on the garden's ground there
            final Spot was = landed.frame(GARDEN).inward(landed.frame(FIGURE).at());
            final Spot is = last.frame(GARDEN).inward(last.frame(FIGURE).at());
            assertTrue(is.minus(was).length() < 2, "where it landed, in the garden's frame: " + was + " and " + is);
            assertEquals(surface().high(is.across(), is.along()), is.up(), figure == 0 ? 3 : 30);
            // while over the ground it has gone a long way, and round
            final Spot went = last.frame(FIGURE).at().minus(landed.frame(FIGURE).at());
            assertTrue(went.length() > 1_500, "carried far over the ground: " + went);
        }
    }

    @Test
    void walkingOnItWhileItIsCarriedFollowsItsGroundAsOnAGardenThatStandsStill() {
        final List<Scene> each = rode(0, "0,0,0,3", "CONTROL:1.2;:3;SHIFT+W:1.2;:1");
        final Scene before = each.get(3);
        final Scene last = each.getLast();
        final Spot was = before.frame(GARDEN).inward(before.frame(FIGURE).at());
        final Spot is = last.frame(GARDEN).inward(last.frame(FIGURE).at());
        assertTrue(is.minus(was).length() > 200, "it has walked some metres across the garden: " + was + " to " + is);
        assertEquals(surface().high(is.across(), is.along()), is.up(), 3, "and is on its ground there");
        assertTrue(Math.abs(is.across()) < 500 && Math.abs(is.along()) < 750, "still within its walls");
    }
}
