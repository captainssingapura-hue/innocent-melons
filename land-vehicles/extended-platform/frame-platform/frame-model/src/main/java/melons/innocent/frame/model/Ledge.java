package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.spec.LedgeBracket;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A bracket with a ledge as it is made ({@link LedgeBracket}), whatever is bolted down to it. Its own frame is over the
 * front axle, down the frame's middle, on the ground.
 *
 * <p>It is drawn away from the web, whichever way it goes.
 *
 * @param frame the frame it is on
 * @param is    its figures
 * @param thick how thick its steel is
 */
record Ledge(TruckFrame frame, LedgeBracket is, double thick) {

    private static final int ROUND = 24;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double GAP = 0.02;
    /** How far its ribs reach out at its foot, and how deep they are at their ends. */
    private static final double FOOT = 2;
    private static final double DEEP = 6;
    /** How far over its foot its lower bolt is, and the other over that. */
    private static final double LOWER = 3.5;
    private static final double APART = 6;

    /** Where what is bolted to it stands: over the hole in its ledge. */
    Vec3 held() {
        return new Vec3(web() + is.way() * is.bolt(), is.top(), is.along());
    }

    /** Its plate, its ledge, its ribs and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Vec3 out = OUT.times(is.way());
        final double near = GAP + thick;
        final double far = is.reach();
        final double half = is.wide() / 2 - thick;
        final List<Mesh> all = new ArrayList<>(List.of(
                new Shapes(ROUND).box(new Vec3(web() + is.way() * (near - thick / 2), (is.low() + is.top()) / 2,
                        is.along()), thick, is.top() - is.low(), is.wide()),
                new Plate(List.of(new Spot(near, -half), new Spot(far, -half), new Spot(far, half),
                        new Spot(near, half)), List.of(new Outlines(ROUND).circle(new Spot(is.bolt(), 0),
                        is.round())), new Vec3(web(), is.top() - thick / 2, is.along()), out, AHEAD, thick).mesh()));
        for (final int end : List.of(1, -1)) {
            all.add(new Plate(List.of(new Spot(near, is.low()), new Spot(near + FOOT, is.low()),
                    new Spot(far, is.top() - DEEP), new Spot(far, is.top()), new Spot(near, is.top())), List.of(),
                    new Vec3(web(), 0, is.along() + end * (half + thick / 2)), out, UP, thick).mesh());
        }
        for (final double up : List.of(LOWER, LOWER + APART)) {
            all.add(new BoltHead().on(new Vec3(web() + is.way() * near, is.low() + up, is.along()), out));
        }
        return all;
    }

    private double web() {
        return is.in() ? frame.inside(is.along()) : frame.across().at(is.along()).far();
    }
}
