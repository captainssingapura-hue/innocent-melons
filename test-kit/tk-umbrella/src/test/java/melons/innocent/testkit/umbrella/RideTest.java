package melons.innocent.testkit.umbrella;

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
import melons.innocent.core.moving.Posing;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Riding things that move, with no window: whoever stands on one is carried by the scene alone, wherever it goes and
 * however it turns, and walks about on it, jumps on it and leaves it as on anything that stands still.
 */
class RideTest {

    private static final double TICK = 1.0 / 120;
    private static final Path FIGURE = new Path("the figure");
    private static final String ON = "CONTROL:0.6";

    private final List<Subject> machines = new Machines().all();

    /** How it ended. */
    private record End(Scene scene, double yaw) {

        Spot feet() {
            return scene.frame(FIGURE).at();
        }

        Frame stands() {
            return scene.thing("the figure").attached().stands();
        }

        Optional<String> on() {
            return scene.thing("the figure").attached().parent().map(Path::toString);
        }

        double moved(final String thing, final String part) {
            return scene.state(new Path(thing)).map(Posing.class::cast).map(is -> is.pose().of(part)).orElse(0.0);
        }
    }

    /** The bot, or the dog where {@code figure} is 1, from {@code at} as {@code script} has it; told of every tick. */
    private End rode(final int which, final int figure, final String at, final String script,
                     final BiConsumer<Integer, End> each) {
        final Stand stand = new Stand(machines.get(which));
        final InScene setting = new InScene(stand.scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(figure);
        final Roaming going = new AtWork(stand, setting, engines).told(new Flying((x, z) -> 0, at,
                new KeptOut(setting), engines)).roaming(new Scripted(script), Optional.empty(),
                new Skies(new Asked(0)));
        for (int tick = 1; !going.over(); tick++) {
            going.stepped(TICK);
            each.accept(tick, new End(setting.scene(), going.yaw(1)));
        }
        return new End(setting.scene(), going.yaw(1));
    }

    private End rode(final int which, final int figure, final String at, final String script) {
        return rode(which, figure, at, script, (tick, end) -> { });
    }

    @Test
    void eachHoldsToTheLawsWhereverItsPartsAre() {
        for (final Subject machine : machines) {
            for (final double far : new double[] {0, 37, 400}) {
                final String part = machine.name().contains("table") ? "table" : machine.name().contains("cabin")
                        ? "cabin" : "deck";
                assertEquals(List.of(), new Laws(machine.umbrella().as(new melons.innocent.core.moving.Pose(
                        java.util.Map.of(part, far))), 60).problems(), machine.name() + " at " + far);
            }
        }
    }

    @Test
    void whoeverStandsOnARisingDeckGoesUpWithItAndHasNotMovedOnIt() {
        for (int figure = 0; figure < 2; figure++) {
            final End end = rode(0, figure, "0.4,0.3,20,0.5", (figure == 0 ? ON : "F;:0.6") + ";:9", (tick, now) -> {
                if (tick > 200) {
                    assertEquals(Optional.of("the rising deck / deck"), now.on());
                    assertEquals(20, now.stands().at().up(), 1e-6, "on its floor at tick " + tick);
                    assertEquals(40, now.stands().at().across(), 1e-6);
                }
            });
            assertEquals(420, end.feet().up(), 1e-6);
            assertEquals(20, end.yaw(), 1e-6);
        }
    }

    @Test
    void oneWhoJumpsOnARisingDeckComesDownWhereTheyLeftIt() {
        final End end = rode(0, 0, "0,0,0,0.5", ON + ";:5;SPACE;:2");
        assertEquals(Optional.of("the rising deck / deck"), end.on());
        assertTrue(end.stands().at().minus(new Spot(0, 20, 0)).length() < 0.1, end.stands() + "");
    }

    @Test
    void inACabinOneWalksToItsWallAndOutAtTheFloorItStopsAt() {
        final End walled = rode(1, 0, "0,0,180,0.3", ON + ";:5;SHIFT+W:1");
        assertEquals(Optional.of("the cabin / cabin / floor"), walled.on());
        assertTrue(walled.stands().at().along() > -90, "stopped by the back wall, " + walled.stands());
        assertTrue(walled.feet().up() > 50, "going up meanwhile");
        final End out = rode(1, 0, "0,0,0,0.3", ON + ";:9;SHIFT+W:1.2;:3");
        assertEquals(Optional.of("the cabin / first floor"), out.on());
        assertEquals(510, out.feet().up(), 1e-6);
    }

    @Test
    void onAShuttleAtFullSpeedAJumpStraightUpComesDownOnTheSameSpot() {
        // at 8 m a second from 13 seconds on, when it neither gathers speed nor loses it
        final End end = rode(2, 0, "0,0,0,0.5", ON + ";:11.9;SPACE;:0.9");
        assertEquals(Optional.of("the shuttle / deck / floor"), end.on());
        assertTrue(end.feet().across() < -1_000, "gone far over the ground: " + end.feet());
        assertTrue(end.stands().at().minus(new Spot(0, 20, 0)).length() < 60, end.stands() + "");
    }

    @Test
    void aTurntableTurnsWhoeverIsOnItAndOneOnAShuttleCarriesThemToo() {
        final double[] yaw = new double[2];
        rode(3, 0, "1,0.5,0,0.5", ON + ";:4", (tick, now) -> {
            if (tick == 360) {
                yaw[0] = now.yaw();
            }
            if (tick == 480) {
                yaw[1] = now.yaw();
            }
        });
        assertEquals(30, yaw[1] - yaw[0], 0.5, "a second at 30 degrees a second");
        final End both = rode(4, 0, "-2,1,0,0.6", ON + ";:10");
        assertEquals(Optional.of("the turntable / table / top"), both.on());
        assertTrue(both.yaw() > 250 && both.feet().across() < -900, both.yaw() + ", " + both.feet());
        assertEquals(20, both.stands().at().up(), 1e-6);
    }

    @Test
    void whatWouldComeIntoSomebodyWaitsForThem() {
        // under the cabin, which has gone up and would come down
        final End under = rode(1, 0, "0,-4,0,0.3", ON + ";:7;SHIFT+W:1.25;:30");
        assertEquals(Optional.empty(), under.on());
        final double low = under.moved("the cabin", "cabin");
        assertTrue(low > 175 && low < 215, "waiting over their head: " + low);
        // and on the ground in the shuttle's way
        final End before = rode(2, 0, "-9,0,90,0.3", ON + ";:14");
        assertTrue(before.moved("the shuttle", "deck") > 300 && before.moved("the shuttle", "deck") < 400,
                "waiting before them: " + before.moved("the shuttle", "deck"));
        assertEquals(-900, before.feet().across(), 1e-6);
    }
}
