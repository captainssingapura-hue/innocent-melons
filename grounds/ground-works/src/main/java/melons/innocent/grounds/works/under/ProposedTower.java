package melons.innocent.grounds.works.under;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Proposes a spiral tower for roads over a land, to be written down: as many frames as are asked for, turned so that as
 * many columns as can be go all the way up; a column that a road would go through ends under that; and each begins in
 * the land. It is a proposal; the specification is what is written, and nobody asks this again.
 *
 * @param bare   the tower as it is to be, with no columns
 * @param frames how many ways from its middle it is to have columns in
 * @param under  the underside of each thing it supports, in centimetres and over the sea
 * @param land   the land as it lies
 * @param datum  how high over the sea the land's height of nothing is, in centimetres
 */
public record ProposedTower(SpiralTower bare, int frames, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How far into the land a column goes; and how much more room than itself it has in a road's way. */
    private static final double INTO = 3;
    private static final double ROOM = 0.4;
    private static final Spot NOWHERE = new Spot(0, 0, 0);

    public SpiralTower found() {
        final List<Strip> floors = new Bed(bare, under).surfaces().each();
        SpiralTower best = with(floors, 0);
        for (int from = 1; from < 360 / frames; from++) {
            final SpiralTower other = with(floors, from);
            best = high(other) > high(best) ? other : best;
        }
        return best;
    }

    private double high(final SpiralTower tower) {
        return tower.columns().stream().mapToDouble(one -> one.top() - one.foot()).sum();
    }

    private SpiralTower with(final List<Strip> floors, final int from) {
        final List<SpiralTower.Column> columns = new ArrayList<>();
        for (int frame = 0; frame < frames; frame++) {
            final double way = from + frame * 360.0 / frames;
            for (int ring = 0; ring < bare.rings().size(); ring++) {
                column(floors, ring, way).ifPresent(columns::add);
            }
        }
        return new SpiralTower(bare.name(), bare.supports(), bare.middle(), bare.rings(), bare.column(), bare.beam(),
                bare.floor(), columns);
    }

    /** A column there; none, where it would carry nothing. */
    private Optional<SpiralTower.Column> column(final List<Strip> floors, final int ring, final double way) {
        final BuiltTower built = new BuiltTower(bare, floors, NOWHERE);
        double top = Double.NEGATIVE_INFINITY;
        for (final Strip floor : floors) {
            for (final BuiltTower.Passed passed : built.passed(floor, way)) {
                final Cast beam = built.beam(way, passed);
                // under the floors on either side of it
                if (beside(passed, ring)) {
                    top = Math.max(top, beam.top().corners().stream().mapToDouble(Spot::up).max().orElseThrow());
                }
            }
        }
        final double lowest = lowest(built, ring, way);
        top = Math.min(top, through(built, floors, ring, way));
        return top < lowest + INTO * METRE ? Optional.empty() : Optional.of(new SpiralTower.Column(ring, way, Math
                .floor(lowest / METRE - INTO), Math.round(top / METRE * 10) / 10.0));
    }

    private boolean beside(final BuiltTower.Passed passed, final int ring) {
        final double middle = (round(passed.inner()) + round(passed.outer())) / 2;
        final double here = bare.rings().get(ring) * METRE;
        final double next = ring + 1 < bare.rings().size() ? bare.rings().get(ring + 1) * METRE : here;
        final double before = ring > 0 ? bare.rings().get(ring - 1) * METRE : here;
        return middle > before && middle < next;
    }

    private double round(final Spot spot) {
        return Math.hypot(spot.across() - bare.middle().x() * METRE, spot.along() - bare.middle().z() * METRE);
    }

    /** The underside of the lowest road that goes through where a column is to be, or no end of height. */
    private double through(final BuiltTower built, final List<Strip> floors, final int ring, final double way) {
        final List<Spot> corners = foot(built, ring, way);
        final Spot from = corners.get(0);
        final Spot one = corners.get(1).minus(from);
        final Spot other = corners.get(3).minus(from);
        // no corner of what is looked at is further off than this
        final double far = 2 * Math.max(one.length(), other.length());
        double lowest = Double.POSITIVE_INFINITY;
        for (final Strip floor : floors) {
            for (final Flat flat : floor.flats()) {
                if (beyond(flat.round(), from, far)) {
                    continue;
                }
                for (double a = -ROOM; a <= 1 + ROOM; a += 0.2) {
                    for (double b = -ROOM; b <= 1 + ROOM; b += 0.2) {
                        final Spot at = from.plus(one.times(a)).plus(other.times(b));
                        if (flat.holds(at.across(), at.along())) {
                            lowest = Math.min(lowest, flat.plane().high(at.across(), at.along()) - bare.floor().all()
                                    * METRE);
                        }
                    }
                }
            }
        }
        return lowest;
    }

    private boolean beyond(final Bounds box, final Spot spot, final double far) {
        return box.least().across() > spot.across() + far || box.most().across() < spot.across() - far || box.least()
                .along() > spot.along() + far || box.most().along() < spot.along() - far;
    }

    private double lowest(final BuiltTower built, final int ring, final double way) {
        return foot(built, ring, way).stream().mapToDouble(spot -> land.made(spot.across(), spot.along()) + datum).min()
                .orElseThrow();
    }

    private List<Spot> foot(final BuiltTower built, final int ring, final double way) {
        return built.column(new SpiralTower.Column(ring, way, 0, 1)).top().corners();
    }
}
