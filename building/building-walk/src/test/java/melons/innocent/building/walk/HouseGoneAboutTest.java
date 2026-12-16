package melons.innocent.building.walk;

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
import melons.innocent.testkit.umbrella.Stand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Buildings gone about as umbrella objects, with no window, standing square and turned by 30 degrees: in at the house's
 * door, up its stair to the room above, stopped by its glass, and over its parapet onto its roof; up the container
 * house's outer stair onto its deck; and the robot dog in at the door. The scene names the room at each.
 */
class HouseGoneAboutTest {

    private final List<Frame> stood = List.of(new Frame(), new Frame(new Spot(-400, 0, 250), 30));

    private record Ended(WalkEngine engine, Spot feet, Optional<String> room) {
    }

    private Ended gone(final int which, final Frame stands, final Function<InScene, WalkEngine> by, final Spot from,
                       final double yaw, final String script) {
        final Stand stand = new Stand(new BuildingScenes().subjects().get(which));
        stand.standing(stands);
        final InScene setting = new InScene(stand.scene());
        final WalkEngine engine = by.apply(setting);
        final Spot at = stands.outward(from);
        final Spot ahead = stands.turned().turned(new Spot(0, 0, 1));
        final Flown flown = new Flown(new Scripted(script), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), new Aloft(new Vec3(at.across(), at.up(), at.along()),
                yaw + Math.toDegrees(Math.atan2(ahead.across(), ahead.along())), 3), new KeptOut(setting), engine);
        final long began = System.nanoTime();
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        final Vec3 feet = flown.shown(1).feet();
        final Spot is = new Spot(feet.x(), feet.y(), feet.z());
        final Ended ended = new Ended(engine, stands.inward(is), stand.scene().space(is.plus(new Spot(0, 90, 0)))
                .map(Object::toString));
        System.out.printf("HOUSE %d %s to %s in %s, %.0f us a step: %s%n", which, script, ended.feet(), ended.room(),
                (System.nanoTime() - began) / 1e3 / flown.steps(), engine.said().lines().findFirst().orElse(""));
        return ended;
    }

    @Test
    void inAtTheDoorAndUpTheStairToTheRoomAbove() {
        for (final Frame stands : stood) {
            final Ended in = gone(0, stands, SurfaceWalk::new, new Spot(0, 30, 600), 180,
                    "CONTROL:0.6;SHIFT+W:2.95;@90:0.3;SHIFT+W:1.1;:0.2");
            assertEquals(Doing.ON_ITS_FEET, in.engine().doing(), in.engine().said());
            assertEquals(Optional.of("the house / ground floor / room"), in.room());
            final Ended up = gone(0, stands, SurfaceWalk::new, new Spot(0, 30, 600), 180,
                    "CONTROL:0.6;SHIFT+W:2.95;@90:0.3;SHIFT+W:1.2;@90:0.3;SHIFT+W:2;:0.3");
            assertEquals(Doing.ON_ITS_FEET, up.engine().doing(), up.engine().said());
            assertEquals(300, up.feet().up(), 0.5, "on the floor above: " + up.feet());
            assertEquals(Optional.of("the house / floor 1 / room"), up.room());
        }
    }

    @Test
    void itsGlassStopsWhoFliesAtItAndItsRoofBearsThem() {
        for (final Frame stands : stood) {
            final Ended glass = gone(0, stands, SurfaceWalk::new, new Spot(300, 60, 700), 180, "SHIFT+W:3");
            assertEquals(350 + 32, glass.feet().along(), 12, "outside its front: " + glass.feet());
            final Ended roof = gone(0, stands, SurfaceWalk::new, new Spot(0, 720, 600), 180,
                    "SHIFT+W:2;CONTROL:1;:0.5");
            assertEquals(Doing.ON_ITS_FEET, roof.engine().doing(), roof.engine().said());
            assertEquals(600, roof.feet().up(), 0.5, "on its roof: " + roof.feet());
        }
    }

    @Test
    void theRobotDogGoesInAtTheDoor() {
        for (final Frame stands : stood) {
            final Ended dog = gone(0, stands, FourWalk::new, new Spot(0, 60, 600), 180, "F;:1;W:2.2;:0.5");
            assertEquals(Doing.ON_ITS_FEET, dog.engine().doing(), dog.engine().said());
            assertEquals(Optional.of("the house / ground floor / room"), dog.room(), "in: " + dog.feet());
        }
    }

    @Test
    void upTheContainerHousesOuterStairOntoItsDeck() {
        for (final Frame stands : stood) {
            final Ended deck = gone(1, stands, SurfaceWalk::new, new Spot(0, 30, 1_000), 180,
                    "CONTROL:0.6;SHIFT+W:3.6;:0.4");
            assertEquals(Doing.ON_ITS_FEET, deck.engine().doing(), deck.engine().said());
            assertTrue(deck.feet().up() > 250, "up on its deck: " + deck.feet());
        }
    }
}
