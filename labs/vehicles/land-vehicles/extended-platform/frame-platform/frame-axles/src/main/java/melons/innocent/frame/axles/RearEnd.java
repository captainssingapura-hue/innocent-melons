package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.Flange;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Springing;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Platform;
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

    /** The same, leaning from its left wheel {@code left} up to its right one {@code right}. */
    default Flange flange(final double left, final double right) {
        return flange((left + right) / 2);
    }

    /**
     * Where all its parts have got to, its left wheel {@code left} up from where it stands and its right {@code
     * right}.
     */
    Posture posed(double left, double right);

    /** What in it goes round with the propeller shaft called {@code shaft} or with a wheel, as it stands. */
    default List<Spinning> turning(final String shaft) {
        return List.of();
    }

    /** How hard its springs push back, each wheel pushed down with {@code standing} newtons as it stands. */
    Springing springing(double standing);
}
