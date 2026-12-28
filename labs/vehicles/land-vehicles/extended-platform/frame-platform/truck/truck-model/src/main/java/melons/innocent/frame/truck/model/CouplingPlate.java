package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.CouplingMounts;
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
 * The plate across a truck's rails that its trailer coupling stands on ({@link CouplingMounts}), bolted down to the
 * angle along each, its middle cut out. Its own frame is over the front axle, down the frame's middle, on the ground.
 * Its points: where it lies on each angle, and where on each side what the coupling stands on does, over the rail.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record CouplingPlate(TruckFrame frame, CouplingMounts is) {

    /** What its points are called, but for their side: on an angle, and where something stands on it. */
    public static final String ANGLE = "angle";
    public static final String STOOD = "stood on";
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double GAP = 0.02;
    /** How much is cut off its corners, and off the ones within. */
    private static final double CORNER = 3;
    private static final double WITHIN = 4;
    /** How far apart its bolts are, how many each side, how far they are out from the web. */
    private static final double APART = 10;
    private static final int BOLTS = 5;
    private static final double OUT = 5.4;

    /** It, what stands on it on the right at {@code stands}, and on the left as far out. */
    public Part part(final Vec3 stands) {
        final Vec3 on = new CouplingAngle(frame, is).top();
        return new Part(CouplingMounts.PLATE, Group.FRAME, false, List.of(new Point(ANGLE + ", right", on),
                new Point(ANGLE + ", left", other(on)), new Point(STOOD + ", right", stands),
                new Point(STOOD + ", left", other(stands))), new Shapes(8).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.CouplingPlate());
    }

    /** How high its top is. */
    public double top() {
        return new CouplingAngle(frame, is).high() + GAP + thick();
    }

    /** It, and its bolts' heads. */
    List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>(List.of(new Plate(cut(is.wide(), is.broad(), CORNER),
                List.of(cut(is.open().wide(), is.open().broad(), WITHIN)), new Vec3(0, top() - thick() / 2,
                is.plated()), RIGHT, AHEAD, thick()).mesh()));
        final double out = frame.across().at(is.along()).far() + OUT;
        for (int k = 0; k < BOLTS; k++) {
            for (final int side : List.of(1, -1)) {
                all.add(new BoltHead().on(new Vec3(side * out, top(), is.along() + (k - (BOLTS - 1) / 2.0) * APART),
                        UP));
            }
        }
        return all;
    }

    /** An oblong, its corners cut off by {@code off}. */
    private List<Spot> cut(final double wide, final double broad, final double off) {
        final double x = wide / 2;
        final double z = broad / 2;
        return List.of(new Spot(x, off - z), new Spot(x, z - off), new Spot(x - off, z), new Spot(off - x, z),
                new Spot(-x, z - off), new Spot(-x, off - z), new Spot(off - x, -z), new Spot(x - off, -z));
    }

    private double thick() {
        return frame.thick().of(new FrameParts.CouplingPlate());
    }

    private Vec3 other(final Vec3 place) {
        return new Vec3(-place.x(), place.y(), place.z());
    }
}
