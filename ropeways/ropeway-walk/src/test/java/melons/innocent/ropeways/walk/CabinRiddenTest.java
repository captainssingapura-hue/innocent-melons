package melons.innocent.ropeways.walk;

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
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.ropeways.machine.Lifts;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.testkit.umbrella.AtWork;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The walks' own figure rides a cabin, with no window: set down in one in the lower station, it is carried up. */
class CabinRiddenTest {

    private static final double TICK = 1.0 / 120;
    private static final Path FIGURE = new Path("the figure");

    @Test
    void theBotSetDownInACabinInTheLowerStationIsCarriedOutAndUpTheLine() {
        final RopewayBeside lift = new RopewayBeside("the lift", new Ropeway(new Lifts().gondola(), new Spot(0, 0,
                0), new Spot(0, 9_000, 40_000), (across, along) -> Math.max(0, Math.min(9_000, (along - 3_500)
                        * 0.2535))), new Vec3(0.8, 0.1, 0.1));
        // the cabin that is soonest out of the station on its way up: the furthest ahead that still goes slowly
        final Frame[] frames = lift.in().frames(0);
        int cabin = -1;
        for (int number = 0; number < frames.length; number++) {
            final Spot at = frames[number].at();
            if (at.across() > 0 && at.along() > 100 && at.along() < 800 && (cabin < 0 || at.along()
                    > frames[cabin].at().along())) {
                cabin = number;
            }
        }
        assertTrue(cabin >= 0, "a cabin stands in the lower station, on its way out");
        final double floor = lift.in().ropeway().lift().carrier().floor().y();
        final Spot feet = frames[cabin].outward(new Spot(0, floor, 0));
        final InScene setting = new InScene(lift.into(new Scene().changes()).scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final String at = String.format(Locale.ROOT, "%.2f,%.2f,0,%.2f", feet.across() / 100, feet.along() / 100,
                (feet.up() + 12) / 100);
        final Roaming going = new AtWork(setting, engines, scene -> { }, Map::of, lift::ticked).told(new Flying((x,
                z) -> 0, at, new KeptOut(setting), engines)).roaming(new Scripted("CONTROL:0.6;:150"),
                Optional.empty(), new Skies(new Asked(0)));
        final List<Scene> each = new ArrayList<>();
        double longest = 0;
        for (int tick = 1; !going.over(); tick++) {
            final long began = System.nanoTime();
            going.stepped(TICK);
            longest = Math.max(longest, tick > 240 ? (System.nanoTime() - began) / 1e6 : 0);
            if (tick % 120 == 0) {
                each.add(setting.scene());
            }
        }
        final Scene landed = each.get(3);
        final Scene last = each.getLast();
        final Path carrier = lift.in().path(cabin);
        assertEquals(Optional.of(carrier.thing()), landed.thing("the figure").attached().parent().map(Path::thing),
                "it stands on the cabin's floor: " + landed.thing("the figure").attached());
        final Spot within = last.frame(carrier).inward(last.frame(FIGURE).at());
        assertTrue(Math.abs(within.across()) < 95 && Math.abs(within.along()) < 100 && Math.abs(within.up() - floor)
                < 5, "still in the cabin, on its floor: " + within);
        final double rose = last.frame(FIGURE).at().up() - each.getFirst().frame(FIGURE).at().up();
        assertTrue(rose > 3_000, "and carried up the line, 30 m and more: " + rose);
        System.out.printf(Locale.ROOT, "RIDDEN rose %.0f m in %d s; the longest step %.2f ms%n", rose / 100,
                each.size(), longest);
    }

    @Test
    void theBotSitsOnACabinsBenchByTRidesUpSeatedLookingRoundAndStandsUpInItAtT() {
        final RopewayBeside lift = new RopewayBeside("the lift", new Ropeway(new Lifts().gondola(), new Spot(0, 0,
                0), new Spot(0, 9_000, 40_000), (across, along) -> Math.max(0, Math.min(9_000, (along - 3_500)
                        * 0.2535))), new Vec3(0.8, 0.1, 0.1));
        final Frame[] frames = lift.in().frames(0);
        int cabin = -1;
        for (int number = 0; number < frames.length; number++) {
            final Spot at = frames[number].at();
            if (at.across() > 0 && at.along() > 100 && at.along() < 800 && (cabin < 0 || at.along()
                    > frames[cabin].at().along())) {
                cabin = number;
            }
        }
        final double floor = lift.in().ropeway().lift().carrier().floor().y();
        final Spot feet = frames[cabin].outward(new Spot(0, floor, 0));
        final InScene setting = new InScene(lift.into(new Scene().changes()).scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final String at = String.format(Locale.ROOT, "%.2f,%.2f,0,%.2f", feet.across() / 100, feet.along() / 100,
                (feet.up() + 12) / 100);
        final AtWork work = new AtWork(setting, engines, scene -> { }, Map::of, lift::ticked);
        // down onto its floor, T to sit, the ride with a look to the right on the way, T to stand up
        final Roaming going = work.told(new Flying((x, z) -> 0, at, new KeptOut(setting), engines)).roaming(
                new Scripted("CONTROL:0.6;:0.5;T;:30;@200:1;:60;T;:3"), Optional.empty(), new Skies(new Asked(0)));
        final Path carrier = lift.in().path(cabin);
        boolean sat = false;
        double turned = 0;
        double seatedAt = Double.NaN;
        String offered = "";
        for (int tick = 1; !going.over(); tick++) {
            going.stepped(TICK);
            if (tick == 120) {
                offered = String.join(" | ", work.hints());
            }
            if (tick == 120 * 60) {
                sat = engines.rested().isPresent();
                turned = engines.gaze(1).orElseThrow().facing().x();
                final Scene scene = setting.scene();
                seatedAt = scene.frame(carrier).inward(scene.frame(FIGURE).at()).up();
                assertEquals(Optional.of(carrier.thing()), scene.thing("the figure").attached().parent().map(
                        Path::thing), "attached to its cabin");
                assertTrue(scene.state(carrier).isPresent(), "whose doors are shut on the line");
            }
        }
        assertTrue(offered.contains("SIT"), "in the cabin, its bench is at hand: " + offered);
        assertTrue(sat, "seated on the way up");
        assertTrue(Math.abs(turned) > 0.9, "looking out to one side: " + turned);
        assertTrue(seatedAt > floor - 10 && seatedAt < floor + 60, "about its bench's height: " + seatedAt);
        final Scene last = setting.scene();
        assertTrue(engines.rested().isEmpty(), "up again");
        final Spot within = last.frame(carrier).inward(last.frame(FIGURE).at());
        assertTrue(Math.abs(within.across()) < 95 && Math.abs(within.along()) < 100 && Math.abs(within.up() - floor)
                < 6, "on its feet on the cabin's floor, not out in the air: " + within);
        assertTrue(last.frame(FIGURE).at().up() > 1_500, "well up the line: " + last.frame(FIGURE).at().up());
    }
}
