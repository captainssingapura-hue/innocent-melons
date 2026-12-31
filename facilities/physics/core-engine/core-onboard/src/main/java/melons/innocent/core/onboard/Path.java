package melons.innocent.core.onboard;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.motion.Spot;

/**
 * A way to fly over the ground, and which piece of it has been come to.
 *
 * @param pieces its pieces, each beginning where the one before it ends
 * @param on     which is flown along
 */
public record Path(List<Piece> pieces, int on) {

    public Path {
        pieces = List.copyOf(pieces);
        if (on < 0 || on >= pieces.size()) {
            throw new IllegalArgumentException("it has no such piece: " + on + " of " + pieces.size());
        }
    }

    /** From a spot and a heading to the end of a way to land, straight in from {@code out} before it. */
    static Path none() {
        throw new IllegalStateException();
    }

    /** It, {@code at} having been come to: along the next piece, where that has begun. */
    Path come(final Spot at) {
        int next = on;
        while (next + 1 < pieces.size() && pieces.get(next).gone(at) >= pieces.get(next).far()) {
            next++;
        }
        return next == on ? this : new Path(pieces, next);
    }

    /** Whether its last piece has been come to. */
    boolean last() {
        return on == pieces.size() - 1;
    }

    /** How far it is from {@code at} to where its last piece begins. */
    double left(final Spot at) {
        return pieces.get(on).far() - pieces.get(on).gone(at) + pieces.subList(on + 1, Math.max(on + 1, pieces.size()
                - 1)).stream().mapToDouble(Piece::far).sum();
    }

    /** How far it is from {@code at} to its end. */
    double all(final Spot at) {
        return pieces.get(on).far() - pieces.get(on).gone(at) + pieces.subList(on + 1, pieces.size()).stream()
                .mapToDouble(Piece::far).sum();
    }

    /** How fast to turn to the right, going so fast over the ground, to come to it and go along it. */
    double turns(final Readings now, final double comes, final double turned) {
        final Piece piece = pieces.get(on);
        final double way = piece.heading(piece.gone(now.at()));
        final double aims = way - Math.atan(piece.beside(now.at()) / comes);
        return now.over() * piece.bends() + turned * Math.IEEEremainder(aims - now.track(), 2 * Math.PI);
    }
}
