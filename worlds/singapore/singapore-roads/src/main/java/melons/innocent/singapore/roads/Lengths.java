package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.standard.Rules;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Finds how long the parts of a turn are for it to come from where it starts to where it ends, laid out as its road is:
 * each that is open tried a little longer, to see where the turn then comes to, and all mended by that, again and
 * again.
 *
 * @param turn  the turn
 * @param road  it, its sections as long as its parts are said to be
 * @param rules what it is built by
 * @param start where it starts
 * @param end   where it is to end
 */
record Lengths(Turn turn, Road road, Rules rules, Pose start, Pose end) implements Scalar {

    private static final int TIMES = 60;
    /** How near it comes to its end, in centimetres, a degree counting for as much as {@link #DEGREE} of them. */
    private static final double NEAR = 1;
    private static final double DEGREE = 200;
    /** How much longer each part is tried, and how far it is mended at a time, at most; and how short it may be. */
    private static final double TRIED = 10;
    private static final double MENDED = 3_000;
    private static final double SHORTEST = 500;

    /** The turn's road, its lengths found. */
    Road found() {
        final int[] open = IntStream.range(0, turn.parts().size()).filter(k -> turn.parts().get(k).open()).toArray();
        double[] lengths = turn.parts().stream().mapToDouble(Turn.Part::length).toArray();
        for (int time = 0; time < TIMES; time++) {
            final double[] off = off(lengths);
            if (Math.abs(off[0]) + Math.abs(off[1]) + Math.abs(off[2]) < NEAR) {
                return road(lengths);
            }
            final double[][] each = new double[open.length][];
            for (int k = 0; k < open.length; k++) {
                final double[] longer = lengths.clone();
                longer[open[k]] += TRIED;
                final double[] then = off(longer);
                each[k] = IntStream.range(0, open.length).mapToDouble(i -> (then[i] - off[i]) / TRIED).toArray();
            }
            final double all = volume(each[0], each[1], each[2]);
            final double[] mended = {volume(off, each[1], each[2]) / all, volume(each[0], off, each[2]) / all,
                volume(each[0], each[1], off) / all};
            lengths = lengths.clone();
            for (int k = 0; k < open.length; k++) {
                lengths[open[k]] = Math.max(SHORTEST, lengths[open[k]] - Math.clamp(mended[k], -MENDED, MENDED));
            }
        }
        throw new IllegalStateException(turn.name() + " does not come to its end, with parts so long: "
                + IntStream.of(open).mapToObj(k -> turn.parts().get(k)).toList());
    }

    private Road road(final double[] lengths) {
        final List<Section> sections = new ArrayList<>();
        for (int k = 0; k < lengths.length; k++) {
            sections.add(road.sections().get(k).then(lengths[k]));
        }
        return road.laid(sections);
    }

    /** How far off its end it comes, east, north and round. */
    private double[] off(final double[] lengths) {
        final Pose come = new Alignment(new Worked(road(lengths), rules), start).end();
        return new double[] {come.x() - end.x(), come.z() - end.z(), DEGREE * Math.IEEEremainder(come.heading()
                - end.heading(), 360)};
    }

    /** The volume three edges span, its sign with it: what three equations are solved by. */
    private double volume(final double[] a, final double[] b, final double[] c) {
        return a[0] * (b[1] * c[2] - b[2] * c[1]) - a[1] * (b[0] * c[2] - b[2] * c[0]) + a[2] * (b[0] * c[1] - b[1]
                * c[0]);
    }
}
