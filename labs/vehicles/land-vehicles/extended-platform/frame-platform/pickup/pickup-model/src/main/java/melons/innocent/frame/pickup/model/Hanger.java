package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.BoltHanger;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A hanger as it is made, a leaf spring's or a damper's, one each side, said as the right one: four plates welded
 * together, two cheeks with a hole through each for the bolt, a roof over them cut to the rail's side, and a web
 * across ahead of them or behind, cut to it too. One under the rail has a roof only as wide as its cheeks, and two
 * plates more up from that to the rail's bottom: over its web's side, and along over its inner cheek.
 *
 * <p>Its own frame is at the middle of the bolt. Its points: that, and where it meets the rail. The welds round it and
 * the bolt are not drawn.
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
                new Point(Clevis.RAIL, new Railed(frame, at()).side(is.along(),
                        is.on() != BoltHanger.On.INSIDE))), form(), new Made(Material.STEEL, false)).as(is.kind());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(is.out(), is.up(), is.along());
    }

    Mesh form() {
        final List<Mesh> made = new ArrayList<>(List.of(cheek(1), cheek(-1), roof(), web()));
        if (is.on() == BoltHanger.On.UNDER) {
            made.add(neckAcross());
            made.add(neckAlong());
        }
        return new Shapes(ROUND).joined(made);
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
            outline.add(new Spot(near(ahead), ahead));
        }
        return new Plate(outline, List.of(), UP.times(is.over() + thick() / 2), OUT, AHEAD, thick()).mesh();
    }

    private Mesh web() {
        final double ahead = (is.ahead() ? 1 : -1) * (is.wide() + thick()) / 2;
        final double rail = near(ahead);
        return new Plate(List.of(new Spot(rail, -is.deep()), new Spot(end(), -is.deep()), new Spot(end(), 0),
                new Spot(rail, 0)), List.of(), new Vec3(0, is.over(), ahead), OUT, UP, thick()).mesh();
    }

    /** Up from the roof to the rail's bottom, across, over the web. */
    private Mesh neckAcross() {
        final double ahead = (is.ahead() ? 1 : -1) * (is.wide() + thick()) / 2;
        return new Plate(List.of(new Spot(near(ahead), roofed()), new Spot(end(), roofed()),
                new Spot(end(), bottom(ahead)), new Spot(near(ahead), bottom(ahead))), List.of(),
                new Vec3(0, 0, ahead), OUT, UP, thick()).mesh();
    }

    /** The same along, over the inner cheek, cut to the rail's bottom as it rises. */
    private Mesh neckAlong() {
        final double half = is.wide() / 2;
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(-half, roofed()), new Spot(half, roofed())));
        for (int k = 0; k <= ALONG; k++) {
            final double ahead = half - is.wide() * k / ALONG;
            outline.add(new Spot(ahead, bottom(ahead)));
        }
        return new Plate(outline, List.of(), new Vec3(-(is.between() + thick()) / 2, 0, 0), AHEAD, UP, thick())
                .mesh();
    }

    /** How high the top of its roof is. */
    private double roofed() {
        return is.over() + thick();
    }

    /** How high the rail's bottom is, {@code ahead} of the bolt. */
    private double bottom(final double ahead) {
        return new Seat(frame, thick()).under(is.along() + ahead) - is.up();
    }

    /** How far out its cheek's outside is, away from the rail: less than nought for one inside it. */
    private double end() {
        return (is.on() == BoltHanger.On.INSIDE ? -1 : 1) * (is.between() / 2 + thick());
    }

    /** How far out its roof and its web reach toward the rail, {@code ahead} of the bolt. */
    private double near(final double ahead) {
        final Seat seat = new Seat(frame, thick());
        return switch (is.on()) {
            case OUTSIDE -> seat.beside(is.along() + ahead) - is.out();
            case INSIDE -> seat.within(is.along() + ahead) - is.out();
            case UNDER -> -end();
        };
    }

    private double thick() {
        return frame.thick().of(is.kind());
    }
}
