package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Springing;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Platform;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.List;

/**
 * A front axle under a frame, of whichever kind: its wheels on wishbones, or on a live axle from the one to the other.
 */
interface FrontEnd {

    /** How its parts are joined to {@code frame}'s, in the order they are walked. */
    List<Connection> joined(Platform frame);

    /** The middle of its right wheel. */
    Vec3 wheel();

    /** Its tyres. */
    WheelSize size();

    /** How hard its springs push back, each wheel pushed down with {@code standing} newtons as it stands. */
    Springing springing(double standing);

    /** Where all of it has got to, its left wheel {@code left} up from where it stands, its right {@code right}. */
    Posture posed(double left, double right);
}
