package melons.innocent.demos.aotai.ride;

import com.example.fxsuite.avatar.sound.Driving;
import com.example.fxsuite.avatar.sound.Vehicle;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;

/**
 * The GLM platform's drivetrain behind the driving engines' contract: the very stepping its own drivetrain goes by, a
 * V twin's clutch, gears and revs, the gearbox changing by itself unless the rider changes it, stepped as a value. It
 * is told how fast the machine goes, by the engine that moves it, and gives how hard it pulls for that, its brakes
 * being the engine's and not its own; so its speed is never its own to keep.
 *
 * @param vehicle what it drives: a cruiser round a V twin
 * @param driving how its engine and gearbox are, as it was left
 * @param auto    whether its gearbox changes by itself
 */
public record Geared(Vehicle vehicle, Driving driving, boolean auto) implements Drive {

    /** The cruiser round the V twin, stopped in first, its gearbox changing by itself. */
    public Geared() {
        this(Vehicle.CRUISER, Driving.stopped(Vehicle.CRUISER), true);
    }

    @Override
    public Pulled pulled(final double speed, final Told told, final double seconds) {
        final Driving at = new Driving(speed, driving.gear(), driving.rpm(), driving.shifting(), driving.next(),
                driving.cut(), driving.firing(), driving.load(), driving.clutch(), driving.boost());
        final boolean changes = auto && told.gear() == 0;
        final Driving next = at.step(vehicle, told.throttle(), 0, told.gear(), changes, seconds);
        return new Pulled(new Geared(vehicle, next, auto && told.gear() == 0), (next.speed() - speed) / seconds);
    }

    @Override
    public double rpm() {
        return driving.rpm();
    }

    @Override
    public String gear() {
        return driving.shown();
    }
}
