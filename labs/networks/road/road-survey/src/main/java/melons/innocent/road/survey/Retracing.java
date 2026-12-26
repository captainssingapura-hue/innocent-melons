package melons.innocent.road.survey;

import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tracing.Easing;
import melons.innocent.road.tracing.Finer;
import melons.innocent.road.tracing.Fixed;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Traces a slip road again whose ends are to come to others' lanes: beginning or ending alongside those, and in between
 * as near as can be to where it ran. Where along the other that is best, and how slow it has to be for it, is tried.
 *
 * @param road what is traced
 * @param line where it ran
 */
record Retracing(Road road, Alignment line) {

    /** How much further along the other, or earlier, it may come to it, than where the two were nearest. */
    private static final double[] ALONG = {0, 1_000, 2_000, 3_000, 4_500, 6_000, -1_000};
    /** How much further off it may be, not to come to the other so much further along. */
    private static final double DEAR = 0.04;
    /** How often where it ran is looked at; and how far from an end it is past that at the latest. */
    private static final double EVERY = 500;
    private static final double PAST = 4_500;
    private static final double OUT = 800;
    private static final double ASIDE = 100;
    private static final double WITHIN = 50;
    private static final double TIMES = 5;
    /** How near is near enough; and how much a degree aside at its end counts. */
    private static final double NEAR = 60;
    private static final double TURNED = 60;

    /** A road it is to come to: which, and about where along it; or just there. */
    record Tie(Fork fork, Alignment through, boolean just) {

        Tie along(final double by) {
            return new Tie(new Fork(fork.name(), fork.road(), Math.clamp(fork.at() + by, 0, through.road().length()),
                    fork.side(), fork.nose()), through, just);
        }
    }

    /** It traced: the road, at what forks, and how far off it is at its worst. */
    record Found(Road road, List<Fork> forks, double worst) {
    }

    /** The best found: from {@code start}, to {@code finish}, where those are said; its other ends where they are. */
    Found found(final Optional<Tie> start, final Optional<Tie> finish) {
        final double[] froms = start.filter(tie -> !tie.just()).isPresent() ? ALONG : new double[] {0};
        final double[] tos = finish.isPresent() ? ALONG : new double[] {0};
        Found best = null;
        double least = Double.POSITIVE_INFINITY;
        for (final CommonRoad asked : slower()) {
            final List<Found> all = IntStream.range(0, froms.length * tos.length).parallel().mapToObj(k -> tried(asked,
                    start.map(tie -> tie.along(-froms[k / tos.length])), finish.map(tie -> tie.along(tos[k
                            % tos.length])))).toList();
            for (int k = 0; k < all.size(); k++) {
                final double cost = all.get(k).worst() + DEAR * (Math.abs(froms[k / tos.length]) + Math.abs(tos[k
                        % tos.length]));
                if (best == null || cost < least) {
                    least = cost;
                    best = all.get(k);
                }
            }
            if (least < NEAR) {
                return best;
            }
        }
        return best;
    }

    private List<CommonRoad> slower() {
        final CommonRoad asked = (CommonRoad) road.asked();
        return Stream.concat(Stream.of(asked), asked instanceof CommonRoad.Slip ? Stream.of(CommonRoad.Slip.Speed
                .KMH_30, CommonRoad.Slip.Speed.KMH_20).map(CommonRoad.Slip::new).filter(slip -> slip.speed()
                        < asked.speed()) : Stream.empty()).toList();
    }

    private Found tried(final CommonRoad asked, final Optional<Tie> start, final Optional<Tie> finish) {
        final Rules rules = new CommonStandard().rules(asked);
        final Road made = new Road(road.name(), asked, road.governed(), road.headroom(), road.strips(), start.<End>map(
                tie -> tie.fork().gate()).orElse(road.start()), finish.<End>map(tie -> tie.fork().gate()).orElse(road
                        .finish()), road.sections(), road.crossings(), road.carried());
        final Worked worked = new Worked(made, rules);
        final Fixed from = start.map(tie -> fixed(tie, worked)).orElse(new Fixed(line.at(0), 0));
        final Fixed to = finish.map(tie -> fixed(tie, worked)).orElse(new Fixed(line.end(), 0));
        final List<Pose> kept = kept(from.at(), start.isPresent(), to.at(), finish.isPresent());
        final List<Trace.Place> places = new ArrayList<>(List.of(place(from.at())));
        kept.forEach(at -> places.add(place(at)));
        places.add(place(to.at()));
        final Traced traced;
        try {
            traced = new Finer(easing(rules), WITHIN, TIMES).traced(new Trace(places), Optional.of(from),
                    Optional.of(to));
        } catch (final IllegalArgumentException none) {
            return new Found(road, List.of(), Double.POSITIVE_INFINITY);
        }
        final Road now = made.laid(traced.pieces().stream().map(piece -> new Section(piece.length(), road.sections()
                .getFirst().laid()).bending(piece.bend())).toList());
        return new Found(now, Stream.of(start, finish).flatMap(Optional::stream).map(Tie::fork).toList(), off(
                new Alignment(new Worked(now, rules), from.at()), kept, to.at()));
    }

    private Fixed fixed(final Tie tie, final Worked worked) {
        final Forked forked = new Forked(tie.fork(), tie.through(), worked);
        return new Fixed(forked.gate(), forked.curvature());
    }

    private Trace.Place place(final Pose at) {
        return new Trace.Place(at.x(), at.z());
    }

    /** What of where it ran it is to pass: but where it is alongside another yet, or already. */
    private List<Pose> kept(final Pose from, final boolean leaves, final Pose to, final boolean joins) {
        final List<Pose> all = new ArrayList<>();
        for (double s = EVERY; s < line.road().length(); s += EVERY) {
            all.add(line.at(s));
        }
        while (leaves && !all.isEmpty() && beside(from, all.getFirst(), 1)) {
            all.removeFirst();
        }
        while (joins && !all.isEmpty() && beside(to, all.getLast(), -1)) {
            all.removeLast();
        }
        return all;
    }

    private boolean beside(final Pose end, final Pose at, final double way) {
        final double heading = Math.toRadians(end.heading());
        final double dx = at.x() - end.x();
        final double dz = at.z() - end.z();
        final double on = way * (dx * StrictMath.sin(heading) + dz * StrictMath.cos(heading));
        final double aside = Math.abs(dx * StrictMath.cos(heading) - dz * StrictMath.sin(heading));
        return StrictMath.hypot(dx, dz) < PAST && (on < OUT || aside < ASIDE);
    }

    private double off(final Alignment now, final List<Pose> kept, final Pose to) {
        double worst = StrictMath.hypot(now.end().x() - to.x(), now.end().z() - to.z()) + TURNED * Math.abs(
                Math.IEEEremainder(now.end().heading() - to.heading(), 360));
        for (final Pose at : kept) {
            double near = Double.POSITIVE_INFINITY;
            for (double s = 0; s <= now.road().length(); s += EVERY / 2) {
                near = Math.min(near, StrictMath.hypot(now.at(s).x() - at.x(), now.at(s).z() - at.z()));
            }
            worst = Math.max(worst, near);
        }
        // one far longer than it was has gone round somewhere
        return now.road().length() > 1.3 * line.road().length() + PAST ? Double.POSITIVE_INFINITY : worst;
    }

    private Easing easing(final Rules rules) {
        final Design design = new Design(rules.motion().speed(), 2 * road.sections().getFirst().wide());
        return (one, other) -> one == other ? 0 : new Spiral(new Curvature(Math.min(one, other)), new Curvature(
                Math.max(one, other))).length(design);
    }
}
