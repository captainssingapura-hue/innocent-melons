package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.WalkEngine;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A stair inside a block of flats, as the block has it: a flight up from the ground floor, a landing, and a flight
 * back to the storey above, between walls. Gone up and down with no window, by figures of two sizes and by the robot.
 */
class StairsWalkedTest {

    /** Block 45's stair: before its foot, its landing on the one side and the other, and the storey above. */
    private static final double UP = 4_168;
    private static final double BACK = 4_298;
    private static final double FOOT = -42_930;
    private static final double LANDING = -42_530;
    private static final double GROUND = 2;
    private static final double STOREY = 362;

    private final Town town = new Town(new Flats());

    /** Steps that walk a figure from spot to spot over the ground, turning to face each, and then stand. */
    private static final class Along implements Source {

        private final List<Vec3> spots;
        private final int steps;
        private Vec3 feet;
        private double yaw;
        private int next;

        Along(final List<Vec3> spots, final double yaw, final int steps) {
            this.spots = spots;
            this.steps = steps;
            this.yaw = yaw;
            this.feet = spots.getFirst();
        }

        @Override
        public Step step(final long step, final int left) {
            while (next < spots.size() && Math.hypot(spots.get(next).x() - feet.x(), spots.get(next).z() - feet.z())
                    < 15) {
                next++;
            }
            if (next >= spots.size()) {
                return new Step();
            }
            final double to = Math.toDegrees(Math.atan2(spots.get(next).x() - feet.x(), spots.get(next).z()
                    - feet.z()));
            final double off = ((to - yaw) % 360 + 540) % 360 - 180;
            final double turn = Math.clamp(off, -4, 4);
            yaw += turn;
            return new Step(Math.abs(off) > 20 ? Set.of("SHIFT") : Set.of("W", "SHIFT"), List.of(), turn, 0, false, 0,
                    0, false);
        }

        @Override
        public boolean over(final long taken) {
            return taken >= steps;
        }

        @Override
        public long length() {
            return steps;
        }

        @Override
        public boolean ends() {
            return true;
        }
    }

    /** How high the figure is at the end, gone by {@code spots} from where it is set down, at the first. */
    private double walked(final boolean robot, final double size, final List<Vec3> spots) {
        final InScene setting = new InScene(new TownScene(town).scene());
        setting.sized(size);
        final WalkEngine engine = robot ? new FourWalk(setting) : new SurfaceWalk(setting);
        final Engines engines = new Engines(setting, List.of(engine));
        final double yaw = spots.get(1).z() > spots.get(0).z() ? 0 : 180;
        final Along along = new Along(spots, yaw, (int) (120 * 16 / size));
        final Vec3 start = spots.getFirst().plus(new Vec3(0, 2, 0));
        engines.sent(start, yaw);
        final Flown flown = new Flown(along, Optional.empty(), Optional.empty(), (x, z) -> 0, new Bot(),
                new Aloft(start, yaw, 3), new KeptOut(setting), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
            along.feet = flown.shown(1).feet();
        }
        System.out.println(String.format(Locale.ENGLISH, "STAIRS %s at %.1f, by %d of %d spots, ending at %s: %s",
                robot ? "the robot" : "a figure", size, along.next, spots.size(), flown.shown(1).feet(),
                engines.said().lines().findFirst().orElse("")));
        assertEquals(spots.size(), along.next, "it came to every spot");
        return flown.shown(1).feet().y();
    }

    private List<Vec3> up() {
        return List.of(new Vec3(UP, GROUND, FOOT), new Vec3(UP, 0, LANDING), new Vec3(BACK, 0, LANDING),
                new Vec3(BACK, 0, FOOT));
    }

    private List<Vec3> down() {
        return List.of(new Vec3(BACK, STOREY, FOOT), new Vec3(BACK, 0, LANDING), new Vec3(UP, 0, LANDING),
                new Vec3(UP, 0, FOOT));
    }

    @Test
    void aFigureGoesUpToTheStoreyAboveAndDownAgain() {
        for (final double size : new double[] {1, 0.7}) {
            assertEquals(STOREY, walked(false, size, up()), 1);
            assertEquals(GROUND, walked(false, size, down()), 1);
        }
    }

    @Test
    void theRobotGoesUpAndDownItToo() {
        assertEquals(STOREY, walked(true, 0.8, up()), 1);
        assertEquals(GROUND, walked(true, 0.8, down()), 1);
    }
}
