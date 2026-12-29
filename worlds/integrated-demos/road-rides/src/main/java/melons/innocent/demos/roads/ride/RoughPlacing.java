package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import melons.innocent.core.motion.Spot;
import melons.innocent.parts.core.PartAt;

/**
 * Where a car off the road is drawn, in centimetres: the whole of it as its body is turned; and what goes with a wheel
 * as high as that wheel is on its spring, steered and turned as that one is.
 *
 * @param car    the car
 * @param wheels what its parts do as its wheels turn
 */
record RoughPlacing(Driveable car, AtWheels wheels) {

    /** How wide the view from its seat is, top to bottom, in degrees; and from how near it sees. */
    private static final double FIELD = 62;
    private static final double NEAR = 4;

    /** What carries the car as it is made to where {@code it} is. */
    Mat4 carried(final RoughShown it) {
        final Vec3 across = way(it, new Spot(1, 0, 0));
        final Vec3 up = way(it, new Spot(0, 1, 0));
        final Vec3 ahead = way(it, new Spot(0, 0, 1));
        return new Mat4(new double[] {across.x(), up.x(), ahead.x(), it.at().x(), across.y(), up.y(), ahead.y(),
            it.at().y(), across.z(), up.z(), ahead.z(), it.at().z(), 0, 0, 0, 1});
    }

    private Vec3 way(final RoughShown it, final Spot own) {
        final Spot way = it.turned().turned(own);
        return new Vec3(way.across(), way.up(), way.along());
    }

    /** How each part is moved in the car's own frame, it as {@code it} has it. */
    Function<PartAt, Mat4> parts(final RoughShown it) {
        final List<Function<PartAt, Mat4>> each = new ArrayList<>();
        it.wheels().forEach(wheel -> each.add(wheels.moved(it.steer(), wheel.rolled())));
        final Function<PartAt, Mat4> body = wheels.moved(it.steer(), 0);
        return part -> wheels.middle(part).map(middle -> {
            final int nearest = nearest(it.wheels(), middle);
            return new Mat4(new Vec3(0, it.wheels().get(nearest).up(), 0)).times(each.get(nearest).apply(part));
        }).orElseGet(() -> body.apply(part));
    }

    private int nearest(final List<RoughShown.Of> all, final Vec3 middle) {
        int nearest = 0;
        for (int k = 1; k < all.size(); k++) {
            nearest = off(all.get(k), middle) < off(all.get(nearest), middle) ? k : nearest;
        }
        return nearest;
    }

    private double off(final RoughShown.Of wheel, final Vec3 middle) {
        return wheel.middle().minus(middle).length();
    }

    /**
     * The view from its driver's seat, it as {@code it} has it, the driver looking {@code round} degrees to the right
     * of the way it points and {@code down} degrees under it: fixed to the body, however that is turned.
     */
    Camera seat(final RoughShown it, final double round, final double down) {
        return seen(it, car.eyes().turned(round), car.eyes().looking(round, down), FIELD);
    }

    /**
     * The view from {@code own} in its own frame, {@code looking} that way in it, {@code field} degrees from top to
     * bottom: fixed to the body, however that is turned.
     */
    Camera seen(final RoughShown it, final Vec3 own, final Vec3 looking, final double field) {
        final Mat4 eyes = carried(it).times(new Mat4(own));
        final Vec3 up = way(it, new Spot(0, 1, 0));
        final Vec3 ahead = way(it, new Spot(1, 0, 0)).times(looking.x()).plus(up.times(looking.y())).plus(way(it,
                new Spot(0, 0, 1)).times(looking.z())).unit();
        final Vec3 right = up.cross(ahead).unit();
        return new Camera(new Vec3(eyes.at(0, 3), eyes.at(1, 3), eyes.at(2, 3)), right, ahead.cross(right), ahead,
                field, NEAR);
    }
}
