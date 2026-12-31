package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Makes a trace that comes round to where it began into a road: all of it is fitted at once, its bend told at many
 * places first and then at as few as will do, the line still passing every place of the trace within {@code within}.
 * Where it bends hardly at all it is made straight, and where it bends nearly alike an arc, if that will do too. It
 * begins, and so ends, on a straight.
 *
 * @param within how far off its places the line may pass, in centimetres
 * @param evenly how much it counts that its bend changes at all; nothing, and it follows its places as they are
 */
public record LoopTracer(double within, double evenly) implements StatelessFunctionalObject {

    /** How far apart its bend is told at first, and how far apart places are looked at where the trace has none. */
    private static final double FIRST = 2_500;
    private static final double APART = 1_000;
    /** How far along it a place is looked for: while it is far off, and then. */
    private static final double FAR = 20_000;
    private static final double NEAR = 3_000;
    private static final int TIMES = 40;
    /** How much it counts that it comes round to itself, while it is sought and at last. */
    private static final double COMES = 100;
    private static final double EXACTLY = 1e5;
    /** To what a piece's length is rounded, in centimetres. */
    private static final double WRITTEN = 10;
    private static final int FEW = 6;
    /** What share of the places its bend is told at is let go of at once, while that will do. */
    private static final double SHARE = 0.12;
    /** How gentle a bend may be made straight, and how unlike two may be made one, if the line will do. */
    private static final double GENTLE = 1.0 / 100_000;
    private static final double UNLIKE = 0.3;

    /** {@code trace} as a road round; its last place goes on to its first, which is on a straight. */
    public Loop traced(final Trace trace) {
        final Trace places = between(trace);
        final double[] stations = places.stations();
        final LoopMoving first = new LoopMoving(places, FAR, false, evenly, COMES);
        final LoopMoving.Fit rough = first.nearest(first.fit(new Tied(begun(places)), stations), TIMES);
        final LoopMoving still = new LoopMoving(places, NEAR, false, evenly, COMES);
        LoopMoving.Fit fit = many(still.nearest(still.fit(rough.tied(), rough.along()), TIMES), still);
        final LoopMoving moving = new LoopMoving(places, NEAR, true, evenly, COMES);
        fit = few(many(moving.nearest(fit, TIMES), moving), moving);
        fit = straighter(fit, moving);
        fit = rounder(fit, moving);
        fit = moving.nearest(few(fit, moving), TIMES);
        // its pieces so long as anyone would write, and then its bends alone bring it round
        final LoopMoving round = new LoopMoving(places, NEAR, false, evenly, EXACTLY);
        return round.nearest(round.nearest(round.fit(fit.tied().written(WRITTEN), fit.along()), TIMES), TIMES).tied()
                .loop();
    }

    /** The trace with places between those that are far apart, back to its first. */
    private Trace between(final Trace trace) {
        final List<Trace.Place> places = new ArrayList<>();
        final int n = trace.places().size();
        for (int k = 0; k < n; k++) {
            final Trace.Place from = trace.places().get(k);
            final Trace.Place to = trace.places().get((k + 1) % n);
            final int many = (int) Math.max(1, Math.ceil(from.from(to) / APART));
            for (int j = 0; j < many; j++) {
                places.add(new Trace.Place(from.x() + (to.x() - from.x()) * j / many, from.z() + (to.z() - from.z()) * j
                        / many));
            }
        }
        return new Trace(places);
    }

    /** A loop to begin with: at every place its bend is told at, as the trace turns about there. */
    private Loop begun(final Trace places) {
        final double[] stations = places.stations();
        final double[] headings = places.headings();
        final double length = stations[stations.length - 1] + places.places().getLast().from(places.places()
                .getFirst());
        final int many = (int) Math.round(length / FIRST);
        final double apart = length / many;
        final List<Loop.Anchor> anchors = new ArrayList<>();
        for (int k = 0; k < many; k++) {
            anchors.add(new Loop.Anchor(k == 0 ? 0 : (heading(stations, headings, (k + 0.5) * apart) - heading(stations,
                    headings, (k - 0.5) * apart)) / apart, apart));
        }
        return new Loop(places.places().getFirst().x(), places.places().getFirst().z(), headings[0], anchors);
    }

