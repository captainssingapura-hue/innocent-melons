package melons.innocent.ropeways.carriers;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Point;
import melons.innocent.ropeways.existences.RopewayParts;
import melons.innocent.ropeways.existences.Ropeways;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * A chair, built part by part as a car's platform is: its grip on the rope, the arm down, the pivot, and hung from
 * that the bail, a frame of tube with the seat and its back in it; the bar let down before the riders, and the rail
 * under the bar their skis rest on. Facing ahead along the rope. Its frame is {@link Hung}'s.
 *
 * @param spec its sizes
 */
public record Chair(ChairSpec spec) implements Carrier {

    private static final int ROUND = 10;
    /** How far below the pivot the seat's top is, how deep the seat is front to back, and how high its back. */
    private static final double SEAT = 82;
    private static final double DEEP = 44;
    private static final double BACK = 42;
    private static final double TUBE = 2.3;

    /** The usual chair. */
    public Chair() {
        this(new ChairSpec());
    }

    @Override
    public Leaf<?> kind() {
        return new Ropeways.Chair();
    }

    private Hung hung() {
        return new Hung(spec.drop(), 36);
    }

    private double top() {
        return -spec.drop() - 4;
    }

    private double seat() {
        return top() - SEAT;
    }

    private Vec3 hinge() {
        return new Vec3(0, top() - 6, -DEEP / 2 - 8);
    }

    private Vec3 front() {
        return new Vec3(0, seat() + 34, DEEP / 2 + 26);
    }

    /** The bail: a bar across under the pivot, a tube down each end to the seat, and round under the seat's sides. */
    Part bail() {
        final Shapes shapes = new Shapes(ROUND);
        final double half = spec.wide() / 2;
        final double back = -DEEP / 2 - 8;
        return new Part("bail", Group.FRAME, false, List.of(new Point("pivot", new Vec3(0, top(), 0)), new Point(
                "seat", new Vec3(0, seat(), 0)), new Point("back", new Vec3(0, seat() + BACK / 2 + 6, back + 3)),
                new Point("bar", hinge())), shapes.joined(List.of(shapes.pipe(List.of(new Vec3(-half, seat() - 3,
                        DEEP / 2), new Vec3(-half, seat() - 3, back), new Vec3(-half, top() - 6, back), new Vec3(half,
                                top() - 6, back), new Vec3(half, seat() - 3, back), new Vec3(half, seat() - 3,
                                        DEEP / 2)), TUBE), shapes.pipe(List.of(new Vec3(0, top(), 0), new Vec3(0,
                                                top() - 6, back)), TUBE * 1.3))), new Made(Material.STEEL, false))
                .as(new RopewayParts.Bail());
    }

    /** The seat. */
    Part pan() {
        return new Part("seat", Group.TRIM, false, List.of(new Point("bail", new Vec3(0, seat(), 0))), new Shapes(
                ROUND).box(new Vec3(0, seat() - 3, 0), spec.wide() - 6, 6, DEEP), new Made(Material.PLASTIC, false))
                .as(new RopewayParts.SeatPan());
    }

    /** The seat's back. */
    Part back() {
        final double at = -DEEP / 2 - 5;
        return new Part("backrest", Group.TRIM, false, List.of(new Point("bail", new Vec3(0, seat() + BACK / 2 + 6,
                at))), new Shapes(ROUND).box(new Vec3(0, seat() + BACK / 2 + 6, at + 2), spec.wide() - 6, BACK, 5),
                new Made(Material.PLASTIC, false)).as(new RopewayParts.Backrest());
    }

    /** The bar, let down: from its hinge behind the riders' heads, forward over them and down before them. */
    Part bar() {
        final double half = spec.wide() / 2 - 5;
        final Vec3 hinge = hinge();
        final Vec3 front = front();
        final List<Vec3> path = new ArrayList<>();
        for (final double side : new double[] {-1, 1}) {
            final List<Vec3> down = List.of(new Vec3(side * half, hinge.y(), hinge.z()), new Vec3(side * half,
                    hinge.y() - 6, front.z() - 22), new Vec3(side * half, front.y(), front.z()));
            path.addAll(side < 0 ? down : down.reversed());
        }
        return new Part("restraint bar", Group.TRIM, false, List.of(new Point("bail", hinge), new Point("footrest",
                front)), new Shapes(ROUND).pipe(path, 1.9), new Made(Material.STEEL, false)).as(
                        new RopewayParts.RestraintBar());
    }

    /** The footrest: a post down from the bar before each pair of riders, and a rail across at their feet. */
    Part footrest() {
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 front = front();
        final double low = seat() - 46;
        final double half = spec.wide() / 2 - 12;
        final List<com.example.fxsuite.vulkan.form.Mesh> made = new ArrayList<>(List.of(shapes.pipe(List.of(new Vec3(
                -half, low, front.z() + 4), new Vec3(half, low, front.z() + 4)), 1.7)));
        final int posts = Math.max(1, spec.seats() / 2);
        for (int post = 0; post < posts; post++) {
            final double across = posts == 1 ? 0 : -half + 2 * half * post / (posts - 1);
            made.add(shapes.pipe(List.of(new Vec3(across, front.y(), front.z()), new Vec3(across, low, front.z()
                    + 4)), 1.7));
        }
        return new Part("footrest", Group.TRIM, false, List.of(new Point("bar", front)), shapes.joined(made),
                new Made(Material.STEEL, false)).as(new RopewayParts.Footrest());
    }

    @Override
    public Platform platform() {
        final Hung hung = hung();
        final Part grip = hung.grip();
        final Part arm = hung.arm();
        final Part pin = hung.pin();
        final Part bail = bail();
        final Part bar = bar();
        final List<Connection> joined = new ArrayList<>(hung.joined(grip, arm, pin));
        joined.add(new Connection("bail on the pivot", pin, "carrier", bail, "pivot", Joining.HINGE));
        joined.add(new Connection("seat in the bail", bail, "seat", pan(), "bail", Joining.BOLTED));
        joined.add(new Connection("backrest in the bail", bail, "back", back(), "bail", Joining.BOLTED));
        joined.add(new Connection("bar hinged on the bail", bail, "bar", bar, "bail", Joining.HINGE));
        joined.add(new Connection("footrest under the bar", bar, "footrest", footrest(), "bar", Joining.WELDED));
        return new Platform("a chair for " + spec.seats(), grip, joined);
    }

    @Override
    public Vec3 floor() {
        return new Vec3(0, seat(), 0);
    }

    /** Its seat, its back, and the rail its riders' skis rest on. */
    @Override
    public List<Vec3[]> solids() {
        final double half = spec.wide() / 2;
        final Vec3 front = front();
        return List.of(new Vec3[] {new Vec3(-half, seat() - 6, -DEEP / 2), new Vec3(half, seat(), DEEP / 2)},
                new Vec3[] {new Vec3(-half, seat(), -DEEP / 2 - 8), new Vec3(half, seat() + BACK + 6, -DEEP / 2)},
                new Vec3[] {new Vec3(-half, seat() - 50, front.z()), new Vec3(half, seat() - 44, front.z() + 8)});
    }
}
