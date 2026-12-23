package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.spec.BoltHanger;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A hanger as it is made, a leaf spring's or a damper's, one each side, said as the right one: four plates welded
 * together, two cheeks with a hole through each for the bolt, a roof over them cut to the rail's side, and a web
 * across ahead of them or behind, cut to it too. Its own frame is at the middle of the bolt. Its points: that, and
 * where it meets the rail. The welds round it and the bolt are not drawn.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record Hanger(PickupFrame frame, BoltHanger is) {

    private static final int ROUND = 24;
    private static final int ALONG = 6;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** It. */
    public Part part() {
        return new Part(is.name(), Group.FRAME, true, List.of(new Point("bolt", new Vec3(0, 0, 0)),
                new Point(Clevis.RAIL, new Railed(frame, at()).side(is.along(), true))), form(),
                new Made(Material.STEEL, false)).as(is.kind());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(is.out(), is.up(), is.along());
    }

    Mesh form() {
        return new Shapes(ROUND).joined(List.of(cheek(1), cheek(-1), roof(), web()));
    }

    /** Its outer cheek ({@code side} 1) or its inner. */
    private Mesh cheek(final int side) {
        final Outlines outlines = new Outlines(ROUND);
        final Vec3 top = new Vec3(side * (is.between() + thick()) / 2, is.over(), 0);
        return new Plate(outlines.tab(is.wide(), is.over(), is.round()),
                List.of(outlines.circle(new Spot(0, is.over()), is.bolt() / 2)), top, AHEAD, UP.times(-1), thick())
                .mesh();
    }

    private Mesh roof() {
        final double back = -is.wide() / 2 - (is.ahead() ? 0 : thick());
        final double front = is.wide() / 2 + (is.ahead() ? thick() : 0);
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(end(), back), new Spot(end(), front)));
        for (int k = 0; k <= ALONG; k++) {
            final double ahead = front + (back - front) * k / ALONG;
            outline.add(new Spot(beside(ahead), ahead));
        }
        return new Plate(outline, List.of(), UP.times(is.over() + thick() / 2), OUT, AHEAD, thick()).mesh();
    }

    private Mesh web() {
        final double ahead = (is.ahead() ? 1 : -1) * (is.wide() + thick()) / 2;
        final double rail = beside(ahead);
        return new Plate(List.of(new Spot(rail, -is.deep()), new Spot(end(), -is.deep()), new Spot(end(), 0),
                new Spot(rail, 0)), List.of(), new Vec3(0, is.over(), ahead), OUT, UP, thick()).mesh();
    }

    /** How far out its outer cheek's outside is. */
    private double end() {
        return is.between() / 2 + thick();
    }

    private double beside(final double ahead) {
        return new Seat(frame, thick()).beside(is.along() + ahead) - is.out();
    }

    private double thick() {
        return frame.thick().of(is.kind());
    }
}
