package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.offroad.Rotor;
import melons.innocent.parts.core.PartAt;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** What a car's parts do as its wheels turn and are turned, in the car's own frame. */
interface AtWheels {

    /** Whether {@code part} stays down with the wheels as the body rolls and pitches over them. */
    boolean stays(PartAt part);

    /**
     * How far each part has moved, the front wheels turned {@code steer} degrees to the right and the car rolled
     * {@code rolled} centimetres ahead.
     */
    Function<PartAt, Mat4> moved(double steer, double rolled);

    /** How far each part that spins has moved, the rotor and the propeller as {@code rotor} has them. */
    default Function<PartAt, Mat4> spun(final Rotor rotor) {
        return part -> new Mat4();
    }

    /** How far each part of a rotor made fast to it has moved, each of those as {@code fans} have it. */
    default Function<PartAt, Mat4> fanned(final List<RoughShown.Fanned> fans) {
        return part -> new Mat4();
    }

    /**
     * Where the middle of the wheel is that {@code part} goes up and down with, the car standing, in its own frame;
     * nothing, where it goes with the body, or where that is not said.
     */
    default Optional<Vec3> middle(final PartAt part) {
        return Optional.empty();
    }
}
