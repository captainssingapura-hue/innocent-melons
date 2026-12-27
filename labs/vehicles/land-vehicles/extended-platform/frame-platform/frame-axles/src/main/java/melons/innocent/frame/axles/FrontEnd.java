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
import java.util.Map;
import java.util.Optional;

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

    /**
     * What a propeller shaft is bolted to on it, its left wheel {@code left} up and its right {@code right}; none where
     * its gears are hung from the frame.
     */
    default Optional<Flange> flange(final double left, final double right) {
        return Optional.empty();
    }

    /** Where all of it has got to, its left wheel {@code left} up from where it stands, its right {@code right}. */
    Posture posed(double left, double right);

    /** What in it goes round with the propeller shaft called {@code shaft} or with a wheel, as it stands. */
    default List<Spinning> turning(final String shaft) {
        return List.of();
    }

    /**
     * Where the shafts in it have got to, its wheels up so and the shafts to them turned so many radians, as the wheels
     * roll ahead; none where it has none.
     */
    default Posture shafts(final double left, final double right, final double turnedLeft, final double turnedRight) {
        return new Posture(Map.of());
    }
}
