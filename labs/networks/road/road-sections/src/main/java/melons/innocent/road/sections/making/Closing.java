package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Way;

import java.util.List;

/**
 * A road round from one end to another, both given: eased into a curve, round it, and eased out of it into the bend
 * the other end has. How tight the curve is, how far round it goes, and how much longer it is eased in than out, are
 * found so that it comes to the other end exactly; and its slope between, so that it comes there as high. Part of
 * making a specification: what comes of it is written into the sections.
 *
 * @param name   what the road is called
 * @param from   the end it goes on from
 * @param to     the end it is to come to
 * @param eased  how long it is eased, in and out, on the average, in centimetres
 * @param banked how it falls across round the curve, to the right
 */
public record Closing(String name, End from, End to, double eased, Crossfall banked) implements Scalar {

    private static final double PERCENT = 100;
    private static final int ROUNDS = 60;
    /** How near it is to come, in centimetres, and in degrees as so many. */
    private static final double NEAR = 1e-7;
    private static final double LEVER = 1_000;

    /** Its three sections, the curve turning {@code turned} degrees to the right or so in all, about so tight. */
    public List<PlainSection> sections(final double turned, final double radius) {
        double[] tried = {1 / radius, 0, 0};
        tried[1] = round(tried[0], turned);
        double[] off = off(tried);
        for (int k = 0; k < ROUNDS && size(off) > NEAR; k++) {
            final double[] step = step(tried, off);
            // no further at once than it can be trusted
            double share = 1;
            double[] next = moved(tried, step, share);
            while (share > 1e-4 && (!fits(next) || size(off(next)) > size(off))) {
                share /= 2;
                next = moved(tried, step, share);
            }
            tried = next;
            off = off(tried);
        }
        if (size(off) > NEAR || !fits(tried)) {
            throw new IllegalArgumentException(name + " does not come to where it is to end: " + size(off)
                    + " cm off, " + tried[0] + " tight, " + tried[1] + " round");
        }
        return laid(tried, slope(tried));
    }

    /** How long the curve is that, so tight, turns as far as is left after what is eased. */
    private double round(final double tight, final double turned) {
        return (StrictMath.toRadians(turned) - eased * (from.bend().value() + to.bend().value() + 2 * tight) / 2)
                / tight;
    }

    private boolean fits(final double[] tried) {
        return tried[0] > 0 && tried[1] > 0 && Math.abs(tried[2]) < 0.9;
    }

    /** How steep it is all round the curve, so that it comes to the other end as high as that is. */
    private double slope(final double[] tried) {
        final double in = eased * (1 + tried[2]);
        final double out = eased * (1 - tried[2]);
        final double rise = (to.at().up() - from.at().up()) * PERCENT;
        return (rise - in * from.slope().percent() / 2 - out * to.slope().percent() / 2) / (in / 2 + tried[1] + out
                / 2);
    }

    private List<PlainSection> laid(final double[] tried, final double slope) {
        final Curvature tight = new Curvature(tried[0]);
        final Grade steep = new Grade(slope);
        final PlainSection in = new PlainSection(name + ", into its curve", from, new Run(eased * (1 + tried[2]),
                tight, steep, banked), from.lanes());
        final PlainSection round = new PlainSection(name + ", round its curve", end(in), new Run(tried[1], tight, steep,
                banked), from.lanes());
        return List.of(in, round, new PlainSection(name + ", out of its curve", end(round), new Run(eased * (1
                - tried[2]), to.bend(), to.slope(), to.fall()), to.lanes()));
    }

    private End end(final PlainSection section) {
        return section.works().out(Way.MAIN);
    }

    /** How far off the other end it comes: across the map, along it, and round. */
    private double[] off(final double[] tried) {
        final End end = end(laid(tried, 0).getLast());
        return new double[] {end.at().x() - to.at().x(), end.at().z() - to.at().z(), StrictMath.toRadians(
                Math.IEEEremainder(end.at().heading() - to.at().heading(), 360)) * LEVER};
    }

    private double size(final double[] off) {
        return StrictMath.sqrt(off[0] * off[0] + off[1] * off[1] + off[2] * off[2]);
    }

    private double[] moved(final double[] tried, final double[] step, final double share) {
        return new double[] {tried[0] - share * step[0], tried[1] - share * step[1], tried[2] - share * step[2]};
    }

    /** What to change, so that as far as can be told from here it comes there. */
    private double[] step(final double[] tried, final double[] off) {
        final double[] little = {tried[0] * 1e-6, tried[1] * 1e-6, 1e-6};
        final double[][] by = new double[3][];
        for (int k = 0; k < 3; k++) {
            final double[] next = tried.clone();
            next[k] += little[k];
            final double[] then = off(next);
            by[k] = new double[] {(then[0] - off[0]) / little[k], (then[1] - off[1]) / little[k], (then[2] - off[2])
                    / little[k]};
        }
        final double whole = volume(by[0], by[1], by[2]);
        return new double[] {volume(off, by[1], by[2]) / whole, volume(by[0], off, by[2]) / whole, volume(by[0], by[1],
                off) / whole};
    }

    private double volume(final double[] a, final double[] b, final double[] c) {
        return a[0] * (b[1] * c[2] - b[2] * c[1]) - a[1] * (b[0] * c[2] - b[2] * c[0]) + a[2] * (b[0] * c[1] - b[1]
                * c[0]);
    }
}
