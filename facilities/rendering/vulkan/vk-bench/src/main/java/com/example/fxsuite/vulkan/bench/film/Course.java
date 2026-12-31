package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

/**
 * Where a flown camera is to be, all through its piece: with what the film is of or by its places; and so high that it
 * is clear of the land and its trees and sees over them, begun to be climbed to well before. How it gets there is
 * {@link Flight}'s.
 */
final class Course {

    /** How far apart its moments are, in seconds. */
    static final double APART = 0.05;
    private static final double METRE = 100;
    /** From how high what is under a point is looked for: over any land. */
    private static final double OVER = 2_000_000;
    /** The land is looked at once in so many moments; and at so many points between it and what it looks at. */
    private static final int SELDOM = 4;
    private static final int POINTS = 14;
    /** How far over the land it looks past, in centimetres; and how steeply it is ever sent up to look down. */
    private static final double PAST = 250;
    private static final double STEEPEST = 1.2;
    /** For how long before and after a moment which way what it goes with faces counts, in seconds. */
    private static final double FACED = 1;
    /** For how long before the land asks for it it is up, in seconds. */
    private static final double EARLY = 1;

    /** How far off it passes what the film is of, as so many times as far as that is across; and from how far off. */
    private static final double ROUND = 1.2;
    private static final double LONG = 3;

    private final Shot shot;
    private final Trace trace;
    private final ToDoubleFunction<Vec3> tops;
    private final List<Vec3> places;
    private final double raised;

    /** That of {@code shot}, which goes on until {@code until} seconds, for a machine of such {@code weight}. */
    Course(final Shot shot, final double until, final Trace trace, final Lie land, final Weight weight) {
        this.shot = shot;
        this.trace = trace;
        this.tops = land.tops();
        final double ends = Math.min(until, (trace.moments().size() - 1) * trace.apart());
        final int steps = Math.max(2, (int) Math.round((ends - shot.start()) / APART) + 1);
        final Marked marked = new Marked(shot.marks(), land.ground());
        final List<Vec3> level = IntStream.range(0, steps).mapToObj(step -> marked.any() ? off(when(step),
                marked) : beside(when(step))).toList();
        final double[] least = least(level, weight);
        this.places = IntStream.range(0, steps).mapToObj(step -> new Vec3(level.get(step).x(), Math.max(level.get(step)
                .y(), least[step]), level.get(step).z())).toList();
        this.raised = IntStream.range(0, steps).mapToDouble(step -> places.get(step).y() - level.get(step).y()).max()
                .orElse(0);
    }

    private double when(final int step) {
        return shot.start() + step * APART;
    }

    /** How much higher than it was put the land and its trees have it, at the most, in centimetres. */
    double raised() {
        return raised;
    }

    /** How many moments it has. */
    int steps() {
        return places.size();
    }

    /** Where it is to be at its {@code step}th moment. */
    Vec3 at(final int step) {
        return places.get(step);
    }

    /** How fast it is to go then, in centimetres a second. */
    Vec3 speed(final int step) {
        final int before = Math.max(0, step - 1);
        final int after = Math.min(places.size() - 1, step + 1);
        return places.get(after).minus(places.get(before)).times(1 / ((after - before) * APART));
    }

    private Vec3 beside(final double at) {
        double across = 0;
        double along = 0;
        for (double near = -FACED; near <= FACED; near += trace.apart()) {
            final double yaw = Math.toRadians(trace.moment(at + near).yaw());
            across += Math.sin(yaw);
            along += Math.cos(yaw);
        }
        return trace.middle(at).plus(shot.station().from(Math.toDegrees(Math.atan2(across, along))));
    }

