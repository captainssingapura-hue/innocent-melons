package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.parts.core.PartAt;

import java.util.function.Function;

/**
 * The motorcycle as it is ridden at a moment, worked out to be drawn: what carries the whole of it, leaned (and, on a
 * road, turned to its heading and moved to where it is); how each of its parts is moved within it, its front end
 * turned and its wheels, it may be, turning; which figure rides; the rider's body as it sits, in its own frame; and
 * what puts it where it sits on the motorcycle, as large as it stands, before the whole is carried.
 *
 * @param leaned  what carries the motorcycle and its rider
 * @param steered how each of the motorcycle's parts is moved within it
 * @param figure  which figure rides, counted from nought; none, where there is no such figure
 * @param rig     the rider's body as it sits
 * @param placed  what puts the rider on the seat
 */
public record Ride(Mat4 leaned, Function<PartAt, Mat4> steered, int figure, Rig rig, Mat4 placed) {

    /**
     * {@code bike} on its bench, its bars turned {@code steer} and the whole leaned {@code lean}, degrees; figure
     * {@code figure} riding it, sat as {@code sitting} found, put on it by {@code seating}.
     */
    public Ride(final BikeRidden bike, final double steer, final double lean, final int figure,
                final Sitting sitting, final Seating seating) {
        this(bike.leaned(lean), bike.each(steer), figure, sitting.rig(), seating.placed());
    }
}
