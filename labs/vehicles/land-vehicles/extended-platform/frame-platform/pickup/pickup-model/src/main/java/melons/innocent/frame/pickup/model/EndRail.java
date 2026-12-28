package melons.innocent.frame.pickup.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Run;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.pickup.spec.EndPiece;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.Pressed;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;

import java.util.ArrayList;
import java.util.List;

/**
 * The front rail or the rear rail, one each side, said as the right one: a closed box ({@link Box}) that bends as the
 * frame does, from its free end to a mouth over the middle rail's end. The mouth is wider than the rail by its own sheet
 * all round, so the middle rail goes in; and its seam is further in than the middle rail's, clear of the weld there. Its
 * own frame is where the middle rail's end is, at that one's middle. Its points: that end; the middle of its free end,
 * where the bumper's bracket goes; and where each thing it carries, or is joined by, meets its sides.
 *
 * @param frame the frame it is a piece of
 * @param piece its figures
 * @param name  what it is called
 * @param kind  what kind of part it is
 */
record EndRail(PickupFrame frame, EndPiece piece, String name, Leaf<?> kind) {

    /** Its point where the middle rail's end is. */
    static final String LAP = "middle rail lap";

    /** How far apart the places along it is drawn between are. */
    private static final double APART = 2;
    /** How far ahead of the middle rail's end the mouth is already as wide as it gets. */
    private static final double CLEAR = 1;
    /** How far its seam is from the middle rail's weld. */
    private static final double BESIDE = 0.3;

    /** It. */
    Part part() {
        final Railed rail = rail();
        final List<Point> points = new ArrayList<>();
        points.add(new Point(LAP, new Vec3(0, 0, 0)));
        points.add(new Point("bumper bracket", rail.side(piece.free(), true).plus(rail.side(piece.free(), false))
                .times(0.5)));
        piece.mounts().forEach(m -> points.add(new Point(m.name(), rail.side(m.along(), m.outer()))));
        return new Part(name, Group.FRAME, true, points, box().form(), new Made(Material.STEEL, false)).as(kind);
    }

    /** Where its own frame stands in the frame's. */
    Vec3 at() {
        return rail().from();
    }

    /** What it is made as. */
    Box box() {
        final Railed rail = rail();
        final double ahead = Math.max(piece.free(), piece.mouth()) - piece.joint();
        final double behind = Math.min(piece.free(), piece.mouth()) - piece.joint();
        return new Box(new Run(along -> widened(rail.at(along), along), ahead, behind), frame.pressed(), thick(),
                seam(), rail.punched(piece.outer()), rail.punched(piece.inner()), APART);
    }

    /**
     * How wide the inner channel's flanges are: to the middle rail's weld and no further, so inside the mouth this
     * rail's outer channel lies on that one's, and its inner on its inner.
     */
    private double seam() {
        final Pressed pressed = frame.pressed();
        final double wide = rail().at(0).wide();
        return wide - pressed.flange(wide) - middle() - BESIDE + thick();
    }

    /**
     * {@code rail} as wide as it is at {@code along}: toward the mouth, wider by this rail's sheet each side; higher by
     * as much, and by as much again as this sheet is thicker than the middle rail's, whose step down at its seam is
     * only as deep as its own.
     */
    private Section widened(final Section rail, final double along) {
        final double toward = Math.clamp(1 - (piece.clear(along + piece.joint()) - CLEAR) / piece.swell(), 0, 1);
        final double share = toward * toward * (3 - 2 * toward);
        final double across = share * thick();
        final double up = across + share * Math.max(0, thick() - middle());
        return new Section(rail.inner() - across, rail.outer() + across, rail.bottom() - up, rail.top() + up);
    }

    /** How thick its steel is. */
    private double thick() {
        return frame.thick().of(kind);
    }

    /** How thick the middle rail's is. */
    private double middle() {
        return frame.thick().of(new FrameParts.MiddleRail());
    }

    private Railed rail() {
        return new Railed(frame, piece.joint());
    }
}
