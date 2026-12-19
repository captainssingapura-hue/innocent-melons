package melons.innocent.driving.navigator;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Parting;
import melons.innocent.road.design.Passage;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Finds the line a route takes over the ground. At a fork it is in the lanes that leave or join there; through a
 * junction it goes by the passage there is between the two roads, the shortest, but for a little for each lane to be
 * gone over first. To be used by one thread at a time.
 */
final class Leads {

    /** How much longer a way through a junction may be, for each lane less to go over before it. */
    private static final double A_LANE = 100;
    /** How far apart the edges of two roads that part are where what tells of it stands, between them. */
    private static final double BETWEEN = 700;
    /** How far past a junction's middle what tells of a turn there stands, at least and at most. */
    private static final double PAST = 800;
    private static final double FURTHEST = 1_500;

    private final Roads roads;
    private final Layout layout;
    private final Circles circles;
    private final Map<String, List<Passage>> passages = new HashMap<>();

    Leads(final Roads roads) {
        this.roads = roads;
        this.layout = roads.layout();
        this.circles = new Circles(layout.network());
    }

    /** The line of {@code route}, set out on in lane {@code lane} from the right; or in the middle one, if 0. */
    Lead of(final Route route, final int lane) {
        final Line line = new Line();
        Laned laned = new Laned(roads, route.legs().getFirst());
        final int lanes = laned.lanes(laned.first());
        int in = lane > 0 ? Math.max(1, lanes - lane + 1) : (lanes + 1) / 2;
        for (int k = 0; k < route.via().size(); k++) {
            final String via = route.via().get(k);
            final Laned next = new Laned(roads, route.legs().get(k + 1));
            final Optional<Fork> fork = layout.network().fork(via);
            if (fork.isPresent()) {
                final boolean left = fork.get().side() == Side.LEFT;
                line.driven(laned.driven(line.across(laned), in, left ? 1 : laned.lanes(laned.last()), false));
                in = left ? 1 : next.lanes(next.first());
                parting(fork.get(), next.leg()).ifPresent(line::turning);
            } else {
                final Passage passage = passage(via, laned, next, in);
                line.driven(laned.driven(line.across(laned), in, laned.lane(laned.last(), across(laned.last(), passage
                        .at(0))), false));
                turn(layout.network().junction(via).orElseThrow(), laned.leg(), next.leg()).ifPresent(line::turning);
                line.through(passage, next.first().up());
                in = next.lane(next.first(), across(next.first(), passage.at(passage.length())));
            }
            laned = next;
        }
        line.driven(laned.driven(line.across(laned), in, in, true));
        return line.lead();
    }

    /** The way through {@code junction} from the one leg to the other, the first being driven in lane {@code in}. */
    private Passage passage(final String junction, final Laned one, final Laned other, final int in) {
        return passages.computeIfAbsent(junction, name -> new Area(layout, layout.network().junction(name)
                .orElseThrow()).passages()).stream().filter(passage -> passage.from().road().equals(one.leg().road())
                        && passage.to().road().equals(other.leg().road())).min(Comparator.comparingDouble(passage ->
                                passage.length() + A_LANE * Math.abs(one.lane(one.last(), across(one.last(), passage
                                        .at(0))) - in))).orElseThrow();
    }

    /** What tells of going off at {@code fork} by {@code next}; nothing, if that is the road it is on. */
    private Optional<Lead.Turn> parting(final Fork fork, final Leg next) {
        return layout.forked(fork).filter(forked -> forked.leaving() && forked.branch().road().name().equals(next
                .road())).map(forked -> {
                    final Parting.Beside apart = new Parting(forked, layout.lines().get(next.road())).until(BETWEEN)
                            .getLast();
                    final Pose at = forked.through().at(apart.along());
                    final boolean right = fork.side() == Side.RIGHT;
                    final double out = (right ? 1 : -1) * (forked.through().road().edge(fork.side(), apart.along())
                            + apart.apart() / 2);
                    final double way = Math.toRadians(at.heading());
                    return new Lead.Turn(apart.out(), at.x() + out * StrictMath.cos(way), at.z() - out
                            * StrictMath.sin(way), at.up(), at.heading(), right);
                });
    }

    /**
     * What tells of a turn at {@code junction} from the one leg to the other, across the junction from where it is
     * come to; nothing, going straight on there, or on to a roundabout or round it.
     */
    private Optional<Lead.Turn> turn(final Junction junction, final Leg one, final Leg other) {
        final Alignment to = layout.lines().get(other.road());
        final Pose end = layout.lines().get(one.road()).end();
        final double turned = Math.IEEEremainder(to.start().heading() - end.heading(), 360);
        if (circles.round(other.road()) || !circles.round(one.road()) && new Turns().straight(turned)) {
            return Optional.empty();
        }
        final double way = Math.toRadians(end.heading());
        final double middle = (junction.x() - end.x()) * StrictMath.sin(way) + (junction.z() - end.z())
                * StrictMath.cos(way);
        final double far = middle + Math.clamp(middle, PAST, FURTHEST);
        return Optional.of(new Lead.Turn(Math.max(0, middle), end.x() + far * StrictMath.sin(way), end.z() + far
                * StrictMath.cos(way), junction.up(), end.heading(), turned > 0));
    }

    /** How far across {@code row} a place is. */
    private double across(final Row row, final Sweep.Spot spot) {
        return (spot.x() - row.x()) * row.right().x() + (spot.z() - row.z()) * row.right().z();
    }

    /** A line as it is drawn out, and how far it has come. */
    private final class Line {

        private final List<Lead.Step> steps = new ArrayList<>();
        private final List<Lead.Turn> turns = new ArrayList<>();

        /** How far across the road where {@code next} begins it has come to; nothing, before it has begun. */
        OptionalDouble across(final Laned next) {
            return steps.isEmpty() ? OptionalDouble.empty() : OptionalDouble.of(Leads.this.across(next.first(),
                    new Sweep.Spot(steps.getLast().x(), steps.getLast().z())));
        }

        void driven(final List<Laned.At> places) {
            places.forEach(place -> to(place.x(), place.z(), place.row().up()));
        }

        /** Through a junction, up or down evenly to {@code up} where it comes out. */
        void through(final Passage passage, final double up) {
            final double from = steps.getLast().up();
            for (double s = Laned.EVERY; s < passage.length(); s += Laned.EVERY) {
                final Sweep.Spot spot = passage.at(s);
                to(spot.x(), spot.z(), from + (up - from) * s / passage.length());
            }
        }

        /** {@code turn}, so far on from where it has come as that says it is along. */
        void turning(final Lead.Turn turn) {
            turns.add(new Lead.Turn(come() + turn.along(), turn.x(), turn.z(), turn.up(), turn.heading(), turn
                    .right()));
        }

        Lead lead() {
            return new Lead(steps, turns);
        }

        private void to(final double x, final double z, final double up) {
            final double far = steps.isEmpty() ? 0 : Math.hypot(x - steps.getLast().x(), z - steps.getLast().z());
            steps.add(new Lead.Step(come() + far, x, z, up));
        }

        private double come() {
            return steps.isEmpty() ? 0 : steps.getLast().along();
        }
    }
}
