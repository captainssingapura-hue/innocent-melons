package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * Where something attached to a tower lies in it: on which side, how far along that side its own frame begins, how high
 * up, and how far the side's face is from the tower's middle. What the thing says in its own frame (across along the
 * side, up, and along out of the tower) is said by this in the tower's.
 */
public record Seat(Side side, double from, double foot, double face) implements Scalar {

    /** {@code own}, a box in the attached thing's frame, in the tower's. */
    public Bounds out(final Bounds own) {
        final Made made = new Made();
        final double sign = side == Side.FRONT || side == Side.RIGHT ? 1 : -1;
        final double u0 = from + own.least().across();
        final double u1 = from + own.most().across();
        final double v0 = foot + own.least().up();
        final double v1 = foot + own.most().up();
        final double d0 = sign * (face + own.least().along());
        final double d1 = sign * (face + own.most().along());
        return side.across() ? made.box(u0, u1, v0, v1, d0, d1) : made.box(d0, d1, v0, v1, u0, u1);
    }

    /** {@code own}, a spot of the attached thing's frame, in the tower's: a thing of no box is seated by its spots. */
    public Spot out(final Spot own) {
        final double u = from + own.across();
        final double v = foot + own.up();
        final double d = (side == Side.FRONT || side == Side.RIGHT ? 1 : -1) * (face + own.along());
        return side.across() ? new Spot(u, v, d) : new Spot(d, v, u);
    }

    /** How {@code own}, laid out in the attached thing's frame, is laid out in the tower's, its sheets with it. */
    public Faces out(final Faces own) {
        final Spot middle = out(new Spot(0, 0, 0));
        return new Faces(own.panels().stream().map(piece -> new Panel(out(piece.box()), piece.cover())).toList(),
                own.sheets().stream().map(sheet -> new Sheet(sheet.patches().stream().map(patch -> new Patch(
                        patch.corners().stream().map(this::out).toList(), patch.facings().stream().map(
                                facing -> out(facing).minus(middle)).toList())).toList(), sheet.cover())).toList());
    }
}
