package melons.innocent.core.onboard;

import java.util.Collections;
import java.util.List;

import melons.innocent.core.motion.Spot;

/**
 * Circles flown one after another through the same spot, for an aeroplane whose way is too short for how high it is to
 * go: up along some, and down again along the others.
 *
 * @param through the spot
 * @param heading which way it goes there each time
 * @param radius  how large they are
 */
record Rounds(Spot through, double heading, double radius) {

    /** Short by no more than this of one circle, it goes a little less high in place of round another. */
    private static final double SHORT = 0.25;

    /** As many of them, to the right, as make it no less than about {@code far}; none, where that is nothing. */
    List<Piece> far(final double far) {
        final double half = Math.PI * radius;
        final int times = (int) Math.max(0, Math.ceil(far / 2 / half - SHORT));
        // in halves, so that it is always plain which has been come to
        final Piece out = new Piece(through, heading, half, 1 / radius);
        return Collections.nCopies(times, List.of(out, new Piece(out.at(half), heading + Math.PI, half, 1 / radius)))
                .stream().flatMap(List::stream).toList();
    }
}
