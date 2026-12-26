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
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.physics.existences.Postures;

import java.util.ArrayList;

/** A figure sits and lies on furniture by the generic operations, with no window. */
class RestedTest {

    private static final double TICK = 1.0 / 120;

    /** What is seen of a run: each second, whether the figure rests, how, and where its hips are drawn. */
    private record Seen(boolean rests, boolean lying, List<Courier.Placed> parts, Vec3 feet, String hints, double yaw,
                        Optional<Vec3> eyes, Optional<Vec3> facing) {
    }

    private Subject furniture() {
        return new Subjects().all().stream().filter(one -> one.name().equals("the furniture")).findFirst()
                .orElseThrow();
    }

    private List<Seen> gone(final int figure, final String at, final String script) {
        final Stand stand = new Stand(furniture());
        final InScene setting = new InScene(stand.scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(figure);
        final AtWork work = new AtWork(stand, setting, engines);
        final Roaming going = work.told(new Flying((x, z) -> 0, at,
                new KeptOut(setting), engines)).roaming(new Scripted(script), Optional.empty(),
                new Skies(new Asked(0)));
        final List<Seen> each = new ArrayList<>();
        for (int tick = 1; !going.over(); tick++) {
            going.stepped(TICK);
            if (tick % 60 == 0) {
                each.add(new Seen(engines.rested().isPresent(), engines.rested().filter(was -> was.posture().equals(
                        new Postures.GenericLying())).isPresent(), engines.drawn(1, false).orElse(List.of()),
                        going.foot(1), String.join(" | ", work.hints()), going.yaw(1), engines.eyes(1), engines.gaze(1).map(held -> held.facing())));
            }
        }
        return each;
    }

    /** The highest and the lowest any corner of the figure's parts is drawn, and how far it reaches along. */
    private double[] reach(final List<Courier.Placed> parts) {
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        double near = Double.MAX_VALUE;
        double far = -Double.MAX_VALUE;
        for (final Courier.Placed part : parts) {
            for (int corner = 0; corner < 8; corner++) {
                final double x = (corner & 1) - 0.5;
                final double y = (corner >> 1 & 1) - 0.5;
                final double z = (corner >> 2) - 0.5;
                final var m = part.stands();
                final double up = m.at(1, 0) * x + m.at(1, 1) * y + m.at(1, 2) * z + m.at(1, 3);
                final double along = m.at(2, 0) * x + m.at(2, 1) * y + m.at(2, 2) * z + m.at(2, 3);
                low = Math.min(low, up);
                high = Math.max(high, up);
                near = Math.min(near, along);
                far = Math.max(far, along);
            }
        }
        return new double[] {low, high, near, far};
    }

    @Test
    void theBotSitsOnTheChairByTAndStandsUpByTAgain() {
        // set down before the chair, facing it: the chair's seat is 60 cm ahead of the floor's middle, at -220 across
        final List<Seen> seen = gone(0, "-2.2,-0.5,0,1", "CONTROL:0.5;:0.5;T;:2;T;:2");
        final Seen before = seen.get(1);
        assertTrue(!before.rests() && before.hints().contains("SIT"), "the chair at hand offers sitting: "
                + before.hints());
        final Seen sat = seen.get(4);
        assertTrue(sat.rests() && !sat.lying(), "seated");
        assertTrue(sat.hints().contains("STAND UP"), sat.hints());
        final double[] reach = reach(sat.parts());
        // its feet near the floor, its head no higher than a seated bot's: some 135 cm over the floor
        assertTrue(reach[0] > -8 && reach[0] < 12, "its feet by the floor: " + reach[0]);
        assertTrue(reach[1] > 120 && reach[1] < 150, "its head as high as one seated: " + reach[1]);
        final Seen up = seen.getLast();
        assertTrue(!up.rests(), "up again");
        assertEquals(2, up.feet().y(), 3, "on the floor: " + up.feet());
    }

    @Test
    void theBotLiesOnTheBedByTheSecondOfWhatIsOfferedAndTheDogIsToldNotYet() {
        // before the bed's right-hand edge... its foot end: the bed's middle is at 230 across, 20 along
        final List<Seen> seen = gone(0, "2.3,-1.4,0,1", "CONTROL:0.5;:0.5;G;:0.5;T;:2");
        assertTrue(seen.get(1).hints().contains("SIT") && seen.get(1).hints().contains("LIE DOWN"), seen.get(1)
                .hints());
        final Seen lain = seen.getLast();
        assertTrue(lain.rests() && lain.lying(), "lying: " + lain.hints());
        final double[] reach = reach(lain.parts());
        assertTrue(reach[1] - reach[0] < 45, "flat, no higher than it is thick: " + (reach[1] - reach[0]));
        assertTrue(reach[0] > 40 && reach[0] < 52, "on the mattress: " + reach[0]);
        assertTrue(reach[3] - reach[2] > 170, "at full length along the bed: " + (reach[3] - reach[2]));
        assertTrue(lain.hints().contains("GET UP"), lain.hints());
        // on its back its face is up, so the view from its own eyes is of what is over it
        assertEquals(1, lain.facing().orElseThrow().y(), 1e-6);
    }

    @Test
    void theRobotDogSitsOnItsHaunchesAndLiesOnItsBelly() {
        final List<Seen> sat = gone(1, "-2.2,-0.6,0,1", "F;:1.5;T;:1.5");
        assertTrue(sat.getLast().rests() && sat.getLast().hints().contains("STAND UP"), sat.getLast().hints());
        final double[] seated = reach(sat.getLast().parts());
        // its rear on the seat, its shoulders higher: from the seat's top to well over it
        assertTrue(seated[0] > 40 && seated[1] > 100 && seated[1] < 135, "on its haunches: " + seated[0] + " to "
                + seated[1]);
        final List<Seen> lain = gone(1, "2.3,-1.5,0,1", "F;:1.5;G;:0.4;T;:1.5");
        assertTrue(lain.getLast().rests() && lain.getLast().lying(), lain.getLast().hints());
        final double[] flat = reach(lain.getLast().parts());
        assertTrue(flat[0] > 40 && flat[1] - flat[0] < 45, "on its belly on the mattress: " + flat[0] + " to "
                + flat[1]);
    }

    @Test
    void seatedItLooksRoundAsFarAsItsHeadAndThenALittleOfItsBodyTurnAndNoFurther() {
        // seated on the chair, which faces ahead; turned by the mouse far to its right, and then far to its left
        final List<Seen> seen = gone(0, "-2.2,-0.5,0,1", "CONTROL:0.5;:0.5;T;:1;@300:1;:0.5;@-600:1;:0.5");
        final Seen right = seen.get(6);
        assertTrue(right.rests(), "still seated");
        assertEquals(105, right.yaw(), 1e-6, "as far to its right as it turns");
        // its face is level and turned as far: to its right, and a little behind
        assertEquals(0, right.facing().orElseThrow().y(), 1e-6);
        assertTrue(right.facing().orElseThrow().x() > 0.9 && right.facing().orElseThrow().z() < 0, "to its right");
        assertEquals(-105, seen.getLast().yaw(), 1e-6, "and to its left");
        // its eyes are a seated bot's: some 86 cm over the seat, whose top is 48 cm over the ground
        assertEquals(134, seen.getLast().eyes().orElseThrow().y(), 4);
        // and it has not moved from its seat
        assertEquals(0, seen.getLast().feet().minus(seen.get(4).feet()).length(), 1e-6);
    }

    @Test
    void gettingUpFromTheBedEitherFigureIsSetDownBesideItWhereThereIsRoomAndNotInItsHeadboard() {
        for (int figure = 0; figure < 2; figure++) {
            final String down = figure == 0 ? "CONTROL:0.5;:0.5" : "F;:1.5";
            final List<Seen> seen = gone(figure, "2.3,-1.5,0,1", down + ";G;:0.4;T;:1.5;T;:2");
            final Seen up = seen.getLast();
            assertTrue(!up.rests(), "up again");
            // the bed is 104 cm across about 230 cm, and its headboard is at its far end: beside it, on the floor
            assertTrue(Math.abs(up.feet().x() - 230) > 52 + 20, "beside the bed, clear of it: " + up.feet());
            assertEquals(2, up.feet().y(), 3, "on the floor: " + up.feet());
            assertTrue(up.feet().z() < 20 + 102, "and not at its headboard: " + up.feet());
        }
    }
}
