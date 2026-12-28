package melons.innocent.frame.truck.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.CabMounts;
import melons.innocent.frame.truck.spec.LedgeBracket;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck's cab is held to its rails by as it is made ({@link CabMounts}), said as the right ones. Their own frame
 * is over the front axle, down the frame's middle, on the ground. Their points: where each is on the rail; the front
 * one's "cab", over the hole in its ledge; the rear one's "spring", the same, and "damper", the middle of the eye on
 * its stud.
 *
 * @param frame the frame they are of
 */
public record CabHolder(TruckFrame frame) {

    public static final String CAB = "cab";
    public static final String SPRING = "spring";
    public static final String DAMPER = "damper";
    static final String RAIL = "rail";
    private static final int ROUND = 24;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    /** How deep the nut on the stud is. */
    private static final double NUT = 1;

    /** The one ahead. */
    public Part front() {
        final LedgeBracket is = frame.cab().front();
        return new Part(is.name(), Group.FRAME, true, List.of(rail(is), new Point(CAB, ledge(is,
                new FrameParts.CabMount()).held())), new Shapes(ROUND).joined(frontMeshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.CabMount());
    }

    /** The one behind. */
    public Part rear() {
        final CabMounts.SpringArm is = frame.cab().rear();
        return new Part(is.ledge().name(), Group.FRAME, true, List.of(rail(is.ledge()), new Point(SPRING,
                ledge(is.ledge(), new FrameParts.CabSpringBracket()).held()), new Point(DAMPER, eye())),
                new Shapes(ROUND).joined(rearMeshes()), new Made(Material.STEEL, false))
                .as(new FrameParts.CabSpringBracket());
    }

    List<Mesh> frontMeshes() {
        return ledge(frame.cab().front(), new FrameParts.CabMount()).meshes();
    }

    /** Its ledge, the plate down from the end of that, and the stud with its collar and its nut. */
    List<Mesh> rearMeshes() {
        final CabMounts.SpringArm is = frame.cab().rear();
        final LedgeBracket on = is.ledge();
        final double thick = frame.thick().of(new FrameParts.CabSpringBracket());
        final int way = on.way();
        final double end = web(on) + way * on.reach();
        final Vec3 eye = eye();
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> all = new ArrayList<>(ledge(on, new FrameParts.CabSpringBracket()).meshes());
        all.add(shapes.box(new Vec3(end + way * thick / 2, (is.low() + on.top()) / 2, on.along()), thick,
                on.top() - is.low(), on.wide()));
        final double near = eye.x() - way * is.eye() / 2;
        final Vec3 out = OUT.times(way);
        all.add(shapes.drum(new Vec3(end + way * (thick - 0.1), eye.y(), eye.z()), new Vec3(near, eye.y(), eye.z()),
                2 * is.stud()));
        all.add(shapes.drum(new Vec3(near - way * 0.1, eye.y(), eye.z()), eye.plus(out.times(is.eye() / 2 + NUT + 0.2)),
                is.stud()));
        all.add(new Shapes(6).drum(eye.plus(out.times(is.eye() / 2)), eye.plus(out.times(is.eye() / 2 + NUT)),
                2 * is.stud()));
        return all;
    }

    private Vec3 eye() {
        final CabMounts.SpringArm is = frame.cab().rear();
        return new Vec3(is.out(), is.up(), is.ledge().along());
    }

    private Ledge ledge(final LedgeBracket is, final Leaf<?> kind) {
        return new Ledge(frame, is, frame.thick().of(kind));
    }

    private Point rail(final LedgeBracket is) {
        return new Point(RAIL, new Vec3(web(is), frame.middle(), is.along()));
    }

    private double web(final LedgeBracket is) {
        return is.in() ? frame.inside(is.along()) : frame.across().at(is.along()).far();
    }
}
