package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import java.util.List;
import melons.innocent.glm.testdrive.Wheeling;
import melons.innocent.parts.core.PartAt;

/**
 * Where the GLM car is drawn as the road's car has it, in centimetres: the whole of it where its middle meets the
 * road, headed as it heads and laid on the road as that climbs and falls across; its body, every part but those at its
 * wheels, rolled and pitched on its springs about the road under its middle of mass and pressed down as they are; and
 * at each wheel its parts steered and turning as the GLM's own test drive turns them, and its steering wheel, which is
 * on the body, too ({@link Wheeling}). Its own frame is as it is made: its front axle's middle on the ground at nought,
 * ahead along, its right across.
 *
 * @param car      the car
 * @param wheeling how its wheels turn
 */
record CarPlacing(GlmCar car, Wheeling wheeling) {

    /** How wide the view from its seat is, top to bottom, in degrees; and from how near it sees, in centimetres. */
    private static final double FIELD = 62;
    private static final double NEAR = 4;

    CarPlacing(final GlmCar car) {
        this(car, car.wheeling());
    }

    /** What carries the car as it is made to where {@code it} is. */
    Mat4 carried(final CarShown it) {
        return moved(it.at()).times(yawed(Math.toRadians(it.heading()))).times(pitched(it.climb())).times(rolled(
                it.bank())).times(moved(new Vec3(0, 0, car.ahead())));
    }

    /** How {@code part} is moved in the car's own frame, it as {@code it} has it. */
    Mat4 moved(final PartAt part, final CarShown it) {
        final String name = part.part().name();
        final String what = name.startsWith("front ") ? name.substring("front ".length()) : name;
        final Mat4 moved = wheeling.moved(part, it.steer(), it.rolled());
        return wheel().contains(what) ? moved : body(it).times(moved);
    }

    /** What turns with a wheel, at the front called after its corner: the GLM test drive's own list. */
    private List<String> wheel() {
        return List.of("wheel carrier", "hub", "brake disc", "brake shield", "brake caliper", "wheel", "tyre");
    }

    /** Where its driver's eyes are, it as {@code it} has it, they turned {@code round} degrees to the right. */
    Vec3 eyes(final CarShown it, final double round) {
        final Mat4 at = carried(it).times(body(it)).times(moved(car.eyes().turned(round)));
        return new Vec3(at.at(0, 3), at.at(1, 3), at.at(2, 3));
    }

    /**
     * The view from its driver's seat, it as {@code it} has it, the driver looking {@code round} degrees to the right
     * of the way the car points and {@code down} degrees under it: fixed to the body, which the seat is bolted to,
     * so it rolls and pitches as the body does on its springs and tilts as the road does. From it the car's own body
     * stands still and the world is what moves.
     */
    Camera seat(final CarShown it, final double round, final double down) {
        final Mat4 by = carried(it).times(body(it));
        final Vec3 across = new Vec3(by.at(0, 0), by.at(1, 0), by.at(2, 0)).unit();
        final Vec3 forward = new Vec3(by.at(0, 2), by.at(1, 2), by.at(2, 2)).unit();
        final Vec3 over = forward.cross(across);
        final Vec3 looking = car.eyes().looking(round, down);
        final Vec3 ahead = across.times(looking.x()).plus(over.times(looking.y())).plus(forward.times(looking.z()))
                .unit();
        final Vec3 right = over.cross(ahead).unit();
        return new Camera(eyes(it, round), right, ahead.cross(right), ahead, FIELD, NEAR);
    }

    /** Its body on its springs, about the road under its middle of mass. */
    private Mat4 body(final CarShown it) {
        return moved(new Vec3(0, -it.heave(), -car.ahead())).times(pitched(it.pitch())).times(rolled(it.roll()))
                .times(moved(new Vec3(0, 0, car.ahead())));
    }

    private Mat4 moved(final Vec3 by) {
        return new Mat4(by);
    }

    /** Turned {@code y} round from ahead toward the right, as a compass goes. */
    private Mat4 yawed(final double y) {
        return new Mat4(new double[] {Math.cos(y), 0, Math.sin(y), 0, 0, 1, 0, 0, -Math.sin(y), 0, Math.cos(y), 0,
            0, 0, 0, 1});
    }

    /** Its nose {@code p} up. */
    private Mat4 pitched(final double p) {
        return new Mat4(new double[] {1, 0, 0, 0, 0, Math.cos(p), Math.sin(p), 0, 0, -Math.sin(p), Math.cos(p), 0,
            0, 0, 0, 1});
    }

    /** Its right side {@code r} down. */
    private Mat4 rolled(final double r) {
        return new Mat4(new double[] {Math.cos(r), Math.sin(r), 0, 0, -Math.sin(r), Math.cos(r), 0, 0, 0, 0, 1, 0,
            0, 0, 0, 1});
    }
}
