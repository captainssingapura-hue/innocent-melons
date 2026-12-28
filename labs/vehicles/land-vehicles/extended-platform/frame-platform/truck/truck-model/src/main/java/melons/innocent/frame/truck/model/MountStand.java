package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.MountShelf;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What one of a truck's engine mounts stands on as it is made ({@link MountShelf}): a plate on the rail's web, a shelf
 * in from its top, and a cheek under that at each end. Its own frame is on the web's inner side, as high as its top.
 * Its points: that, and where the mount's middle is.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record MountStand(TruckFrame frame, MountShelf is) {

    /** The points it is held by and carries by. */
    static final String RAIL = "rail";
    public static final String MOUNT = "mount";
    private static final int ROUND = 24;
    private static final Vec3 IN = new Vec3(-1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GAP = 0.02;
    /** How far from its edges its bolts are. */
    private static final double EDGE = 3;

    /** It. */
    public Part part() {
        return new Part(is.name(), Group.FRAME, true, List.of(new Point(RAIL, new Vec3(0, 0, 0)),
                new Point(MOUNT, new Vec3(is.out() - web(), 0, 0))), new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.EngineMountBracket());
    }

    /** It, its cheeks and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final double thick = frame.thick().of(new FrameParts.EngineMountBracket());
        final double reach = web() - is.out() + is.in();
        final double face = GAP + thick;
        final List<Mesh> all = new ArrayList<>(List.of(
                shapes.box(IN.times(GAP + thick / 2).minus(UP.times(is.low() / 2)), thick, is.low(), is.wide()),
                shapes.box(IN.times((face + reach) / 2).minus(UP.times(thick / 2)), reach - face, thick, is.wide())));
        for (final int ahead : List.of(1, -1)) {
            all.add(new Plate(List.of(new Spot(face, -thick), new Spot(reach - 0.5, -thick), new Spot(face,
                    -is.low())), List.of(), new Vec3(0, 0, ahead * (is.wide() - thick) / 2), IN, UP, thick).mesh());
            all.add(new BoltHead().on(new Vec3(-face, EDGE - is.low(), ahead * (is.wide() / 2 - EDGE)), IN));
            all.add(new BoltHead().on(new Vec3(-face, -EDGE - thick, ahead * (is.wide() / 2 - EDGE)), IN));
        }
        return all;
    }

    private double web() {
        return frame.inside(is.along());
    }
}
