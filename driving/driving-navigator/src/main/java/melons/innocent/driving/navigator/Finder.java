package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.tiles.Plate;
import melons.innocent.road.tiles.Row;

import java.util.List;
import java.util.Optional;

/**
 * Finds which road a car is on. Where roads are over one another, the one whose surface it stands on; where two share
 * their ground, as at a fork, the one it was on, for as long as it stays on that.
 *
 * @param plan the roads
 */
record Finder(Plan plan) implements Scalar {

    /** How far from a road is too far to speak of it. */
    private static final double REACH = 10_000;
    /** How much worse it is to be so far off a road's surface than so far off to its side. */
    private static final double HEIGHT = 5;
    /** How far over a junction's ground a car on it is, at most. */
    private static final double STANDS = 200;
    /** How far off a road, all told, still counts as on it. */
    private static final double ON = 400;

    /** Where {@code fix} is on the roads, having been on the road {@code before}; nothing, far from any. */
    Optional<Spot> spot(final Fix fix, final Optional<String> before) {
        final Optional<Plate> on = plan.plates().stream().filter(plate -> Math.abs(plate.top(fix.x(), fix.z())
                - fix.up()) < STANDS).findFirst();
        if (on.isPresent()) {
            return on.map(plate -> new Spot(plate.area().junction().name(), 0, 0, 0, 0, Length.Lies.GROUND,
                    plate.up()));
        }
        Optional<Found> best = Optional.empty();
        for (final Length length : plan.lengths()) {
            if (length.box().near(fix.x(), fix.z(), REACH)) {
                for (int k = 1; k < length.rows().size(); k++) {
                    final Optional<Found> found = between(length, k, fix);
                    if (found.isPresent() && (best.isEmpty() || found.get().than(best.get(), before))) {
                        best = found;
                    }
                }
            }
        }
        return best.map(Found::spot);
    }

    /**
     * The road at a place on the map, as it is seen from above, and where on it: the nearest, so long as it is no
     * further than {@code within}; of two the place is on, the higher. Junctions are not roads, and are passed over.
     */
    Optional<Spot> picked(final double x, final double z, final double within) {
        final Fix at = new Fix(x, z, 0, 0, 0);
        Optional<Spot> best = Optional.empty();
        for (final Length length : plan.lengths()) {
            if (length.box().near(x, z, REACH)) {
                for (int k = 1; k < length.rows().size(); k++) {
                    final Optional<Spot> found = between(length, k, at).map(Found::spot).filter(spot -> spot.off()
                            <= within);
                    if (found.isPresent() && (best.isEmpty() || found.get().off() < best.get().off()
                            || found.get().off() == best.get().off() && found.get().up() > best.get().up())) {
                        best = found;
                    }
                }
            }
        }
        return best;
    }

    /** Somewhere on the roads, and how far it is, all told, from where it was looked for. */
    private record Found(Spot spot, double far) implements Scalar {

        /** Whether it is the likelier of the two. */
        boolean than(final Found other, final Optional<String> before) {
            final boolean kept = kept(before);
            return kept == other.kept(before) ? far < other.far : kept;
        }

        private boolean kept(final Optional<String> before) {
            return spot.off() == 0 && far < ON && before.filter(spot.road()::equals).isPresent();
        }
    }

    /** Where {@code fix} is between two rows of {@code length}; nothing, if it is past either. */
    private Optional<Found> between(final Length length, final int k, final Fix fix) {
        final Row a = length.rows().get(k - 1);
        final Row b = length.rows().get(k);
        final double past = ahead(a, fix);
        final double left = ahead(b, fix);
        if (past < 0 || left > 0 || past == left) {
            return Optional.empty();
        }
        final double on = past / (past - left);
        final double across = mix(across(a, fix), across(b, fix), on);
        final double off = Math.max(0, Math.max(mix(a.left(), b.left(), on) - across,
                across - mix(a.edge(), b.edge(), on)));
        final double up = mix(a.up(), b.up(), on);
        final double far = off + HEIGHT * Math.abs(fix.up() - up);
        if (off > REACH) {
            return Optional.empty();
        }
        // the lanes of the nearer row; of the other, where one opens or closes between them and the car is in that
        final List<Double> near = (on < 0.5 ? a : b).lines();
        final List<Double> lines = lane(near, across) > 0 ? near : (on < 0.5 ? b : a).lines();
        return Optional.of(new Found(new Spot(length.road(), mix(a.s(), b.s(), on), lane(lines, across),
                Math.max(0, lines.size() - 1), off, length.lies(), up), far));
    }

    /** Which lane is {@code across}, between {@code lines} from the right: the first the rightmost, none on none. */
    private int lane(final List<Double> lines, final double across) {
        for (int k = 1; k < lines.size(); k++) {
            if (across <= lines.get(k - 1) && across >= lines.get(k)) {
                return k;
            }
        }
        return 0;
    }

    private double ahead(final Row row, final Fix fix) {
        return (fix.z() - row.z()) * row.right().x() - (fix.x() - row.x()) * row.right().z();
    }

    private double across(final Row row, final Fix fix) {
        return (fix.x() - row.x()) * row.right().x() + (fix.z() - row.z()) * row.right().z();
    }

    private double mix(final double a, final double b, final double on) {
        return a + (b - a) * on;
    }
}
