package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.RunOff;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Settling;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tracing.Easing;
import melons.innocent.road.tracing.Finer;
import melons.innocent.road.tracing.Fixed;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;
import melons.innocent.road.tracing.Tracer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Makes a chain of the map's stretches into a line as a road of its class would have it: traced within a metre and a
 * half of where the map has it, where that can be, starting from the road it leaves and running into the one it joins.
 * One that turns as sharply as streets do is laid the more finely, and as a road of a slower class, till it is as the
 * map has it.
 *
 * @param chain it
 */
record Fitting(Chain chain) implements StatelessFunctionalObject {

    private static final double WITHIN = 150;
    private static final double SHORTEST = 3_000;
    /** How near is near enough to try no further; and how long a road is whose ends are tried but once. */
    private static final double NEAR = 200;
    private static final double LONG = 200_000;
    /** How many times as fine one is laid that turns sharply. */
    private static final double FINER = 4;
    /** How soon such a one is clear of another road, and how late at most: each is tried. */
    static final double SOON = 4_000;
    private static final double[] CLEAR = {SOON, 8_000, 15_000, 29_999};
    /** How near a road that goes round comes to where it begins, and how often that is tried at most. */
    private static final double CLOSED = 1;
    private static final int ROUNDS = 12;
    /** How far along the other road from where it seems to leave or join it is tried, the nearest first. */
    private static final double[] BY = {0, -2_500, 2_500, -5_000, 5_000, -9_000};
    private static final double[] NEARBY = {0, -1_500, 1_500};

    /** A line tried: it, where it leaves and joins, and how far off it is at its worst. */
    record Tried(Line line, Optional<Peeling.Peeled> start, Optional<Peeling.Peeled> finish, double worst) {
    }

    /** It laid, leaving {@code from} and joining {@code to}, if it does. */
    Tried laid(final Optional<Peeling> from, final Optional<Peeling> to) {
        if (!chain.fine()) {
            return laid(asked(), from, to);
        }
        // the fastest, and as soon or as late clear of the others, as comes out like the map
        final List<Tried> tried = slower().stream().flatMap(asked -> Arrays.stream(CLEAR).mapToObj(far ->
                (Supplier<Tried>) () -> laid(asked, from.map(peeling -> peeling.within(far)), to.map(peeling ->
                        peeling.within(far))))).toList().parallelStream().map(Supplier::get).map(this::likened)
                .toList();
        return tried.stream().filter(one -> one.worst() <= NEAR).findFirst().orElseGet(() -> tried.stream()
                .min(Comparator.comparingDouble(Tried::worst)).orElseThrow());
    }

    /** {@code tried}, how far off it is told by all the map has of it. */
    private Tried likened(final Tried tried) {
        return new Tried(tried.line(), tried.start(), tried.finish(), new Straying(chain.edge(), SOON)
                .worst(tried.line().alignment()));
    }

    private double[] by() {
        return chain.fine() ? NEARBY : BY;
    }

    private Tried laid(final CommonRoad asked, final Optional<Peeling> from, final Optional<Peeling> to) {
        Tried best = null;
        double start = 0;
        for (final double by : from.isPresent() && chain.length() < LONG ? by() : new double[] {0}) {
            final Tried tried = tried(asked, from, to, by, 0);
            if (best == null || tried.worst() < best.worst()) {
                best = tried;
                start = by;
            }
            if (best.worst() <= NEAR) {
                return best;
            }
        }
        for (final double by : to.isPresent() && chain.length() < LONG ? by() : new double[] {}) {
            final Tried tried = tried(asked, from, to, start, by);
            best = tried.worst() < best.worst() ? tried : best;
            if (best.worst() <= NEAR) {
                return best;
            }
        }
        return best;
    }

    private Tried tried(final CommonRoad asked, final Optional<Peeling> from, final Optional<Peeling> to,
                        final double start, final double finish) {
        final Trace whole = chain.edge();
        final Optional<Peeling.Peeled> leaves = from.map(peeling -> peeling.peeled(whole, start));
        final Optional<Peeling.Peeled> joins = to.map(peeling -> peeling.peeled(whole, finish));
        List<Trace.Place> places = new ArrayList<>(whole.places());
        if (leaves.isPresent()) {
            places.retainAll(from.orElseThrow().clear(whole, leaves.get()));
        }
        if (joins.isPresent()) {
            places.retainAll(to.orElseThrow().clear(whole, joins.get()));
        }
        final List<Trace.Place> passed = new ArrayList<>(places);
        leaves.ifPresent(end -> passed.addFirst(new Trace.Place(end.end().at().x(), end.end().at().z())));
        joins.ifPresent(end -> passed.addLast(new Trace.Place(end.end().at().x(), end.end().at().z())));
        if (passed.stream().allMatch(place -> place.from(passed.getFirst()) <= 1)) {
            // never clear of the road it leaves or joins: so short a way on from the one, or back from the other
            final Pose end = leaves.or(() -> joins).map(peeled -> peeled.end().at()).orElseThrow();
            final double way = (leaves.isPresent() ? 1 : -1) * SHORTEST / (chain.fine() ? FINER : 1);
            final Trace.Place on = new Trace.Place(end.x() + way * Math.sin(Math.toRadians(end.heading())),
                    end.z() + way * Math.cos(Math.toRadians(end.heading())));
            passed.add(leaves.isPresent() ? passed.size() : 0, on);
        }
        final Trace real = new Trace(passed);
        final Traced traced = traced(real, asked, leaves.map(Peeling.Peeled::end), joins.map(Peeling.Peeled::end));
        final Road road = plain(traced, asked);
        final Alignment line = new Alignment(new Worked(road, new CommonStandard().rules(asked)), traced.start());
        final double worst = new Likeness().misses(new Mapped(road, real), line).stream().mapToDouble(m -> m).max()
                .orElse(0);
        return new Tried(new Line(chain, traced, line, real), leaves, joins, Math.max(worst,
                joins.map(end -> off(line.end(), end.end())).orElse(0.0)));
    }

