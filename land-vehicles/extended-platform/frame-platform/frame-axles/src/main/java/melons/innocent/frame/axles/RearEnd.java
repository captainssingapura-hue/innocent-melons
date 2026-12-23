package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.Flange;
import melons.innocent.extended.travel.Springing;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Platform;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.List;

/** A rear axle of whichever kind, with all that stands it under a frame. */
public interface RearEnd {

    /** How its parts are joined to {@code frame}'s, in the order they are walked. */
    List<Connection> joined(Platform frame);

    /** What the propeller shaft is bolted to, both wheels {@code up} over where they stand. */
    Flange flange(double up);

    /** The part that is on, by name. */
    String driven();

    /** Where its right wheel's middle is, standing. */
    Vec3 wheel();

    /** Its tyres. */
    WheelSize size();

    /** How hard its springs push back, each wheel pushed down with {@code standing} newtons as it stands. */
    Springing springing(double standing);
}
