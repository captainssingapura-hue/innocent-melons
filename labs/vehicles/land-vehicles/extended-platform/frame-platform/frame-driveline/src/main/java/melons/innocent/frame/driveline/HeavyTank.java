package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Slung;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.StrapHanger;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Vessel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The heavy pickup's fuel tank, on the left behind the crossmember under the cab, lying in two steel straps that go
 * across under it and hang from the two crossmembers over it. Every size chosen.
 *
 * @param frame the frame it is in
 */
public record HeavyTank(PickupFrame frame) {

    private static final double WIDE = 4.5;
    private static final double THICK = 0.25;
    private static final double GAP = 0.05;
    private static final double BENT = 4;
    /** How far a strap reaches over its bolts, and how big those are. */
    private static final double OVER = 1.5;
    private static final double BOLT = 0.9;

    /** Its outside and its wall. */
    public Vessel vessel() {
        return shell().vessel();
    }

    private TankShell shell() {
        return new TankShell(frame, new TankSize().heavy());
    }

    /** It. */
    public Part part() {
        return shell().part(Map.of("strap", under(hangers().getFirst())));
    }

    /** Its two straps, each up either side of it. */
    public Part straps() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final List<Mesh> made = new ArrayList<>();
        for (final StrapHanger hanger : hangers()) {
            made.addAll(strap(bolted(hanger, 1), bolted(hanger, 2), under(hanger).y() - GAP - THICK / 2));
        }
        named.put("front", bolted(hangers().getFirst(), 1));
        named.put("rear", bolted(hangers().getLast(), 1));
        named.put("tank", under(hangers().getFirst()));
        return new Making(new Made(Material.STEEL, false)).part(FuelTank.STRAPS, Group.FUEL, false, named,
                new Shapes(12).joined(made)).as(new ServiceParts.FuelTankStraps());
    }

    /** From the plate at {@code left} down, across at {@code low} and up to that at {@code right}, with its bolts. */
    private List<Mesh> strap(final Vec3 left, final Vec3 right, final double low) {
        final Shapes shapes = new Shapes(12);
        final double off = THICK / 2 + GAP;
        final Course course = new Bends(List.of(left.plus(new Vec3(off, OVER, 0)),
                new Vec3(left.x() + off, low, left.z()), new Vec3(right.x() - off, low, right.z()),
                right.plus(new Vec3(-off, OVER, 0))), BENT).course();
        final List<Spot> section = List.of(new Spot(-WIDE / 2, -THICK / 2), new Spot(WIDE / 2, -THICK / 2),
                new Spot(WIDE / 2, THICK / 2), new Spot(-WIDE / 2, THICK / 2));
        final double from = frame.thick().of(new FrameParts.FuelTankBracket()) + GAP;
        final Vec3 way = new Vec3(BOLT, 0, 0);
        final Vec3 one = left.minus(new Vec3(from, 0, 0));
        final Vec3 other = right.plus(new Vec3(from, 0, 0));
        return List.of(new Profiled(course, course.through().stream().map(p -> section).toList(), new Vec3(0, 0, 1))
                .mesh(), shapes.drum(one, one.minus(way), BOLT), shapes.drum(other, other.plus(way), BOLT));
    }

    /** How they are joined to what is {@code made} so far. */
    List<Connection> joined(final InFrame made) {
        final Part straps = straps();
        final Part front = made.named(hangers().getFirst().name());
        final Part rear = made.named(hangers().getLast().name());
        return List.of(new Connection(FuelTank.STRAPS + ", front", front, "strap 1", straps, "front", Joining.BOLTED),
                new Connection(FuelTank.STRAPS + ", rear", rear, "strap 1", straps, "rear", Joining.BOLTED),
                new Connection(FuelTank.NAME + " in its straps", straps, "tank", part(), "strap", Joining.SEATED));
    }

    private List<StrapHanger> hangers() {
        return frame.underslung().hangers();
    }

    /** Where a strap is bolted to {@code hanger}: 1 on the left, 2 on the right. */
    private Vec3 bolted(final StrapHanger hanger, final int which) {
        final Slung slung = new Slung(frame);
        return slung.hanger(hanger).point("strap " + which).at().plus(slung.at(hanger.crossmember()));
    }

    /** The bottom of the tank over the middle of the strap from {@code hanger}. */
    private Vec3 under(final StrapHanger hanger) {
        final Vec3 left = bolted(hanger, 1);
        final double low = vessel().mesh().points().stream().filter(p -> Math.abs(p.z() - left.z()) < 12)
                .mapToDouble(Vec3::y).min().orElseThrow();
        return new Vec3((left.x() + bolted(hanger, 2).x()) / 2, low, left.z());
    }
}
