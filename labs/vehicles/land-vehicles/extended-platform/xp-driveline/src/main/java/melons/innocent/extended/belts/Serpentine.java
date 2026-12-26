package melons.innocent.extended.belts;

import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The line a flat belt runs along round pulleys in a plane, bent either way: round some with its ribs, their middles to
 * the left of its run, and round others with its back, their middles to the right. The pulleys are in the order it
 * comes to them, round to the left.
 *
 * @param wheels the pulleys it runs round
 */
public record Serpentine(List<Wheel> wheels) {

    /** How much of a turn is drawn as one straight, in radians. */
    private static final double STEP = Math.PI / 30;

    /**
     * A pulley it runs round.
     *
     * @param middle its middle
     * @param round  how far the belt's own middle is from that
     * @param backed whether the belt's back is on it
     */
    public record Wheel(Spot middle, double round, boolean backed) {

        /** How far to the left of the belt its middle is. */
        double left() {
            return backed ? -round : round;
        }
    }

    public Serpentine {
        wheels = List.copyOf(wheels);
        if (wheels.size() < 2) {
            throw new IllegalArgumentException("a belt runs round two pulleys at least");
        }
    }

    /** Which way it runs from pulley {@code i} to the next, in radians from across toward up. */
    double heading(final int i) {
        final Wheel a = wheels.get(i);
        final Wheel b = wheels.get((i + 1) % wheels.size());
        final double apart = a.middle().distance(b.middle());
        final double off = (b.left() - a.left()) / apart;
        if (Math.abs(off) >= 1) {
            throw new IllegalArgumentException("pulleys too near each other: " + a + ", " + b);
        }
        final Spot to = a.middle().to(b.middle());
        return Math.atan2(to.v(), to.u()) - Math.asin(off);
    }

    /** How far round pulley {@code i} it is wrapped, in radians. */
    public double wrapped(final int i) {
        final double turned = heading(i) - heading((i - 1 + wheels.size()) % wheels.size());
        final double all = 2 * Math.PI;
        return ((wheels.get(i).backed() ? -turned : turned) % all + all) % all;
    }

    /** How long it is. */
    public double length() {
        double length = 0;
        for (int i = 0; i < wheels.size(); i++) {
            final double off = wheels.get((i + 1) % wheels.size()).left() - wheels.get(i).left();
            final double apart = wheels.get(i).middle().distance(wheels.get((i + 1) % wheels.size()).middle());
            length += Math.sqrt(apart * apart - off * off) + wrapped(i) * wheels.get(i).round();
        }
        return length;
    }

    /** The line {@code left} of its middle, all round it, straight from each place to the next. */
    public List<Spot> line(final double left) {
        final List<Spot> line = new ArrayList<>();
        for (int i = 0; i < wheels.size(); i++) {
            final Wheel wheel = wheels.get(i);
            final double leaving = heading(i);
            final double turned = wheel.backed() ? -wrapped(i) : wrapped(i);
            final int steps = Math.max(1, (int) Math.ceil(Math.abs(turned) / STEP));
            for (int k = 0; k <= steps; k++) {
                final double way = leaving - turned * (steps - k) / steps;
                final double off = left - wheel.left();
                line.add(new Spot(wheel.middle().u() - Math.sin(way) * off, wheel.middle().v() + Math.cos(way) * off));
            }
        }
        return line;
    }
}
