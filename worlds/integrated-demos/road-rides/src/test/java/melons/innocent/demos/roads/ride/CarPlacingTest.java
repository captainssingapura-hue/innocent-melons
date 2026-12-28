package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.glm.model.Santana;
import melons.innocent.parts.core.PartAt;
import org.junit.jupiter.api.Test;

/**
 * The GLM car drawn where the road's car is: its middle of mass over where it meets the road, its front axle ahead the
 * way it heads, its body rolled and pitched the way its engine says and its wheels left on the road, and its driver's
 * eyes on its left over its seat.
 */
class CarPlacingTest {

    private final GlmCar car = new GlmCar();
    private final CarPlacing placing = new CarPlacing(car);

    private Vec3 at(final Mat4 by, final Vec3 point) {
        final Mat4 there = by.times(new Mat4(point));
        return new Vec3(there.at(0, 3), there.at(1, 3), there.at(2, 3));
    }

    private CarShown shown(final double heading, final double roll, final double pitch) {
        return new CarShown(new Vec3(1_000, 50, 2_000), heading, 0, 0, roll, pitch, 0, 0, 0);
    }

    @Test
    void itsFrontAxleIsAheadOfItsMiddleTheWayItHeads() {
        final Vec3 axle = at(placing.carried(shown(90, 0, 0)), new Vec3(0, 0, 0));
        assertEquals(1_000 + car.ahead(), axle.x(), 1e-6, "heading east, its front axle is east of its middle");
        assertEquals(2_000, axle.z(), 1e-6);
        assertEquals(50, axle.y(), 1e-6);
        final Vec3 eyes = placing.eyes(shown(0, 0, 0), 0);
        assertTrue(eyes.x() < 1_000 && eyes.y() > 150, "its driver sits on its left, eyes over the seat");
    }

    @Test
    void itsBodyRollsAndPitchesAndItsWheelsStayOnTheRoad() {
        final PartAt part = car.built().placed().keySet().stream().filter(p -> p.part().name().equals("tyre"))
                .findFirst().orElseThrow();
        final PartAt body = car.built().placed().keySet().stream().filter(p -> !p.part().name().contains("tyre")
                && !p.part().name().contains("wheel") && !p.part().name().contains("hub")
                && !p.part().name().contains("brake")).findFirst().orElseThrow();
        final Vec3 right = new Vec3(80, 100, -car.ahead());
        final Vec3 level = at(placing.moved(body, shown(0, 0, 0)), right);
        final Vec3 rolled = at(placing.moved(body, shown(0, 0.05, 0)), right);
        final Vec3 nose = at(placing.moved(body, shown(0, 0, 0.05)), new Vec3(0, 100, 100));
        assertTrue(rolled.y() < level.y(), "rolled to the right, its right side goes down");
        assertTrue(nose.y() > 100, "pitched nose up, its nose goes up");
        final Vec3 tyre = at(placing.moved(part, shown(0, 0.05, 0.05)), new Vec3(0, 0, 0));
        assertEquals(0, tyre.y(), 1e-6, "a tyre is not moved by the body");
    }

    /** Its middle stays where the body has it; its top goes to the right as the front wheels do. */
    @Test
    void theSaloonsSteeringWheelTurnsWithItsFrontWheelsOnItsBody() {
        final GlmCar saloon = new GlmCar(true);
        final CarPlacing its = new CarPlacing(saloon);
        final PartAt rim = part(saloon, "steering wheel rim");
        final PartAt column = part(saloon, "steering column");
        final Vec3 middle = new Santana().steering().middle();
        final Vec3 top = middle.plus(new Vec3(0, 17, 0));
        final CarShown right = new CarShown(new Vec3(0, 0, 0), 0, 0, 0, 0.05, 0.03, 1, 3, 0);
        final Mat4 body = its.moved(column, right);
        assertEquals(0, at(its.moved(rim, right), middle).minus(at(body, middle)).length(), 1e-9);
        assertTrue(at(its.moved(rim, right), top).x() > at(body, top).x() + 10, "its top to the right");
    }

    private PartAt part(final GlmCar of, final String name) {
        return of.built().placed().keySet().stream().filter(p -> p.part().name().equals(name)).findFirst()
                .orElseThrow();
    }

    @Test
    void fromItsSeatItsOwnBodyStandsStillHoweverItRollsAndPitches() {
        final PartAt body = car.built().placed().keySet().stream().filter(p -> !p.part().name().contains("tyre")
                && !p.part().name().contains("wheel") && !p.part().name().contains("hub")
                && !p.part().name().contains("brake")).findFirst().orElseThrow();
        final Vec3 bonnet = new Vec3(30, 95, 60);
        final CarShown level = shown(40, 0, 0);
        final CarShown moved = shown(40, 0.06, -0.04);
        final Vec3 was = seen(placing.seat(level, 0, 0), at(placing.carried(level).times(placing.moved(body, level)),
                bonnet));
        final Vec3 is = seen(placing.seat(moved, 0, 0), at(placing.carried(moved).times(placing.moved(body, moved)),
                bonnet));
        assertEquals(0, was.minus(is).length(), 1e-6, "a point of its body is where it was in the view");
        final Camera tilted = placing.seat(shown(0, 0.06, 0), 0, 0);
        assertTrue(tilted.right().y() < -0.01, "rolled to the right, its view is rolled to the right with it");
        assertEquals(1, placing.seat(level, 0, 0).up().y(), 1e-9, "level, it looks level");
    }

    @Test
    void fromItsSeatRoundToEitherSideAndBackBetweenTheSeats() {
        final CarShown north = shown(0, 0, 0);
        assertTrue(placing.seat(north, 90, 0).ahead().x() > 0.99, "to its right");
        assertTrue(placing.seat(north, -90, 0).ahead().x() < -0.99, "to its left");
        assertTrue(placing.seat(north, 180, 0).ahead().z() < -0.99, "back");
        assertEquals(1_000, placing.eyes(north, 180).x(), 1e-6, "from the car's middle");
    }

    private Vec3 seen(final Camera camera, final Vec3 point) {
        final Vec3 from = point.minus(camera.eye());
        return new Vec3(from.dot(camera.right()), from.dot(camera.up()), from.dot(camera.ahead()));
    }
}
