package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.Channel;
import melons.innocent.frame.model.Run;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.truck.spec.GussetedCrossmember;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;

import java.util.List;

/**
 * A truck's crossmember as it is made: two open channels back to back, straight across, ending short of the rails,
 * which the plates over and under it reach ({@link Gusset}). Its own frame is down the frame's middle, halfway up it.
 * Its points: where it would meet each rail's web, and where its plates do, level with its top and its bottom.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record BeamBar(TruckFrame frame, GussetedCrossmember is) {

    /** The point it meets the right rail's web at. */
    public static final String RAIL = "rail, right";
    /** The points its plates on the right are bolted at. */
    static final String OVER = "upper gusset, right";
    static final String UNDER = "lower gusset, right";
    /** The middle of its bottom. */
    public static final String UNDERSIDE = "underside";
    private static final int ROUND = 24;
    /** How far short of the rail's web it ends. */
    private static final double SHORT = 3.2;
    private static final double BEND = 0.8;
    /** How far its two channels' backs are from the line between them. */
    private static final double SEAM = 0.01;

    /** It. */
    public Part part() {
        final double out = frame.inside(is.along());
        final double half = is.high() / 2;
        return new Part(is.name(), Group.FRAME, false, List.of(new Point(RAIL, new Vec3(out, 0, 0)),
                new Point("rail, left", new Vec3(-out, 0, 0)), new Point(OVER, new Vec3(out, half, 0)),
                new Point("upper gusset, left", new Vec3(-out, half, 0)), new Point(UNDER, new Vec3(out, -half, 0)),
                new Point("lower gusset, left", new Vec3(-out, -half, 0)), new Point(UNDERSIDE,
                new Vec3(0, -half, 0))), new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(is.kind());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(0, frame.middle() + is.up(), is.along());
    }

    /** Its two channels, the one ahead first. */
    List<Mesh> meshes() {
        final double reach = frame.inside(is.along()) - SHORT;
        final Section section = new Section(-is.wide() / 2, -SEAM, -is.high() / 2, is.high() / 2);
        final Mesh one = new Channel(new Run(along -> section, reach, -reach), List.of(reach, -reach), true,
                along -> is.wide() / 2 - SEAM, frame.thick().of(is.kind()), BEND, List.of()).mesh();
        return List.of(new Across(one, false).mesh(), new Across(one, true).mesh());
    }
}
