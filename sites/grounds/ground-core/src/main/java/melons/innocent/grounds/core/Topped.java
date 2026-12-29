package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;

import java.util.List;
import java.util.stream.Stream;

/**
 * A length of something long whose top curves. Its flat pieces say where it is, and are what is run into; but whoever
 * is on its top is told of that as it truly is, and not of them.
 *
 * @param paved  what is under its top, in flat pieces
 * @param beside what lies along that, all of it in flat pieces, such as a kerb: none, or some
 * @param top    its top, in the frame of all of it
 * @param stands how this length lies in that
 */
record Topped(Several paved, Several beside, Curved top, Frame stands) implements Form {

    /** What is off its flat top this nearly the way its true top faces is over it, and beside no edge of it. */
    private static final double SAME = 0.99;
    /** How far its true top may be over its flat one, in centimetres. */
    private static final double OVER = 5;

    /** The box round all of it. */
    Bounds bounds() {
        final Bounds flat = beside.all().isEmpty() ? paved.bounds() : paved.bounds().and(beside.bounds());
        return new Bounds(flat.least(), flat.most().plus(new Spot(0, OVER, 0)));
    }

    @Override
    public Off off(final Spot spot) {
        final Off on = curved(spot, paved.off(spot));
        final Off other = beside.off(spot);
        return other.far() < on.far() ? other : on;
    }

    /** As far as its true top is, where {@code flat} is over its flat one. */
    private Off curved(final Spot spot, final Off flat) {
        if (flat.far() > 0 && flat.out().up() <= 0 || Double.isInfinite(flat.far())) {
            return flat;
        }
        final Spot at = stands.outward(spot);
        return top.over(at.across(), at.along()).map(over -> {
            final Spot faces = stands.turned().back().turned(over.faces());
            final double far = (at.up() - over.high()) * over.faces().up();
            // just under its top it is under that, however near it is to where one flat piece is joined to the next
            final boolean under = flat.far() <= 0 && far > -OVER;
            return under || faces.dot(flat.out()) >= SAME ? new Off(far, faces) : flat;
        }).orElse(flat);
    }

    @Override
    public List<Form> pieces() {
        return Stream.concat(paved.pieces().stream(), beside.pieces().stream()).toList();
    }

    @Override
    public Topped within(final Bounds box) {
        return new Topped(paved.within(box), beside.within(box), top, stands);
    }
}
