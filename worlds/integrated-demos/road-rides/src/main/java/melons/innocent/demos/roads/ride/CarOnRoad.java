package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.powertrain.alone.PowerUnit;

/**
 * Whatever is driven on the road by the car's engine: what it looks like, put together, its front axle's middle on the
 * ground at nought, ahead along and its right across; how that engine knows it; and what drives it.
 */
interface CarOnRoad {

    /** It put together, as it is drawn. */
    Assembled built();

    /** What it is seen in. */
    OnShow shown();

    /** Which kind of vehicle it is. */
    Leaf<?> kind();

    /** Its sheet of figures, which is all any engine goes by. */
    Sheet sheet();

    /** How the car's engine knows it. */
    default Car car() {
        return sheet().car().orElseThrow();
    }

    /** Its engine, and the gearbox behind it. */
    PowerUnit<?> unit();

    /** Its drivetrain, it standing and its engine idling. */
    Powered drive();

    /** Its driver's eyes in its own frame. */
    DriversEyes eyes();

    /** What its parts do as its wheels turn. */
    AtWheels wheels();

    /** How high over the road whoever follows it looks, and from how far behind it to begin with, in centimetres. */
    default double looked() {
        return 165;
    }

    default double followed() {
        return 1_100;
    }

    /** The room it fills, as whatever is run into finds it. */
    default Filled filled() {
        return new Filled(built(), new CarPlacing(this).carried(new CarShown(new Vec3(0, 0, 0), 0, 0, 0, 0, 0, 0, 0, 0)),
                car().reach());
    }

    /** How far its middle of mass is behind its front axle, in centimetres. */
    default double ahead() {
        return car().ahead() * 100;
    }
}
