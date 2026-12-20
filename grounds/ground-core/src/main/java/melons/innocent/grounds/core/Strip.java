package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A strip of surface: its left edge and its right, the way it goes, told at as many places along the one as along the
 * other, and straight between. A road's underside is one that bends, climbs and tilts; a building's is one that does
 * none of it, told where it begins and where it ends.
 */
public record Strip(List<Spot> left, List<Spot> right) implements Scalar, Begun {

    /** How near the end of one is to the beginning of another for that to go on from it, in centimetres. */
    private static final double SAME = 0.1;

    public Strip {
        left = List.copyOf(left);
        right = List.copyOf(right);
        if (left.size() != right.size() || left.size() < 2) {
            throw new IllegalArgumentException("a strip is told at two places at least, and as often along each edge");
        }
    }

    @Override
    public Spot begins() {
        return left.getFirst();
    }

    /** How far along it each of its places is, along its middle and level, in centimetres. */
    public List<Double> along() {
        final List<Double> along = new ArrayList<>(List.of(0.0));
        for (int k = 1; k < left.size(); k++) {
            final Spot way = left.get(k).plus(right.get(k)).minus(left.get(k - 1)).minus(right.get(k - 1)).times(0.5);
            along.add(along.getLast() + Math.hypot(way.across(), way.along()));
        }
        return along;
    }

    /** It as flat pieces, two to each length of it, since one that tilts more as it goes is not flat all across. */
    public List<Flat> flats() {
        final List<Flat> flats = new ArrayList<>();
        for (int k = 0; k + 1 < left.size(); k++) {
            flats.addAll(flats(k));
        }
        return flats;
    }

    /** The two of one length of it. */
    List<Flat> flats(final int k) {
        return List.of(new Flat(List.of(left.get(k), right.get(k), right.get(k + 1))), new Flat(List.of(left.get(k),
                right.get(k + 1), left.get(k + 1))));
    }

    /** Its corners, all round it: along its left edge and back along its right. */
    public List<Spot> round() {
        final List<Spot> round = new ArrayList<>(left);
        round.addAll(right.reversed());
        return round;
    }

    /** The same from {@code corner}. */
    public Strip from(final Spot corner) {
        return new Strip(left.stream().map(one -> one.minus(corner)).toList(), right.stream().map(one -> one.minus(
                corner)).toList());
    }

    /** The same so much higher. */
    public Strip raised(final double by) {
        return from(new Spot(0, -by, 0));
    }

    /** It with so much more all round it, going on there as it does. */
    public Strip wider(final double by) {
        final List<Spot> lefts = new ArrayList<>();
        final List<Spot> rights = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            lefts.add(on(right.get(k), left.get(k), by));
            rights.add(on(left.get(k), right.get(k), by));
        }
        for (final List<Spot> side : List.of(lefts, rights)) {
            side.addFirst(on(side.get(1), side.getFirst(), by));
            side.addLast(on(side.get(side.size() - 2), side.getLast(), by));
        }
        return new Strip(lefts, rights);
    }

    /** It as it is, but going on for so much more at either end as it does there; its places are its own still. */
    public Strip longer(final double by) {
        final List<Spot> lefts = new ArrayList<>(left);
        final List<Spot> rights = new ArrayList<>(right);
        final int last = left.size() - 1;
        for (final List<Spot> side : List.of(lefts, rights)) {
            final Spot first = on(side.get(1), side.get(0), by);
            final Spot end = on(side.get(last - 1), side.get(last), by);
            side.set(0, first);
            side.set(last, end);
        }
        return new Strip(lefts, rights);
    }

    /** So far beyond {@code to}, going on from {@code from}. */
    private Spot on(final Spot from, final Spot to, final double by) {
        final Spot way = to.minus(from);
        return to.plus(way.times(by / Math.hypot(way.across(), way.along())));
    }

    /** What lies beyond its left edge from so far out to so far, or within it where that is less than nothing. */
    public Strip leftward(final double from, final double to) {
        final List<Spot> lefts = new ArrayList<>();
        final List<Spot> rights = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            lefts.add(on(right.get(k), left.get(k), to));
            rights.add(on(right.get(k), left.get(k), from));
        }
        return new Strip(lefts, rights);
    }

    /** And beyond its right edge. */
    public Strip rightward(final double from, final double to) {
        final List<Spot> lefts = new ArrayList<>();
        final List<Spot> rights = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            lefts.add(on(left.get(k), right.get(k), from));
            rights.add(on(left.get(k), right.get(k), to));
        }
        return new Strip(lefts, rights);
    }

    /** As much of it as is from so far along it to so far. */
    public Strip part(final double from, final double to) {
        final List<Double> along = along();
        final List<Spot> lefts = new ArrayList<>(List.of(at(left, along, from)));
        final List<Spot> rights = new ArrayList<>(List.of(at(right, along, from)));
        for (int k = 0; k < along.size(); k++) {
            if (along.get(k) > from + SAME && along.get(k) < to - SAME) {
                lefts.add(left.get(k));
                rights.add(right.get(k));
            }
        }
        lefts.add(at(left, along, to));
        rights.add(at(right, along, to));
        return new Strip(lefts, rights);
    }

    /** The same, told at the places so far along it too. */
    public Strip told(final List<Double> places) {
        final List<Double> along = along();
        final List<Double> all = new ArrayList<>(along);
        for (final double place : places) {
            if (place > 0 && place < along.getLast() && all.stream().allMatch(one -> Math.abs(one - place) > SAME)) {
                all.add(place);
            }
        }
        all.sort(Double::compare);
        return new Strip(all.stream().map(s -> at(left, along, s)).toList(), all.stream().map(s -> at(right, along, s))
                .toList());
    }

    /** It so much lower at each of its places. */
    public Strip lowered(final List<Double> by) {
        final List<Spot> lefts = new ArrayList<>();
        final List<Spot> rights = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            final Spot down = new Spot(0, by.get(k), 0);
            lefts.add(left.get(k).minus(down));
            rights.add(right.get(k).minus(down));
        }
        return new Strip(lefts, rights);
    }

    /** It with so much more on either side, or less where that is less than nothing, and as long. */
    public Strip sideways(final double by) {
        return new Strip(leftward(0, by).left, rightward(0, by).right);
    }

    /** The place on its left edge that is so far along it; and on its right. */
    public Spot leftAt(final double s) {
        return at(left, along(), s);
    }

    public Spot rightAt(final double s) {
        return at(right, along(), s);
    }

    private Spot at(final List<Spot> side, final List<Double> along, final double s) {
        int k = 1;
        while (k + 1 < along.size() && along.get(k) < s) {
            k++;
        }
        final double share = (s - along.get(k - 1)) / (along.get(k) - along.get(k - 1));
        return side.get(k - 1).plus(side.get(k).minus(side.get(k - 1)).times(share));
    }

    /** Whether {@code next} goes on from where this ends. */
    public boolean goesOn(final Strip next) {
        return next.left.getFirst().minus(left.getLast()).length() < SAME
                && next.right.getFirst().minus(right.getLast()).length() < SAME;
    }

    /** The two as one, {@code next} going on from this. */
    public Strip then(final Strip next) {
        final List<Spot> lefts = new ArrayList<>(left);
        final List<Spot> rights = new ArrayList<>(right);
        lefts.addAll(next.left.subList(1, next.left.size()));
        rights.addAll(next.right.subList(1, next.right.size()));
        return new Strip(lefts, rights);
    }
}
