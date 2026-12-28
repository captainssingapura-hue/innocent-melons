package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.driveline.TransferCase;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.axles.RearEnd;
import melons.innocent.frame.pickup.model.Crossbar;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.gearbox.Gearbox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What carries the engine's turning to the rear axle: the gearbox bolted behind it and resting by a rubber mount on its
 * crossmember, the transfer case behind that, and one propeller shaft from there, over the crossmembers under the cab,
 * to the rear axle's flange. Its front output is the front axle's ({@link FrontDrive}, {@link HeavyFrontDrive}).
 *
 * @param frame  the frame it is in
 * @param behind what carries what is bolted to the engine from where its crank's line ends, level, to where it is
 * @param rear   the rear axle
 */
public record RearDrive(PickupFrame frame, Carrying behind, RearEnd rear) {

    /** What the shaft is called. */
    public static final String SHAFT = "rear propeller shaft";
    private static final double RUBBER_HIGH = 5;
    /** What is left over the rubber for the pad on it to be tipped. */
    private static final double WEDGE = 0.25;

    /** The propeller shaft. */
    public PropellerShaft shaft() {
        return new PropellerShaft(where(transfer().rear()), rear.flange(0), size().rear(), shapes());
    }

    /** The transfer case's front output. */
    public Flange front() {
        return where(transfer().front());
    }

    /** {@code flange}, tipped with the engine. */
    private Flange where(final Flange flange) {
        return new Flange(behind.at(flange.at()), behind.way(flange.way()));
    }

    /** How its parts are joined to the {@code engine}'s block, the frame's and the axle's {@code made} so far. */
    List<Connection> joined(final InFrame made, final Part block) {
        final Gearbox gearbox = new Gearbox(new Vec3(0, 0, 0), level(rest().plus(new Vec3(0, RUBBER_HIGH, 0))),
                size().gearbox(), shapes());
        final Part box = tipped(gearbox.part());
        final Part transfer = tipped(transfer().part());
        final Part mount = mount();
        final Part shaft = shaft().part(SHAFT);
        return List.of(new Connection("gearbox on the engine", block, "crank, rear", box, "engine", Joining.BOLTED),
                new Connection("torque converter", box, "converter", tipped(gearbox.converter()), "front",
                        Joining.SPLINED),
                new Connection("gearbox mount", made.named(crossmember().name()), Crossbar.REST, mount, "foot",
                        Joining.BOLTED),
                new Connection("gearbox on its mount", mount, "top", box, "rest", Joining.BUSHED),
                new Connection("transfer case", box, "transfer case", transfer, "gearbox", Joining.BOLTED),
                new Connection(SHAFT + ", front", transfer, "rear output", shaft, "driven by", Joining.BOLTED),
                new Connection(SHAFT + ", rear", shaft, "drives", made.named(rear.driven()), "propeller shaft",
                        Joining.BOLTED));
    }

    private TransferCase transfer() {
        return new TransferCase(new Vec3(0, 0, -size().gearbox().length()), size().transfer(), shapes());
    }

    private Part mount() {
        final Vec3 top = rest().plus(new Vec3(0, RUBBER_HIGH, 0));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", rest());
        named.put("top", top);
        return new Making(new Made(Material.RUBBER, true)).part("gearbox mount", Group.DRIVELINE, false, named,
                shapes().drum(rest(), top.minus(new Vec3(0, WEDGE, 0)), size().rubber()))
                .as(new DriveParts.GearboxMount());
    }

    /** {@code part} tipped with the engine, about its own first point. */
    private Part tipped(final Part part) {
        final Vec3 at = behind.at(new Vec3(0, 0, 0));
        return new Carrying(new Mat4(at.times(-1)).times(behind.by())).carried(part);
    }

    /** Where {@code place} is with the engine's line level and ending at nought. */
    private Vec3 level(final Vec3 place) {
        final Vec3 from = place.minus(behind.at(new Vec3(0, 0, 0)));
        return new Vec3(from.dot(behind.way(new Vec3(1, 0, 0))), from.dot(behind.way(new Vec3(0, 1, 0))),
                from.dot(behind.way(new Vec3(0, 0, 1))));
    }

    /** The middle of the top of the gearbox's crossmember. */
    private Vec3 rest() {
        final Crossbar bar = new Crossbar(frame, crossmember());
        return bar.at().plus(bar.rest());
    }

    private Crossmember crossmember() {
        return frame.frontCrossmembers().stream().filter(c -> c.kind() instanceof FrameParts.GearboxCrossmember)
                .findFirst().orElseThrow();
    }

    private DriveSize size() {
        return new DriveSize(frame.size());
    }

    private Shapes shapes() {
        return new Shapes(24);
    }
}
