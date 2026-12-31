package melons.innocent.grounds.roads.finding;

import melons.innocent.road.sections.Step;
import melons.innocent.road.tracing.Loop;

import java.util.ArrayList;
import java.util.List;

/**
 * How a road that comes round to where it began falls across: all to one side, inward in every bend, and turning over
 * from the one side to the other half way between two bends that go opposite ways. On a straight it goes on falling as
 * it did, for water to run off it.
 */
final class Turning {

    /** A road bending less than this is as good as straight; and one bending the same way for less long, no bend. */
    private static final double GENTLE = 1.0 / 60_000;

    /** A bend: from how far along to how far, and to which side. */
    private record Bend(double from, double to, int side) {
    }

    private final double camber;
    private final double length;
    private final double first;
    private final List<Step> falls = new ArrayList<>();

    /** Of {@code loop}, falling {@code camber} percent, turned over in {@code over} centimetres. */
    Turning(final Loop loop, final double camber, final double over) {
        this.camber = camber;
        this.length = loop.length();
        final List<Bend> bends = bends(loop, over);
        // where it begins it falls as at its end: it is turned over after that, if it has to be
        this.first = bends.isEmpty() ? camber : camber * bends.getLast().side();
        double gone = 0;
        double falling = first;
        double last = 0;
        for (final Bend bend : bends) {
            if (bend.side() * falling < 0) {
                final double middle = (last + bend.from()) / 2;
                final double begins = Math.max(gone, middle - over / 2);
                falls.add(new Step(begins - gone, falling));
                falling = -falling;
                falls.add(new Step(over, falling));
                gone = begins + over;
            }
            last = bend.to();
        }
        falls.add(new Step(length - gone, falling));
    }

    /** Its bends as they come, those the same way that follow each other as one. */
    private List<Bend> bends(final Loop loop, final double over) {
        final int many = (int) Math.ceil(length / 100);
        final List<Bend> bends = new ArrayList<>();
        double from = 0;
        int side = 0;
        for (final Loop.At at : loop.places(many)) {
            final int now = Math.abs(at.bend()) < GENTLE ? 0 : (int) Math.signum(at.bend());
            if (now != side) {
                joined(bends, new Bend(from, at.along(), side), over);
                from = at.along();
                side = now;
            }
        }
        joined(bends, new Bend(from, length, side), over);
        return bends;
    }

    private void joined(final List<Bend> bends, final Bend bend, final double over) {
        if (bend.side() == 0 || bend.to() - bend.from() < over) {
            return;
        }
        if (!bends.isEmpty() && bends.getLast().side() == bend.side()) {
            bends.set(bends.size() - 1, new Bend(bends.getLast().from(), bend.to(), bend.side()));
        } else {
            bends.add(bend);
        }
    }

    /** How it falls where it begins, to the right, in percent. */
    double first() {
        return first;
    }

    List<Step> falls() {
        return List.copyOf(falls);
    }

    /** And {@code s} along it. */
    double fall(final double s) {
        double at = first;
        double gone = 0;
        for (final Step step : falls) {
            if (s < gone + step.length()) {
                final double t = (s - gone) / step.length();
                return at + (step.to() - at) * t * t * (3 - 2 * t);
            }
            gone += step.length();
            at = step.to();
        }
        return at;
    }
}
