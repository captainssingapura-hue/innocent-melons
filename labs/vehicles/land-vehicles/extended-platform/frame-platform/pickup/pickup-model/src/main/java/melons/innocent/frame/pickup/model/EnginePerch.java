package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.EngineShelf;
import melons.innocent.frame.pickup.spec.PickupFrame;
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
 * What an engine mount stands on as it is made, one each side, said as the right one: a plate and the two gussets under
 * it, each cut to the rail's inner side. Its own frame is on top of it under the middle of the mount. Its points: that,
 * and where it meets the rail. The welds round it are not drawn.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record EnginePerch(PickupFrame frame, EngineShelf is) {

    /** The point a mount stands on. */
    static final String MOUNT = "mount";
    private static final int ALONG = 6;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** It. */
    public Part part() {
        return new Part(EngineShelf.NAME, Group.FRAME, true, List.of(new Point(MOUNT, new Vec3(0, 0, 0)),
                new Point(Clevis.RAIL, new Railed(frame, at()).side(is.along(), false))), form(),
                new Made(Material.STEEL, false)).as(new FrameParts.EngineMountBracket());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(is.out(), is.up(), is.along());
    }

    Mesh form() {
        return new Shapes(ALONG).joined(List.of(plate(), gusset(1), gusset(-1)));
    }

    private Mesh plate() {
        final double half = is.wide() / 2;
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(inner(), half), new Spot(inner(), -half)));
        for (int k = 0; k <= ALONG; k++) {
            final double ahead = half * (2.0 * k / ALONG - 1);
            outline.add(new Spot(rail(ahead), ahead));
        }
        return new Plate(outline, List.of(), UP.times(-thick() / 2), OUT, AHEAD, thick()).mesh();
    }

    /** The gusset under it ahead ({@code side} 1) or behind (-1). */
    private Mesh gusset(final int side) {
        final double ahead = side * (is.wide() - thick()) / 2;
        return new Plate(List.of(new Spot(inner(), -is.tip()), new Spot(rail(ahead), -is.deep()),
                new Spot(rail(ahead), 0), new Spot(inner(), 0)), List.of(), new Vec3(0, -thick(), ahead), OUT, UP,
                thick()).mesh();
    }

    private double inner() {
        return is.in() - is.out();
    }

    private double rail(final double ahead) {
        return new Seat(frame, thick()).within(is.along() + ahead) - is.out();
    }

    private double thick() {
        return frame.thick().of(new FrameParts.EngineMountBracket());
    }
}
