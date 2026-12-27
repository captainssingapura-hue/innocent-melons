package melons.innocent.frame.driveline;

import melons.innocent.extended.driveline.DoubleJointShaft;
import melons.innocent.extended.rear.Flange;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.axles.RollingFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * What carries the turning on to the heavy pickup's front axle: one propeller shaft from the transfer case's front
 * output, straight ahead over the crossmember under the gearbox and outside the exhaust, to the axle's own pinion. It
 * bends as the axle goes up and down, most of it in the double joint at the transfer case. What is after it is the
 * axle's.
 *
 * @param rolling the frame on its axles
 * @param output  the transfer case's front output
 */
public record HeavyFrontDrive(RollingFrame rolling, Flange output) {

    /** What the shaft is called. */
    public static final String SHAFT = FrontDrive.SHAFT;
    /** How far apart the middles of its double joint's two are. */
    private static final double BETWEEN = 9;

    /** The propeller shaft. */
    public DoubleJointShaft shaft() {
        return new DoubleJointShaft(output, axle(0, 0), BETWEEN,
                new DriveSize(rolling.frame().size()).front(), new Shapes(24));
    }

    /** What it drives, the axle's left wheel {@code left} up from where it stands and its right one {@code right}. */
    public Flange axle(final double left, final double right) {
        return rolling.frontFlange(left, right).orElseThrow(() -> new IllegalArgumentException(
                rolling.frame().size().title() + ": no front axle a propeller shaft is bolted to"));
    }

    /** How it is joined to what is {@code made} so far. */
    List<Connection> joined(final InFrame made) {
        final Part shaft = shaft().part(SHAFT);
        return List.of(new Connection(SHAFT + ", rear", made.named("transfer case"), "front output", shaft, "driven by",
                        Joining.BOLTED),
                new Connection(SHAFT + ", front", shaft, "drives", made.named("front pinion"), "propeller shaft",
                        Joining.BOLTED));
    }
}
