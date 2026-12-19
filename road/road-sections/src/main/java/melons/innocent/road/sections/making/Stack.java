package melons.innocent.road.sections.making;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A stack, laid out where two roads of two ways cross, at whatever angle and whether or not they bend there, traffic
 * keeping right. Each way has one way off it, two lanes wide, that turns right round the outside into the next. The
 * left lane of that leaves it as a flyover and turns left over everything, to come down on to another such way from its
 * left. So each road has one fork before the crossing and one after. The one road is on the ground, the other over it,
 * and the flyovers of each on a level of their own over both. Part of making a specification.
 */
public final class Stack {

    private static final double METRE = 100;
    private static final double LANE = 350;
    private static final double SHOULDER = 50;
    private static final double NOSE = 150;
    private static final double HALF = 180;
    private static final Lanes ONE = new Lanes(1, LANE, SHOULDER);
    private static final Lanes TWO = new Lanes(2, LANE, SHOULDER);
    /** How long its forks are, off and on to the roads, and between the ways. */
    private static final double FORK = 220 * METRE;
    private static final double SPLIT = 130 * METRE;
    /** How long a way is eased into its curve, and out of and into the bends at its ends. */
    private static final double EASED = 90 * METRE;
    private static final double ENDED = 60 * METRE;
    private static final double BANKED = 4;
    private static final double GENTLY = 2;
    /** How steep its ways may be, and its flyovers, in percent. */
    private static final double WAY = 3;
    private static final double FLYOVER = 6;
    private static final String LEAVES = "where its flyover leaves";
    private static final String JOINS = "where a flyover joins";

    /**
     * One way of a road that crosses.
     *
     * @param trace the road, that way
     * @param at    how far along it the crossing is, in centimetres
     */
    public record Crossing(Trace trace, double at) {
    }

    private final Intersection name;
    private final List<Crossing> ways;
    private final double out;
    private final double split;
    private final List<Double> levels;
    private final Requirement asked;
    private final double speed;

    /**
     * {@code name}, its four ways in the order a driver turning right goes through them, the first of the road on the
     * ground; its forks {@code out} before and after the crossing; a flyover leaving a way {@code split} along it; the
     * flyovers from the one road and from the other as high as {@code levels}; all driven at {@code speed}.
     */
    public Stack(final Intersection name, final List<Crossing> ways, final double out, final double split,
                 final List<Double> levels, final double speed) {
        this.name = name;
        this.ways = List.copyOf(ways);
        this.out = out;
        this.split = split;
        this.levels = List.copyOf(levels);
        this.asked = name.asked();
        this.speed = speed;
    }

    private String off() {
        return "where the way off to " + name.name() + " leaves";
    }

    private String on() {
        return "where the way on from " + name.name() + " joins";
    }

    /** What forks there are to be on the {@code k}th way. */
    public List<Trace.Forked> forks(final int k) {
        final Crossing way = ways.get(k);
        final Lanes lanes = way.trace().from().lanes();
        return List.of(new Trace.Forked(off(), owner(), way.at() - out - FORK, FORK, ForkSection.Kind.PARTING, lanes,
                TWO, BANKED, NOSE), new Trace.Forked(on(), owner(), way.at() + out, FORK, ForkSection.Kind.JOINING,
                        lanes, TWO, BANKED, NOSE));
    }

    private Owned.Owner owner() {
        return new Owned.Owner.OfIntersection(name.name());
    }

    /**
     * Its ways and flyovers, the {@code k}th way's branches ending as {@code ends} has them, by what is said of each.
     */
    public List<Owned> links(final List<Map<String, End>> ends) {
        final List<Owned> sections = new ArrayList<>();
        final Map<Integer, End> leaving = new HashMap<>();
        final Map<Integer, End> coming = new HashMap<>();
        for (int k = 0; k < 4; k++) {
            final int right = (k + 1) % 4;
            final End from = ends.get(k).get(off());
            final End to = ends.get(right).get(on());
            final double middle = (from.at().up() + to.at().up()) / 2;
            final Trace way = new Linked(from, to, Side.LEFT, EASED, ENDED, split + SPLIT).trace(called(k, right),
                    turned(from, to, 1), new Profile(speed, WAY), middle, BANKED);
            final Trace.Cut cut = way.cut(List.of(new Trace.Forked(LEAVES, owner(), split, SPLIT,
                    ForkSection.Kind.PARTING, ONE, ONE, GENTLY, NOSE), new Trace.Forked(JOINS, owner(), way.length()
                            - split - SPLIT, SPLIT, ForkSection.Kind.JOINING, TWO, ONE, GENTLY, NOSE)), owner());
            sections.addAll(cut.sections());
            leaving.put(k, cut.branches().get(LEAVES));
            coming.put(right, cut.branches().get(JOINS));
        }
        for (int k = 0; k < 4; k++) {
            final int left = (k + 3) % 4;
            sections.addAll(flyover(called(k, left), leaving.get(k), coming.get(left), levels.get(k % 2)));
        }
        return sections.stream().map(one -> new Owned(one.section(), one.of(), new Given.Stated<>(asked))).toList();
    }

    private List<Owned> flyover(final String called, final End from, final End to, final double high) {
        return new Linked(from, to, Side.RIGHT, EASED, ENDED, 0).trace(called, turned(from, to, -1), new Profile(speed,
                FLYOVER), high, -BANKED).cut(List.of(), owner()).sections();
    }

    private String called(final int k, final int to) {
        return name.name() + ", " + ways.get(k).trace().name() + " to " + ways.get(to).trace().name();
    }

    /** How far a way turns from the one end to the other, to the right or, {@code side} being -1, the left. */
    private double turned(final End from, final End to, final int side) {
        final double turned = (to.at().heading() - from.at().heading()) % (2 * HALF);
        return side * turned < 0 ? turned + side * 2 * HALF : turned;
    }
}
