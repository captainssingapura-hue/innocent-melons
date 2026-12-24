package melons.innocent.glm.drive;

import com.example.fxsuite.avatar.sound.Driving;
import com.example.fxsuite.avatar.sound.Engine;
import com.example.fxsuite.avatar.sound.Revs;
import com.example.fxsuite.avatar.sound.Vehicle;

/**
 * A vehicle's drivetrain, driven: its engine, its gearbox and its speed, stepped a moment at a time as the driver
 * drives it. In gear, as the engines' own driving goes: pulling away on a slipping clutch, revving up through each
 * gear, the revs dropping at each change up and blipped at each change down, holding back off the throttle. The
 * gearbox changes by itself, or at the driver's word, Shift switching between them. In manual, changing down out of
 * first takes it out of gear: in neutral it revs free on its throttle and coasts, slowing; changing up, or the throttle
 * in automatic, takes first again. Its cruise control, set at the speed it goes, works the throttle to hold that
 * speed, the driver's foot over it if pressed harder; raised or lowered five at a time, let go at a touch of the
 * brake.
 */
public final class Drivetrain implements Driven {

    /** In neutral, it slows this hard rolling, and this hard more with the brake full on, in m/s each second. */
    private static final double ROLLING = 0.25;
    private static final double BRAKING = 8;
    private Vehicle vehicle;
    private Driving driving;
    private boolean neutral;
    private boolean auto = true;
    private Revs revs;
    private double coasting;
    private final Cruise cruise = new Cruise();
    private double opened;

    /** {@code vehicle}, stopped in first, idling, its gearbox changing by itself. */
    public Drivetrain(final Vehicle vehicle) {
        this.vehicle = vehicle;
        this.driving = Driving.stopped(vehicle);
        this.revs = Revs.idling(vehicle.engine());
    }

    /** {@code engine} fitted in its place, as it goes: its speed, gear and revs kept. */
    public void fitted(final Engine engine) {
        vehicle = vehicle.with(engine);
    }

    /** {@code seconds} on, driven as {@code driver} drives. */
    public void step(final Driver driver, final double seconds) {
        if (driver.switched()) {
            auto = !auto;
        }
        final double throttle = cruise.throttle(driver, kmh(), seconds);
        opened = throttle;
        boolean engaged = false;
        if (neutral) {
            if (driver.up() || auto && throttle > 0.1) {
                neutral = false;
                engaged = true;
                driving = new Driving(coasting, 1, revs.rpm(), 0, 0, 0, 0, 0, Driving.Clutch.OUT, 0);
            } else {
                revs = revs.step(vehicle.engine(), throttle, seconds);
                coasting = Math.max(0, coasting - (ROLLING + BRAKING * driver.brake()) * seconds);
                return;
            }
        }
        final int lever = engaged ? 0 : driver.up() ? 1 : driver.down() ? -1 : 0;
        if (lever < 0 && !auto && driving.gear() == 1 && driving.shifting() <= 0) {
            neutral = true;
            revs = new Revs(driving.rpm(), 0, 0);
            coasting = driving.speed();
            return;
        }
        driving = driving.step(vehicle, throttle, driver.brake(), lever, auto, seconds);
    }

    @Override
    public double rpm() {
        return neutral ? revs.rpm() : driving.rpm();
    }

    @Override
    public double kmh() {
        return (neutral ? coasting : driving.speed()) * 3.6;
    }

    @Override
    public String gear() {
        return neutral ? "N" : driving.shown();
    }

    @Override
    public boolean automatic() {
        return auto;
    }

    @Override
    public double cruise() {
        return cruise.speed();
    }

    @Override
    public double firing() {
        return neutral ? opened : driving.firing();
    }

    @Override
    public double load() {
        return neutral ? 0 : driving.load();
    }

    @Override
    public double idle() {
        return vehicle.engine().idle();
    }

    @Override
    public double redline() {
        return vehicle.engine().redline();
    }

    /** The throttle the driver, or the cruise control, opened it to. */
    public double throttle() {
        return opened;
    }

    /** Its engine. */
    public Engine engine() {
        return vehicle.engine();
    }

    /** Its vehicle. */
    public Vehicle vehicle() {
        return vehicle;
    }
}
