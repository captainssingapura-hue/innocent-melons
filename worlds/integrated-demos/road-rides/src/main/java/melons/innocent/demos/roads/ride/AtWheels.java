package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import java.util.function.Function;
import melons.innocent.parts.core.PartAt;

/** What a car's parts do as its wheels turn and are turned, in the car's own frame. */
interface AtWheels {

    /** Whether {@code part} stays down with the wheels as the body rolls and pitches over them. */
    boolean stays(PartAt part);

    /**
     * How far each part has moved, the front wheels turned {@code steer} degrees to the right and the car rolled
     * {@code rolled} centimetres ahead.
     */
    Function<PartAt, Mat4> moved(double steer, double rolled);
}
