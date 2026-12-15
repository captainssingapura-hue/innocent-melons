package melons.innocent.core.moves;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Walkable;

import java.util.Optional;

/**
 * A thing as it stands in a figure's way: its pieces, and, where its top lies otherwise than its pieces have it, as a
 * road's does, the surface it truly is. A piece that is only there to bear a surface the figure is on, or is coming
 * onto as that surface rises, does not bar it: what supplies a surface never bars whoever goes along it.
 *
 * @param pieces its pieces
 * @param lying  its surface as it truly lies, where that is said apart from its pieces
 */
public record Solid(Pieces pieces, Optional<Walkable> lying) {

    /** How far a piece's top may stand over or under the surface it bears, in centimetres. */
    private static final double BEARS = 30;
    /** How far within a piece its surface is asked for, so a surface that ends with it is not missed. */
    private static final double WITHIN = 0.05;

    /**
     * Whether any of it is in the way of {@code box}, a part of a body standing at {@code feet} that steps up so
     * much: any piece in it, but one whose top, where it is nearest the feet, is no higher than a step over them and
     * as much more as a surface rising by {@code rises} for a run may have risen by there: nothing, for one in the air.
     */
    public boolean bars(final Bounds box, final Spot feet, final double steps, final double rises) {
        for (final Bounds piece : pieces.in(box)) {
            final double x = nearest(feet.across(), piece.least().across(), piece.most().across());
            final double z = nearest(feet.along(), piece.least().along(), piece.most().along());
            final double off = Math.hypot(x - feet.across(), z - feet.along());
            if (top(piece, x, z) > feet.up() + steps + rises * off) {
                return true;
            }
        }
        return false;
    }

    private double nearest(final double at, final double least, final double most) {
        final double in = Math.min(WITHIN, (most - least) / 2);
        return Math.clamp(at, least + in, most - in);
    }

    /** How high the surface a piece bears is at a spot of it: its own top, unless the thing's surface is said apart. */
    private double top(final Bounds piece, final double x, final double z) {
        final double high = piece.most().up();
        return lying.flatMap(surface -> surface.under(x, z, high + BEARS, 2 * BEARS)).map(Footing::high)
                .filter(lies -> Math.abs(lies - high) <= BEARS).orElse(high);
    }
}
