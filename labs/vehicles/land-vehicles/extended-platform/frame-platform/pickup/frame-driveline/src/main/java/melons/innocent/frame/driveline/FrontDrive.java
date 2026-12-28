package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.FrontDifferential;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.driveline.ShaftSize;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.rear.HalfShaft;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.axles.FrontPoints;
import melons.innocent.frame.pickup.axles.FrontTravel;
import melons.innocent.frame.pickup.model.DifferentialBrackets;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What carries the turning on to the front wheels: a propeller shaft from the transfer case's front output, over the
 * gearbox's crossmember and under the engine's; the front differential, hung from that; and a half shaft each side out
 * to the hub. What lets the front wheels go when only the rear ones drive is not drawn.
 *
 * @param frame  the frame it is in
 * @param output the transfer case's front output
 */
public record FrontDrive(PickupFrame frame, Flange output) {

    /** What its shafts are called. */
    public static final String SHAFT = "front propeller shaft";
    public static final String HALF = "front half shaft";
    /** Where the axle's line is in the differential: over the bottom of the rails' middle, and ahead of the wheels'. */
    private static final double UP = 6;
    private static final double ALONG = -1;
    private static final double TUBE = 3.2;
    /** How far the differential's nose is tipped up, so that the shaft bends little, and alike at both its joints. */
    private static final double TIPPED = 5.7;

    /** The propeller shaft. */
    public PropellerShaft shaft() {
        return new PropellerShaft(output, differential().flange(), new ShaftSize(TUBE), shapes());
    }

    /** A half shaft, said as the right one. */
    public HalfShaft half() {
        return new HalfShaft(differential().side(), shapes());
    }

    /** A half shaft's form with its wheel {@code up} from where it stands, said as the right one. */
    Mesh half(final double up) {
        final Moved wheel = new FrontTravel(new FrontPoints(frame)).at(up, 0).wheel();
        return half().to(wheel.of(new FrontPoints(frame).hub()), wheel.right());
    }

    /** The differential. */
    public FrontDifferential differential() {
        final Map<String, Vec3> eyes = new LinkedHashMap<>();
        frame.differentialEyes().forEach(e -> eyes.put(e.name(), new Vec3(e.out(), e.up(), e.along())));
        return new FrontDifferential(new Vec3(0, frame.ground() + UP, ALONG), output.at().x(),
                TIPPED, eyes, shapes());
    }

    /** How its parts are joined to what is {@code made} so far. */
    List<Connection> joined(final InFrame made) {
        final Part differential = differential().part();
        final List<Connection> joined = new ArrayList<>();
        frame.differentialEyes().forEach(e -> joined.add(new Connection(FrontDifferential.NAME + ", " + e.name(),
                made.named(DifferentialBrackets.NAME), e.name(), differential, e.name(), Joining.BUSHED)));
        final Part shaft = shaft().part(SHAFT);
        joined.add(new Connection(SHAFT + ", rear", made.named("transfer case"), "front output", shaft, "driven by",
                Joining.BOLTED));
        joined.add(new Connection(SHAFT + ", front", shaft, "drives", differential, "propeller shaft",
                Joining.BOLTED));
        final Part half = halfPart();
        joined.add(new Connection(HALF + ", inner", differential, "side, right", half, "inner", Joining.SPLINED));
        joined.add(new Connection(HALF + ", outer", half, "outer", made.named("front hub"), "carrier",
                Joining.SPLINED));
        return joined;
    }

    private Part halfPart() {
        final Vec3 hub = new FrontPoints(frame).hub();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("inner", differential().side());
        named.put("outer", hub);
        return new Making(new Made(Material.STEEL, true)).part(HALF, Group.DRIVELINE, true, named,
                half().to(hub, new Vec3(1, 0, 0))).as(new DriveParts.HalfShaft());
    }

    private Shapes shapes() {
        return new Shapes(24);
    }
}
