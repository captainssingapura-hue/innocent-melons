package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What drives an independent rear axle: the differential, bushed in the subframe at its three mounts, and a half shaft
 * each side from it to the hub.
 *
 * @param points the axle's points
 * @param run    how its subframe runs
 * @param shapes what it is shaped with
 */
public record FinalDrive(FiveLinkPoints points, SubframeRun run, Shapes shapes) {

    private static final Making STEEL = new Making(new Made(Material.STEEL, true));

    /** How its parts are joined to {@code subframe}'s and to {@code hub}. */
    public List<Connection> joined(final RearSubframe subframe, final Part hub) {
        final Part differential = differential().part();
        final Part shaft = shaft();
        return List.of(new Connection(differential.name() + ", front", subframe.differentialFront(), "centre",
                        differential, "front mount", Joining.BUSHED),
                new Connection(differential.name() + ", rear", subframe.differentialRear(), "centre", differential,
                        "rear mount, right", Joining.BUSHED),
                new Connection(shaft.name() + ", inner", differential, "side, right", shaft, "inner",
                        Joining.SPLINED),
                new Connection(shaft.name() + ", outer", shaft, "outer", hub, "carrier", Joining.SPLINED));
    }

    /** What the propeller shaft is bolted to. */
    public Flange flange() {
        return differential().flange();
    }

    /** A half shaft's form, for wherever the wheel is. */
    public HalfShaft halfShaft() {
        return new HalfShaft(differential().side(), shapes);
    }

    private Part shaft() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("inner", differential().side());
        named.put("outer", points.hub());
        return STEEL.part(points.called() + "half shaft", Group.DRIVELINE, true, named,
                halfShaft().to(points.hub(), new Vec3(1, 0, 0))).as(new DriveParts.HalfShaft());
    }

    private Differential differential() {
        return new Differential(points, new SubframeLines(points, run), shapes);
    }
}
