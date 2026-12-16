package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Doing;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.WalkEngine;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The engines there are, gone about among umbrella objects with no window: flown at a wall, walked through a doorway,
 * climbed onto a table and run up a spiral ramp, on two legs and on four, with what is gone about standing square and
 * then turned, moved and raised. It comes out the same, turned and moved.
 */
class GoneAboutTest {

    private final Frame square = new Frame();
    private final Frame turned = new Frame(new Spot(250, 0, -130), 30);

    private record Ended(WalkEngine engine, Spot feet, double cost) {
    }

    /** Subject {@code which} standing so, and a figure beginning at {@code from} of its frame, going {@code script}. */
    private Ended gone(final int which, final Frame stands, final Function<InScene, WalkEngine> by, final Spot from,
                       final double yaw, final String script) {
        final Stand stand = new Stand(new Subjects().all().get(which));
        stand.standing(stands);
        final InScene setting = new InScene(stand.scene());
        final WalkEngine engine = by.apply(setting);
        final Spot at = stands.outward(from);
        final Spot ahead = stands.turned().turned(new Spot(0, 0, 1));
        final Aloft first = new Aloft(new Vec3(at.across(), at.up(), at.along()),
                yaw + Math.toDegrees(Math.atan2(ahead.across(), ahead.along())), 3);
        final Flown flown = new Flown(new Scripted(script), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), first, new KeptOut(setting), engine);
        final long began = System.nanoTime();
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        final Vec3 feet = flown.shown(1).feet();
        final Ended ended = new Ended(engine, stands.inward(new Spot(feet.x(), feet.y(), feet.z())),
                (System.nanoTime() - began) / 1e3 / flown.steps());
        System.out.printf("GONE %d %s to %s, %.0f us a step: %s%n", which, script, ended.feet(), ended.cost(),
                engine.said().lines().findFirst().orElse(""));
        return ended;
    }

    @Test
    void flownAtAWallItStopsThereAndOverALowOneItGoesIn() {
        for (final Frame stands : new Frame[] {square, turned}) {
            // in the right room, flown at the wall between, beside the doorway
            final Ended wall = gone(1, stands, SurfaceWalk::new, new Spot(200, 30, 110), -90, "W:2");
            assertEquals(5 + 32, wall.feet().across(), 12, "stopped by the wall: " + wall.feet());
            // in from outside over the low wall at the front: too low it is stopped, and over it it goes in
            final Ended low = gone(1, stands, SurfaceWalk::new, new Spot(200, 60, -450), 0, "SHIFT+W:2.5");
            assertEquals(-210 - 32, low.feet().along(), 12, "stopped by the low wall: " + low.feet());
            final Ended over = gone(1, stands, SurfaceWalk::new, new Spot(200, 95, -450), 0, "SHIFT+W:2.5");
            assertTrue(over.feet().along() > -200 + 32, "in over the low wall: " + over.feet());
        }
    }

    @Test
    void itWalksThroughTheDoorwayAndIsStoppedByTheFarWall() {
        for (final Frame stands : new Frame[] {square, turned}) {
            final Ended two = gone(1, stands, SurfaceWalk::new, new Spot(250, 30, 0), -90, "CONTROL:0.6;W:2;:0.3");
            assertEquals(Doing.ON_ITS_FEET, two.engine().doing(), two.engine().said());
            assertEquals(2, two.feet().up(), 0.5, "on the floor: " + two.feet());
            assertEquals(-405 + 32, two.feet().across(), 8, "by the far wall: " + two.feet());
            final Ended four = gone(1, stands, FourWalk::new, new Spot(250, 60, 0), -90, "F;:1;W:3;:0.5");
            assertEquals(Doing.ON_ITS_FEET, four.engine().doing(), four.engine().said());
            assertTrue(four.feet().across() < -250, "the dog through the doorway: " + four.feet());
        }
    }

    @Test
    void itClimbsOntoTheTable() {
        for (final Frame stands : new Frame[] {square, turned}) {
            final Ended ended = gone(0, stands, SurfaceWalk::new, new Spot(-20, 30, -200), 0,
                    "CONTROL:0.6;SHIFT+W:1.25;:1.2");
            assertEquals(Doing.ON_ITS_FEET, ended.engine().doing(), ended.engine().said());
            assertEquals(76, ended.feet().up(), 0.5, "on the table: " + ended.feet());
        }
    }

    @Test
    void itRunsUpTheRampAndAroundOverWhereItBegan() {
        for (final Frame stands : new Frame[] {square, turned, new Frame(new Spot(0, 200, 0), 200)}) {
            // from over its foot, round the middle 7 m out: at 7.6 m a second a turn is 5.8 s
            final Ended ended = gone(2, stands, SurfaceWalk::new, new Spot(40, 40, 699), 90,
                    "CONTROL:0.6;W+@360:5.78;:0.4");
            assertEquals(Doing.ON_ITS_FEET, ended.engine().doing(), ended.engine().said());
            assertEquals(350, ended.feet().up(), 40, "a turn up: " + ended.feet());
            assertEquals(700, Math.hypot(ended.feet().across(), ended.feet().along()), 120, "on it: " + ended.feet());
        }
    }
}
