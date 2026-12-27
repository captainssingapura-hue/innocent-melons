package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.RodMount;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What the rod across a truck's rear axle is hinged in as it is made ({@link RodMount}), inside the left rail. Its own
 * frame is at the middle of its bolt. Its points: that, and where it meets the rail, said for the right one too.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record RodEars(TruckFrame frame, RodMount is) {

    /** The points it carries by and is held by. */
    public static final String BOLT = "bolt";
    static final String RAIL = "rail, right";
    private static final int ROUND = 24;
    private static final Vec3 IN = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GAP = 0.02;
    /** Its plate, how high and how long, how far its middle is over the bolt; and how far in its bolts are. */
    private static final double HIGH = 15;
    private static final double LONG = 17;
    private static final double OVER = 4;
    private static final double EDGE = 2.2;

    /** It. */
    public Part part() {
        final double web = frame.inside(is.along());
        return new Part(is.name(), Group.FRAME, false, List.of(new Point(BOLT, new Vec3(0, 0, 0)),
                new Point(RAIL, new Vec3(is.out() + web, 0, 0)),
                new Point("rail, left", new Vec3(is.out() - web, 0, 0))), new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.PanhardBracket());
    }

    /** It and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final double thick = frame.thick().of(new FrameParts.PanhardBracket());
        final double face = is.out() - frame.inside(is.along()) + GAP + thick;
        final Outlines outlines = new Outlines(ROUND);
        final List<Mesh> all = new ArrayList<>(List.of(new Shapes(ROUND).box(new Vec3(face - thick / 2, OVER, 0),
                thick, HIGH, LONG)));
        for (final int ahead : List.of(1, -1)) {
            all.add(new Plate(outlines.tab(2 * is.round() + 2, -face + thick / 2, is.round()),
                    List.of(outlines.circle(new Spot(0, -face + thick / 2), is.bolt())),
                    new Vec3(face - thick / 2, 0, ahead * (is.apart() + thick) / 2), UP, IN, thick).mesh());
            for (final int up : List.of(1, -1)) {
                all.add(new BoltHead().on(new Vec3(face, OVER + up * (HIGH / 2 - EDGE), ahead * (LONG / 2 - EDGE)),
                        IN));
            }
        }
        return all;
    }
}
