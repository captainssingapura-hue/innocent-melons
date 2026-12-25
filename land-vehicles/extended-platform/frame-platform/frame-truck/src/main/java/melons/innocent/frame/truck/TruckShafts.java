package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.JointSize;
import melons.innocent.extended.driveline.MidshipShaft;
import melons.innocent.extended.driveline.MidshipSize;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.driveline.ShaftSize;
import melons.innocent.extended.driveline.Tubing;
import melons.innocent.extended.rear.Flange;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.axles.RollingTruck;
import melons.innocent.frame.model.BeamBar;
import melons.innocent.frame.spec.GussetedCrossmember;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * The two shafts from a truck's gearbox to its first driven axle: one would be so long that it whirled. The first ends
 * in a bearing hung under the crossmember behind the gearbox; the second slides in its splines as the axle goes up and
 * down. A shaft of a heavy tractor's size is sold as 13 cm round with a wall of 5 mm, its bearing 6 cm across inside;
 * the rest is estimated.
 *
 * @param truck the frame on its axles
 * @param from  the gearbox's flange
 */
public record TruckShafts(RollingTruck truck, Flange from) {

    /** What they are called. */
    public static final String FIRST = "midship shaft";
    public static final String SECOND = "main propeller shaft";
    private static final Shapes SHAPES = new Shapes(24);
    private static final JointSize JOINT = new JointSize(8.3, 7.6, 1.9, 2.9, 1.6, 8.5, 7.4, 7.5);
    private static final Tubing TUBE = new Tubing(6.5, 0.5);
    private static final MidshipSize MIDSHIP = new MidshipSize(JOINT, TUBE, 9, 3, 5.5, 7.6, 1.7, 0.6, 5.5);
    /** How far under its crossmember the bearing's middle is. */
    private static final double HUNG = 9.6;

    /** The first. */
    public MidshipShaft first() {
        final GussetedCrossmember bar = over();
        return new MidshipShaft(from, new Vec3(0, under(bar) - HUNG, bar.along()), MIDSHIP, SHAPES);
    }

    /** The second, the truck standing. */
    public PropellerShaft second() {
        return new PropellerShaft(first().to(), truck.flange(), new ShaftSize(JOINT, TUBE, 20, 2.7, 23), SHAPES);
    }

    /** How they are joined to what is {@code made}, {@code output} being the gearbox's flange. */
    List<Connection> joined(final InFrame made, final Part output, final String at) {
        final MidshipShaft first = first();
        final Part shaft = first.part(FIRST);
        final Part bearing = first.bearing(FIRST + " bearing");
        final Part cushion = first.cushion(FIRST + " bearing's rubber");
        final Part hanger = first.hanger(FIRST + " bearing's hanger", under(over()));
        final Part next = second().part(SECOND);
        return List.of(new Connection(FIRST, output, at, shaft, MidshipShaft.FROM, Joining.BOLTED),
                new Connection(hanger.name(), made.named(over().name()), BeamBar.UNDERSIDE, hanger, MidshipShaft.OVER,
                        Joining.BOLTED),
                new Connection(cushion.name(), hanger, MidshipShaft.BEARING, cushion, MidshipShaft.BEARING,
                        Joining.SEATED),
                new Connection(bearing.name(), cushion, MidshipShaft.BEARING, bearing, MidshipShaft.BEARING,
                        Joining.SEATED),
                new Connection(FIRST + " in its bearing", bearing, MidshipShaft.BEARING, shaft, MidshipShaft.BEARING,
                        Joining.HINGE),
                new Connection(SECOND, shaft, MidshipShaft.DRIVES, next, "driven by", Joining.BOLTED),
                new Connection(SECOND + ", back", made.named(truck.driven()), truck.drivenAt(), next, "drives",
                        Joining.BOLTED));
    }

    /** The crossmember the bearing hangs under. */
    private GussetedCrossmember over() {
        return truck.frame().crossmembers().stream().filter(c -> c.name().equals(TruckFrame.BEHIND_GEARBOX))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("no crossmember behind the gearbox: "
                        + truck.frame().wheelbase()));
    }

    private double under(final GussetedCrossmember bar) {
        return truck.frame().middle() + bar.up() - bar.high() / 2;
    }
}
