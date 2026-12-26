package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sound.Driving;
import melons.innocent.core.driving.Drive;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.TurboFacts;

/**
 * What a machine's drivetrain says of itself for its sound, from the drivetrain the rides step ({@link Geared}): its
 * engine's revs; how far its throttle is open as its cylinders get it, nought while a gear is changed or the limiter
 * cuts, a blip going down; its load, the torque it makes over the most it could make at those revs, as that drivetrain
 * reckons it; and its charger's boost, the very boost that makes it pull harder, nought where it has none. Of any other
 * drivetrain, its revs alone.
 *
 * @param drive the drivetrain, as it is
 */
record Spoken(Drive drive) {

    private static final double FASTEST = 40_000;

    /** What its engine's voice is told. */
    EngineFacts engine() {
        if (drive instanceof Geared geared) {
            final Driving driving = geared.driving();
            return new EngineFacts(Math.clamp(driving.rpm(), 0, FASTEST), Math.clamp(driving.firing(), 0, 1),
                    Math.clamp(driving.load(), 0, 1));
        }
        return new EngineFacts(Math.clamp(drive.rpm(), 0, FASTEST));
    }

    /** What its turbocharger's voice is told: the drivetrain's own boost. */
    TurboFacts turbo() {
        if (drive instanceof Geared geared) {
            final Driving driving = geared.driving();
            return new TurboFacts(Math.clamp(driving.rpm(), 0, FASTEST), Math.clamp(driving.firing(), 0, 1),
                    Math.clamp(driving.boost(), 0, 1));
        }
        return new TurboFacts(Math.clamp(drive.rpm(), 0, FASTEST), 0, 0);
    }
}
