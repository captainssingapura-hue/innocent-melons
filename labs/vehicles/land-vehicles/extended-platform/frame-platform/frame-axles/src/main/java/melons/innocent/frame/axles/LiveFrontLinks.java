package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Swept;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What holds a live front axle in its place under the frame: a radius arm each side, bolted to it ahead of its tube and
 * behind, back to a hanger inside the rail; and the Panhard rod across ahead of it, from the left rail to its right
 * end. Their bolts are drawn with them.
 *
 * @param points the axle's points
 * @param shapes what they are shaped with
 */
record LiveFrontLinks(LiveFrontPoints points, Shapes shapes) {

    private static final Making STEEL = new Making(new Made(Material.STEEL, false));
    private static final int ROUND = 24;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double BOLT = 0.8;
    /** How far past its eyes' ends a bolt reaches. */
    private static final double PAST = 1.8;

    /** A radius arm, said as the right one. */
    Part arm() {
        final ArmSize size = points.axle().arm();
        final Vec3 front = points.arm(1);
        final Vec3 rear = points.arm(-1);
        final Vec3 eye = points.armEye();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("eye", eye);
        named.put("front", front);
        named.put("rear", rear);
        final Section section = new Section(size.thick(), size.high(), 4);
        return STEEL.part("front radius arm", Group.LINKS, true, named, shapes.joined(List.of(
                beam(front, rear, size, section), beam(rear, eye, size, section),
                eye(front, ACROSS, size.eye(), size.wide()), eye(rear, ACROSS, size.eye(), size.wide()),
                eye(eye, ACROSS, size.eye(), size.wide())))).as(new AxleParts.RadiusArm());
    }

    /** The Panhard rod. */
    Part rod() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("frame", points.rodEye());
        named.put("axle", points.rod());
        return STEEL.part("front Panhard rod", Group.LINKS, false, named, between(points.rod(), AHEAD))
                .as(new AxleParts.PanhardRod());
    }

    /** It with its eye on the axle at {@code axle} and the bolt through that running {@code along}. */
    Mesh between(final Vec3 axle, final Vec3 along) {
        final RodSize size = points.axle().rod();
        final Vec3 frame = points.rodEye();
        final Vec3 way = axle.minus(frame).unit().times(size.eye() - 0.3);
        return shapes.joined(List.of(shapes.drum(frame.plus(way), axle.minus(way), size.round()),
                eye(frame, AHEAD, size.eye(), size.wide()), eye(axle, along, size.eye(), size.wide())));
    }

    private Mesh beam(final Vec3 from, final Vec3 to, final ArmSize size, final Section section) {
        final Vec3 way = to.minus(from).unit().times(size.eye() - 0.5);
        return new Swept(new Course(List.of(from.plus(way), to.minus(way)), 4), List.of(section, section), ROUND)
                .mesh();
    }

    /** An eye with its bolt through it. */
    private Mesh eye(final Vec3 at, final Vec3 axis, final double round, final double wide) {
        final Vec3 half = axis.times(wide / 2 + PAST);
        return shapes.joined(List.of(new Sleeve(at, axis, wide, round, BOLT, ROUND).mesh(),
                shapes.drum(at.minus(half), at.plus(half), BOLT)));
    }
}
