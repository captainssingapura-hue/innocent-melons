package melons.innocent.core.onboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.motion.Spot;

/**
 * The shortest way from a spot and a heading to another spot and heading, bending no more than round a circle so
 * large: round one, straight on, and round another.
 *
 * @param from    where it begins
 * @param heading which way it goes there
 * @param to      where it ends
 * @param last    which way it goes there
 * @param radius  how large its circles are
 */
record Shortest(Spot from, double heading, Spot to, double last, double radius) {

    /** So nearly all the way round is no way at all. */
    private static final double NOTHING = 1e-6;

    /** That. */
    List<Piece> pieces() {
        return List.of(way(1, 1), way(-1, -1), way(1, -1), way(-1, 1)).stream().flatMap(Optional::stream).min(Comparator
                .comparingDouble(way -> way.stream().mapToDouble(Piece::far).sum())).orElseThrow();
    }

    /** First to the right, or the left, less one, and at last so. Not from round to the left to right, too near. */
    private Optional<List<Piece>> way(final int first, final int then) {
        final double across = to.across() + then * radius * Math.cos(last) - from.across() - first * radius * Math.cos(
                heading);
        final double along = to.along() - then * radius * Math.sin(last) - from.along() + first * radius * Math.sin(
                heading);
        final double apart = Math.hypot(across, along);
        final double cross = first == then ? 0 : 2 * radius;
        if (apart < cross) {
            return Optional.empty();
        }
        final double far = Math.sqrt(apart * apart - cross * cross);
        final double on = Math.atan2(across, along) + first * Math.atan2(cross, far);
        final List<Piece> pieces = new ArrayList<>();
        final Piece begins = new Piece(from, heading, radius * round(first * (on - heading)), first / radius);
        pieces.add(begins);
        final Piece straight = new Piece(begins.at(begins.far()), on, far, 0);
        pieces.add(straight);
        pieces.add(new Piece(straight.at(far), on, radius * round(then * (last - on)), then / radius));
        return Optional.of(pieces.stream().filter(piece -> piece.far() > 0).toList());
    }

    private double round(final double turned) {
        final double all = 2 * Math.PI;
        final double some = (turned % all + all) % all;
        return some > all - NOTHING || some < NOTHING ? 0 : some;
    }
}
