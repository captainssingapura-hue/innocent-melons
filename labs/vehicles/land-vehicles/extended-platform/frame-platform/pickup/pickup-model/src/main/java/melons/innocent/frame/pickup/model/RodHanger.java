package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RodBracket;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.List;

/**
 * A Panhard rod's bracket as it is made, under the left rail: two cheeks, each cut to the rail's bottom where it
 * meets it, and a plate between them outside the rod. There is one of it and two rails, so it says where both would
 * meet it, the right one's being the left's mirror. Its own frame is at the middle of the bolt. The welds and the bolt
 * are not drawn.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record RodHanger(PickupFrame frame, RodBracket is) {

    /** Its point on the right rail; on the left its mirror. */
    static final String RAIL = "rail, right";
    private static final int ROUND = 24;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** It. */
    public Part part() {
        final Vec3 rail = new Railed(frame, new Vec3(0, 0, 0)).side(is.along(), false);
        return new Part(is.name(), Group.FRAME, false, List.of(new Point("rod", new Vec3(0, 0, 0)),
                new Point(RAIL, rail.minus(at())),
                new Point("rail, left", new Vec3(-rail.x(), rail.y(), rail.z()).minus(at()))), form(),
                new Made(Material.STEEL, false)).as(new FrameParts.PanhardBracket());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(-is.out(), is.up(), is.along());
    }

    Mesh form() {
        return new Shapes(ROUND).joined(List.of(cheek(1), cheek(-1), back()));
    }

    /** Its cheek ahead ({@code side} 1) or behind. */
    private Mesh cheek(final int side) {
        final double ahead = side * (is.between() + thick()) / 2;
        final double over = bottom(ahead);
        final Outlines outlines = new Outlines(ROUND);
        return new Plate(outlines.tab(is.wide(), over, is.round()),
                List.of(outlines.circle(new Spot(0, over), is.bolt() / 2)), new Vec3(0, over, ahead), OUT,
                UP.times(-1), thick()).mesh();
    }

    private Mesh back() {
        final double half = is.between() / 2;
        return new Plate(List.of(new Spot(-half, 0), new Spot(half, 0), new Spot(half, bottom(half)),
                new Spot(-half, bottom(-half))), List.of(), new Vec3(-(is.wide() - thick()) / 2, 0, 0), AHEAD, UP,
                thick()).mesh();
    }

    /** How high the rail's bottom is over the bolt, {@code ahead} of it. */
    private double bottom(final double ahead) {
        return new Seat(frame, thick()).under(is.along() + ahead) - is.up();
    }

    private double thick() {
        return frame.thick().of(new FrameParts.PanhardBracket());
    }
}