    /** Which way the trace heads so far along it: from the middle of one of its lines to the middle of the next. */
    private double heading(final double[] stations, final double[] headings, final double along) {
        for (int k = 0; k + 1 < headings.length; k++) {
            final double one = (stations[k] + stations[k + 1]) / 2;
            final double other = (stations[k + 1] + stations[k + 2]) / 2;
            if (along < other) {
                return headings[k] + (headings[k + 1] - headings[k]) * Math.clamp((along - one) / (other - one), 0, 1);
            }
        }
        return headings[headings.length - 1];
    }

    /** It told at fewer places, many let go of at once. */
    private LoopMoving.Fit many(final LoopMoving.Fit from, final LoopMoving moving) {
        LoopMoving.Fit fit = from;
        double share = SHARE;
        while (share > 0) {
            final List<Integer> least = least(fit.tied());
            final int many = (int) Math.ceil(least.size() * share);
            // the last first, so that the others keep their numbers; and no two next to each other
            final List<Integer> going = new ArrayList<>();
            for (final int k : least) {
                if (going.size() < many && going.stream().noneMatch(one -> Math.abs(one - k) < 2)) {
                    going.add(k);
                }
            }
            Tied left = fit.tied();
            for (final int k : going.stream().sorted(Comparator.reverseOrder()).toList()) {
                left = left.without(k);
            }
            final Optional<LoopMoving.Fit> tried = tried(left, fit, moving);
            fit = tried.orElse(fit);
            share = tried.isPresent() ? share : many > 1 ? share / 2 : 0;
        }
        return fit;
    }

    /** And at as few as will do, one let go of after another. */
    private LoopMoving.Fit few(final LoopMoving.Fit from, final LoopMoving moving) {
        LoopMoving.Fit fit = from;
        for (boolean again = true; again;) {
            again = false;
            for (final int k : least(fit.tied())) {
                final Optional<LoopMoving.Fit> tried = tried(fit.tied().without(k), fit, moving);
                if (tried.isPresent()) {
                    fit = tried.get();
                    again = true;
                    break;
                }
            }
        }
        return fit;
    }

    private Optional<LoopMoving.Fit> tried(final Tied tied, final LoopMoving.Fit from, final LoopMoving moving) {
        final LoopMoving.Fit fit = moving.nearest(moving.fit(tied, from.along()), FEW);
        return Optional.of(fit).filter(one -> one.furthest() <= within);
    }

    /** Its places but the first, those first that the line would miss least. */
    private List<Integer> least(final Tied tied) {
        final List<Loop.Anchor> anchors = tied.loop().anchors();
        final double[] costs = new double[anchors.size()];
        for (int k = 1; k < costs.length; k++) {
            final double before = anchors.get(k - 1).length();
            final double after = anchors.get(k).length();
            final double even = tied.loop().bend(k - 1) + (tied.loop().bend(k + 1) - tied.loop().bend(k - 1)) * before
                    / (before + after);
            costs[k] = Math.abs(tied.loop().bend(k) - even) * (before + after) * Math.min(before, after);
        }
        return IntStream.range(1, costs.length).boxed().sorted(Comparator.comparingDouble(k -> costs[k])).toList();
    }

    private LoopMoving.Fit straighter(final LoopMoving.Fit from, final LoopMoving moving) {
        LoopMoving.Fit fit = from;
        for (int k = 1; k < fit.tied().size(); k++) {
            if (fit.tied().ties()[k] != Tied.STRAIGHT && Math.abs(fit.tied().loop().bend(k)) < GENTLE) {
                fit = tried(fit.tied().straight(k), fit, moving).orElse(fit);
            }
        }
        return fit;
    }

    private LoopMoving.Fit rounder(final LoopMoving.Fit from, final LoopMoving moving) {
        LoopMoving.Fit fit = from;
        for (int k = 1; k + 1 < fit.tied().size(); k++) {
            final int[] ties = fit.tied().ties();
            final double one = fit.tied().loop().bend(k);
            final double other = fit.tied().loop().bend(k + 1);
            if (Arrays.stream(new int[] {ties[k], ties[k + 1]}).noneMatch(tie -> tie == Tied.STRAIGHT) && ties[k]
                    != ties[k + 1] && Math.abs(one - other) < UNLIKE * Math.max(Math.abs(one), Math.abs(other))) {
                fit = tried(fit.tied().alike(k), fit, moving).orElse(fit);
            }
        }
        return fit;
    }
}
