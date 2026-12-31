package melons.innocent.demos.roads.ride;

import java.util.List;

import com.example.fxsuite.avatar.sound.Driving;
import melons.innocent.core.driving.Drive;
import melons.innocent.powertrain.alone.EngineSaid;
import melons.innocent.sound.voices.AirFacts;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;

/**
 * What a machine's drivetrain says of its engine for its sound: its revs; how far its throttle is open as its cylinders
 * get it, less or nought while a gear is changed or the limiter cuts; and its load, the torque it makes over the most
 * it could make at those revs, as that drivetrain reckons it. So say a car's ({@link Powered}) and the motorcycle's
 * ({@link Geared}); any other, its revs alone.
 *
 * @param drive the drivetrain, as it is
 */
record Spoken(Drive drive) {

    private static final double FASTEST = 40_000;

    /** What its rotors' voices are, each in its place; nothing, where it has none. */
    List<RotorFacts> rotors() {
        return drive instanceof Rotored rotored ? rotored.rotors() : List.of();
    }

    /** What the voice of the air past it is told. */
    AirFacts air() {
        return drive instanceof Rotored rotored ? rotored.air() : new AirFacts();
    }

    /** What its engine's voice is told. */
    EngineFacts engine() {
        if (drive instanceof WheelsTurned turned) {
            return turned.said();
        }
        if (drive instanceof Rotored rotored) {
            return rotored.said();
        }
        if (drive instanceof Powered powered) {
            return new EngineSaid(powered.moment().hauled().stood()).facts();
        }
        if (drive instanceof Geared geared) {
            final Driving driving = geared.driving();
            return new EngineFacts(Math.clamp(driving.rpm(), 0, FASTEST), Math.clamp(driving.firing(), 0, 1),
                    Math.clamp(driving.load(), 0, 1));
        }
        return new EngineFacts(Math.clamp(drive.rpm(), 0, FASTEST));
    }
}
