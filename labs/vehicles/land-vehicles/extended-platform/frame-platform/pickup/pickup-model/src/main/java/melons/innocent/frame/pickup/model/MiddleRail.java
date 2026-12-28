package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Run;
import melons.innocent.frame.pickup.spec.MiddlePiece;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Hole;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * The middle rail: the straight, level piece under the cab, one each side, said as the right one. A closed box
 * ({@link Box}) whose ends are inside its neighbours' mouths. Its own frame is at the middle of its front end, out to
 * the right as x. Its points: where its neighbours lap it, the middle of each end; where the cab's crossmembers,
 * which go through it, meet its inner side; and where the cab's middle mount meets its outer side.
 *
 * @param frame the frame it is a piece of
 */
public record MiddleRail(PickupFrame frame) {

    /** It. */
    public Part part() {
        final MiddlePiece piece = frame.middle();
        final Railed rail = rail();
        final List<Point> points = new ArrayList<>(List.of(new Point("front lap", new Vec3(0, 0, 0)),
                new Point("rear lap", new Vec3(0, 0, -piece.length()))));
        piece.crossmembers().forEach(c -> points.add(new Point(c.name(), rail.side(c.along(), false))));
        points.add(new Point("middle cab mount", rail.side(piece.cabMount(), true)));
        return new Part("middle rail", Group.FRAME, true, points, box().form(), new Made(Material.STEEL, false))
                .as(new FrameParts.MiddleRail());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return rail().from();
    }

    /** What it is made as: halfway across, its seam. */
    Box box() {
        final MiddlePiece piece = frame.middle();
        final Railed rail = rail();
        final double wide = rail.at(0).wide();
        return new Box(new Run(rail::at, 0, -piece.length()), frame.pressed(),
                frame.thick().of(new FrameParts.MiddleRail()), frame.pressed().flange(wide),
                rail.punched(through(piece.outer())), rail.punched(through(piece.inner())), piece.length());
    }

    /** {@code holes}, and the ones the cab's crossmembers go through. */
    private List<Hole> through(final List<Hole> holes) {
        return Stream.concat(holes.stream(), frame.middle().crossmembers().stream().map(Crossmember::through)).toList();
    }

    private Railed rail() {
        return new Railed(frame, frame.middle().from());
    }
}