    /** Where {@code marked} has it, but no nearer what the film is of than is safe: gone round it, not through it. */
    private Vec3 off(final double at, final Marked marked) {
        final Vec3 from = marked.at(at).minus(trace.middle(at));
        final double near = shot.number("large", 0) * METRE * ROUND;
        final Vec3 goes = marked.at(at + APART).minus(trace.middle(at + APART)).minus(from);
        final Vec3 way = goes.length() < 1 ? new Vec3(0, 0, 0) : goes.unit();
        final double on = from.dot(way);
        final Vec3 aside = from.minus(way.times(on));
        // begun to be gone round well before, and most of all where it is passed
        final double least = Math.abs(on) >= LONG * near ? 0 : near * (1 + Math.cos(Math.PI * on / (LONG * near))) / 2;
        if (aside.length() >= least) {
            return marked.at(at);
        }
        final Vec3 side = aside.length() > 1 ? aside.unit() : new Vec3(way.z(), 0, -way.x());
        return trace.middle(at).plus(way.times(on)).plus((side.length() > 0 ? side : new Vec3(1, 0, 0)).times(least));
    }

    /** How high it must be at each moment: the land's own say, climbed to no faster than it can be. */
    private double[] least(final List<Vec3> level, final Weight weight) {
        final double[] least = new double[level.size()];
        for (int step = 0; step < least.length; step++) {
            least[step] = step % SELDOM == 0 ? clear(level.get(step), trace.middle(when(step)), weight.over() * METRE)
                    : least[step - 1];
        }
        final double climbed = weight.climbing() * METRE * APART;
        for (int step = 1; step < least.length; step++) {
            least[step] = Math.max(least[step], least[step - 1] - climbed);
        }
        for (int step = least.length - 2; step >= 0; step--) {
            least[step] = Math.max(least[step], least[step + 1] - climbed);
        }
        final int early = (int) (EARLY / APART);
        return IntStream.range(0, least.length).mapToDouble(step -> IntStream.rangeClosed(Math.max(0, step - early),
                Math.min(least.length - 1, step + early)).mapToDouble(near -> least[near]).average().orElseThrow()
                + climbed * early / 2).toArray();
    }

    /** How high it must be over {@code from}, to be {@code over} centimetres over it and see {@code middle}. */
    private double clear(final Vec3 from, final Vec3 middle, final double over) {
        double most = high(from) + over;
        final double level = Math.hypot(from.x() - middle.x(), from.z() - middle.z());
        final double steep = middle.y() + STEEPEST * level;
        for (int point = 1; point < POINTS; point++) {
            final double share = (double) point / POINTS;
            final double land = high(middle.plus(from.minus(middle).times(share))) + PAST;
            if (land > middle.y()) {
                most = Math.max(most, Math.min(steep, middle.y() + (land - middle.y()) / share));
            }
        }
        return most;
    }

    private double high(final Vec3 at) {
        final double high = tops.applyAsDouble(new Vec3(at.x(), OVER, at.z()));
        return Double.isFinite(high) ? high : 0;
    }

    /** Places to be at at their moments, gone between smoothly; stood at before the first and after the last. */
    private record Marked(List<Waymark> marks) {

        /** {@code marks} with their heights over what is under them made heights in the world, all in centimetres. */
        private Marked(final List<Waymark> marks, final ToDoubleFunction<Vec3> under) {
            this(marks.stream().map(mark -> {
                final double high = under.applyAsDouble(new Vec3(mark.place().x() * METRE, OVER, mark.place().z()
                        * METRE));
                return new Waymark(mark.at(), mark.place().times(METRE).plus(new Vec3(0, Double.isFinite(high) ? high
                        : 0, 0)));
            }).toList());
        }

        private boolean any() {
            return !marks.isEmpty();
        }

        private Vec3 at(final double when) {
            if (when <= marks.getFirst().at()) {
                return marks.getFirst().place();
            }
            if (when >= marks.getLast().at()) {
                return marks.getLast().place();
            }
            int from = 0;
            while (marks.get(from + 1).at() < when) {
                from++;
            }
            final double lasts = marks.get(from + 1).at() - marks.get(from).at();
            return new Bend(marks.get(from).place(), speed(from), marks.get(from + 1).place(), speed(from + 1), lasts)
                    .at((when - marks.get(from).at()) / lasts);
        }

        /** How fast it goes by the {@code which}th: not at all by the first and the last. */
        private Vec3 speed(final int which) {
            if (which == 0 || which == marks.size() - 1) {
                return new Vec3(0, 0, 0);
            }
            final Waymark was = marks.get(which - 1);
            final Waymark next = marks.get(which + 1);
            return next.place().minus(was.place()).times(1 / (next.at() - was.at()));
        }
    }
}
