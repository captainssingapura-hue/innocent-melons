package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.extended.corner.Making;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A rear corner's spring and damper: the spring, of whichever kind, standing on the spring link's seat up to its top
 * on the body; and the damper, from its foot on the carrier behind the axle up to its top in the body's tower, its
 * body stout below and its rod slim above.
 *
 * @param points the rear axle's points
 * @param kind   which spring it stands on
 * @param shapes what it is shaped with
 */
public record RearSprings(FiveLinkPoints points, RearSpring kind, Shapes shapes) {

    /** What the damper is made of, and whether it is bare. */
    private static final Making DAMPER_MADE = new Making(new Made(Material.STEEL, false));

    /** How round the damper's body is and its rod; how much of it is body. */
    private static final double BODY = 3.2;
    private static final double ROD = 1.2;
    private static final double BODY_SHARE = 0.55;

    /** The way square off the spring's seat: square to its link, upward. */
    public Vec3 square() {
        final Vec3 along = points.springOuter().minus(points.springInner()).unit();
        return along.cross(new Vec3(0, 1, 0).cross(along)).unit();
    }

    /** The spring. */
    public Part spring() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("seat", points.springSeat());
        named.put("top", points.springTop());
        return new Making(kind.made()).part(points.called() + kind.called(), Group.SPRINGS, true, named,
                kind.between(points.springSeat(), square(), points.springTop(), shapes)).as(kind.kind());
    }

    /** How far over its foot the damper's body ends, all that is left being rod. */
    public double bodyTop() {
        return points.damperTop().minus(points.damperFoot()).length() * BODY_SHARE + BODY;
    }

    /** The damper. */
    public Part damper() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", points.damperFoot());
        named.put("top", points.damperTop());
        return DAMPER_MADE.part(points.called() + "damper", Group.DAMPERS, true, named, damper(points.damperFoot()))
                .as(new AxleParts.Damper());
    }

    /** The damper's form with its foot at {@code foot}: its body as long as it is, its rod in or out of it. */
    public Mesh damper(final Vec3 foot) {
        final Vec3 top = points.damperTop();
        final double body = top.minus(points.damperFoot()).length() * BODY_SHARE;
        final Vec3 knee = foot.plus(top.minus(foot).unit().times(body));
        return shapes.joined(List.of(shapes.capsule(foot, knee, BODY), shapes.drum(knee, top, ROD)));
    }
}