    private Traced traced(final Trace real, final CommonRoad asked, final Optional<Fixed> begins,
                          final Optional<Fixed> ends) {
        final Easing easing = easing(new CommonStandard().rules(asked));
        if (chain.fine()) {
            return new Finer(easing, WITHIN, FINER).traced(real, begins, ends);
        }
        final Tracer tracer = new Tracer(easing, WITHIN);
        return chain.round() ? round(tracer, real, asked) : tracer.traced(real, begins, ends);
    }

    /**
     * {@code real} traced round to where it begins, as it lies and heads there, cut open where it runs straight. By
     * what it misses that it is aimed aside, and traced again, until it comes out there.
     */
    private Traced round(final Tracer tracer, final Trace real, final CommonRoad asked) {
        final Pose there = tracer.traced(real, Optional.empty(), Optional.empty()).start();
        Pose aim = there;
        Traced nearest = null;
        double least = Double.POSITIVE_INFINITY;
        for (int round = 0; round < ROUNDS && least > CLOSED; round++) {
            final List<Trace.Place> places = new ArrayList<>(real.places());
            places.set(places.size() - 1, new Trace.Place(aim.x(), aim.z()));
            final Traced traced = tracer.traced(new Trace(places), Optional.of(new Fixed(there, 0)),
                    Optional.of(new Fixed(aim, 0)));
            final Pose end = new Alignment(new Worked(plain(traced, asked), new CommonStandard().rules(asked)),
                    traced.start()).end();
            final double off = off(end, new Fixed(there, 0));
            if (off < least) {
                least = off;
                nearest = traced;
            }
            aim = new Pose(aim.x() + there.x() - end.x(), aim.z() + there.z() - end.z(), 0, aim.heading()
                    + Math.IEEEremainder(there.heading() - end.heading(), 360));
        }
        return nearest;
    }

    private double off(final Pose end, final Fixed to) {
        return Math.hypot(end.x() - to.at().x(), end.z() - to.at().z()) + 60 * Math.abs(Math.IEEEremainder(
                end.heading() - to.at().heading(), 360));
    }

    /** It with as many lanes all along as it has at most: for its line, which its lanes do not move. */
    private Road plain(final Traced traced, final CommonRoad asked) {
        final Carriageways carriageways = new Carriageways();
        final int most = chain.mostLanes();
        final List<Section> sections = traced.pieces().stream().map(piece -> new Section(piece.length(),
                carriageways.laid(most, most)).bending(piece.bend())).toList();
        return new Road(chain.name(), asked, new Given.Derived<>(), new Given.Derived<>(), carriageways.strips(most),
                new End.Placed(traced.start()), new End.Free(), sections, List.of(), List.of());
    }

    /** The class of road nearest what it may be driven at, and for an expressway never a slower. */
    CommonRoad asked() {
        final double limit = chain.mostly(Way::limit);
        if (chain.main()) {
            return new CommonRoad.Expressway(limit > 80 ? CommonRoad.Expressway.Speed.KMH_100
                    : CommonRoad.Expressway.Speed.KMH_80);
        }
        return new CommonRoad.Slip(limit >= 60 ? CommonRoad.Slip.Speed.KMH_60 : limit > 0 && limit <= 30
                ? CommonRoad.Slip.Speed.KMH_30 : CommonRoad.Slip.Speed.KMH_40);
    }

    /** That and slower ones, which turn the sharper. */
    private List<CommonRoad> slower() {
        final CommonRoad asked = asked();
        return Stream.of(CommonRoad.Slip.Speed.values()).<CommonRoad>map(CommonRoad.Slip::new)
                .filter(slip -> slip.speed() <= asked.speed()).toList();
    }

    /** How long a change of bend takes, as the road will be eased: its spiral's length, or its banking's. */
    private Easing easing(final Rules rules) {
        final Settling settling = new Settling(rules);
        final Design design = new Design(rules.motion().speed(), 2 * new Carriageways().wide(chain.mostLanes()));
        return (one, other) -> {
            if (one == other) {
                return 0;
            }
            final double spiral = new Spiral(new Curvature(Math.min(one, other)), new Curvature(Math.max(one, other)))
                    .length(design);
            final double before = settling.carriageway(true, one);
            final double after = settling.carriageway(true, other);
            return before == after ? spiral : Math.max(spiral, new RunOff(new Crossfall(Math.min(before, after)),
                    new Crossfall(Math.max(before, after))).length(design));
        };
    }
}
