package melons.innocent.ropeways.carriers;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.ropeways.existences.RopewayParts;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * What any carrier hangs from the rope by: its grip, the arm down from it, and the pivot the carrier hangs plumb on.
 * In the carrier's own frame: the rope through the origin, running ahead (z); across to the right (x); up (y); so the
 * carrier is below, and all its heights are less than nothing. In centimetres. The arm is cranked to the right, so
 * what hangs from it clears a tower's wheels.
 *
 * @param drop  how far below the rope the pivot is
 * @param crank how far to the side the arm is cranked
 */
public record Hung(double drop, double crank) {

    private static final int ROUND = 12;
    private static final double ARM = 3.2;

    /** Where the pivot is. */
    public Vec3 pivot() {
        return new Vec3(0, -drop, 0);
    }

    /** The grip: its jaw on the rope, and where the arm is bolted under it. */
    public Part grip() {
        final Shapes shapes = new Shapes(ROUND);
        return new Part("grip", Group.FRAME, false, List.of(new Point("rope", new Vec3(0, 0, 0)), new Point("arm",
                new Vec3(0, -9, 0))), shapes.joined(List.of(shapes.box(new Vec3(0, -3, 0), 14, 12, 34), shapes.drum(
                        new Vec3(0, 0, -20), new Vec3(0, 0, 20), 4.5))), new Made(Material.STEEL, false)).as(
                                new RopewayParts.Grip());
    }

    /** The arm, from under the grip, out to the side and back in to the pivot. */
    public Part arm() {
        return new Part("hanger arm", Group.FRAME, false, List.of(new Point("grip", new Vec3(0, -9, 0)), new Point(
                "pivot", pivot())), new Shapes(ROUND).pipe(List.of(new Vec3(0, -9, 0), new Vec3(0, -Math.min(40,
                        drop * 0.2), 0), new Vec3(crank, -Math.min(75, drop * 0.4), 0), new Vec3(crank, -drop + 40,
                                0), new Vec3(0, -drop + 8, 0), pivot()), ARM), new Made(Material.STEEL, false)).as(
                                        new RopewayParts.HangerArm());
    }

    /** The pivot, a pin across the foot of the arm. */
    public Part pin() {
        return new Part("pivot", Group.FRAME, false, List.of(new Point("arm", pivot()), new Point("carrier",
                pivot().plus(new Vec3(0, -4, 0)))), new Shapes(ROUND).drum(pivot().plus(new Vec3(-7, 0, 0)),
                        pivot().plus(new Vec3(7, 0, 0)), 4), new Made(Material.STEEL, false)).as(
                                new RopewayParts.Pivot());
    }

    /** How the three are joined, the grip carrying the rest. */
    public List<Connection> joined(final Part grip, final Part arm, final Part pin) {
        return List.of(new Connection("arm under the grip", grip, "arm", arm, "grip", Joining.BOLTED),
                new Connection("pivot at the arm's foot", arm, "pivot", pin, "arm", Joining.HINGE));
    }
}
