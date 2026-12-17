package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Streets' loose ends, which come to no junction and no other road, kept back from where they run into another street:
 * as the two ways of one do where that goes on as a single road, which is not made.
 *
 * @param layout  the roads
 * @param streets the streets among them that are to be kept from each other
 */
public record Loose(Layout layout, Set<String> streets) implements Scalar {

    /** How much room there is to be between two, in centimetres. */
    private static final double ROOM = 140;
    private static final double EVERY = 100;
    /** Two that turn from each other by less go alongside. */
    private static final double ALONG = StrictMath.cos(Math.toRadians(50));
    /** How near a street's end another is to be thought of; and how much of a street there is to be left. */
    private static final double NEAR = 4_000;
    private static final double LEAST = 6_000;
    private static final double SOON = 1_500;

    /**
     * As much of a road as there is room for.
     *
     * @param from how far along it that begins
     * @param to   and ends
     */
    public record Kept(double from, double to) implements Scalar {
    }

    /** How much of {@code street} there is room for. */
    public Kept kept(final String street) {
        final Road road = layout.network().road(street).orElseThrow();
        final double length = layout.lines().get(street).road().length();
        final boolean round = road.finish() instanceof End.Round;
        final double from = road.start() instanceof End.Placed && !round ? back(street, 0, 1) : 0;
        final double to = road.finish() instanceof End.Free ? length - back(street, length, -1) : length;
        return to - from < LEAST ? new Kept(0, length) : new Kept(from, to);
    }

    /**
     * How far back from its end at {@code s} there is room, going {@code on} from there: past wherever there is not, as
     * long as another such place comes soon. Ends are seldom abreast, and so it may be that there is at the very end.
     */
    private double back(final String street, final double s, final int on) {
        final double length = layout.lines().get(street).road().length();
        double back = 0;
        for (double by = 0; by <= Math.min(back + SOON, length); by += EVERY) {
            if (tight(street, s + on * by)) {
                back = by + EVERY;
            }
        }
        // another that leaves it or joins it so near there is how it goes on: that end is not loose
        final double gone = back;
        return layout.network().forks().stream().anyMatch(fork -> fork.road().equals(street) && (fork.at() - s) * on
                < gone + SOON && (fork.at() - s) * on >= 0) ? 0 : back;
    }

    /** Whether there is too little room between it and any other {@code s} along it. */
    private boolean tight(final String street, final double s) {
        final Alignment line = layout.lines().get(street);
        final Pose at = line.at(s);
        return streets.stream().filter(other -> !other.equals(street)).map(layout.lines()::get).anyMatch(other ->
                tight(line, s, at, other));
    }

    private boolean tight(final Alignment line, final double s, final Pose at, final Alignment other) {
        final double way = Math.toRadians(at.heading());
        double nearest = NEAR;
        double t = -1;
        for (final double there : places(other)) {
            final Pose pose = other.at(there);
            final double far = StrictMath.hypot(pose.x() - at.x(), pose.z() - at.z());
            if (far < nearest) {
                nearest = far;
                t = there;
            }
        }
        if (t < 0) {
            return false;
        }
        final Pose there = other.at(t);
        final double turned = StrictMath.cos(Math.toRadians(there.heading() - at.heading()));
        final double across = (there.x() - at.x()) * StrictMath.cos(way) - (there.z() - at.z()) * StrictMath.sin(way);
        final double on = (there.x() - at.x()) * StrictMath.sin(way) + (there.z() - at.z()) * StrictMath.cos(way);
        final Side side = across > 0 ? Side.RIGHT : Side.LEFT;
        final Side back = turned > 0 == (side == Side.RIGHT) ? Side.LEFT : Side.RIGHT;
        return Math.abs(turned) > ALONG && Math.abs(on) < 2 * EVERY && Math.abs(across) - line.road().edge(side, s)
                - other.road().edge(back, t) < ROOM;
    }

    private List<Double> places(final Alignment line) {
        return Stream.iterate(0.0, s -> s <= line.road().length(), s -> s + EVERY).toList();
    }
}
