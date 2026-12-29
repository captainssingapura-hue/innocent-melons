package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.driving.Steering;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.powertrain.alone.PowerUnit;

import java.util.Optional;

/**
 * Whatever is driven on the road by the car's engine: how that engine knows it, and what drives it.
 */
interface CarOnRoad extends Driveable {

    /** How the car's engine knows it. */
    default Car car() {
        return sheet().car().orElseThrow();
    }

    /** Its engine, and the gearbox behind it. */
    PowerUnit<?> unit();

    @Override
    Powered drive();

    /** The very same, off the road. */
    @Override
    default Optional<Drivetrain> drivetrain() {
        return Optional.of(new OffRoadDrive(drive().works()).drivetrain());
    }

    /** Its engine's own. */
    @Override
    default Voices voices() {
        return new Voices(unit());
    }

    @Override
    default Steering steering() {
        return car().steering();
    }

    /** As hard as its tyres hold: it slides before it tips over. */
    @Override
    default double dares() {
        return Double.POSITIVE_INFINITY;
    }

    @Override
    default double looked() {
        return 165;
    }

    @Override
    default double followed() {
        return 1_100;
    }

    /** The room it fills, as whatever is run into finds it. */
    default Filled filled() {
        return new Filled(built(), new CarPlacing(this).carried(new CarShown(new Vec3(0, 0, 0), 0, 0, 0, 0, 0, 0, 0,
                0)), car().reach());
    }

    /** How far its middle of mass is behind its front axle, in centimetres. */
    default double ahead() {
        return car().ahead() * 100;
    }
}
