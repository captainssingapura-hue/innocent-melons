package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * A road gone along: a line, from the end it goes on from. It is worked out run by run, from each place where anything
 * of it begins to change otherwise to the next; but those are nobody's to know, and are no part of what is specified.
 *
 * @param from  where it begins
 * @param line  how it goes on
 * @param along the edge that is told along
 */
public record Going(End from, Line line, Side along) {

    /** How near two places along it are to be one, in centimetres: so near that nothing is out by it further on. */
    private static final double SAME = 0.1;

    /** The edge it is told along, where it begins. */
    private End edge() {
        return along == Side.LEFT ? from : from.along(from.lanes().width());
    }

    /** How sharply it bends so far along it. */
    public double bend(final double s) {
        return value(line.bends(), edge().bend().value(), s, false);
    }

    /** Where anything of it begins to change otherwise, and where it begins and ends, in order. */
    public TreeSet<Double> places() {
        final double length = line.length();
        final TreeSet<Double> places = new TreeSet<>(List.of(0.0, length));
        for (final List<Step> steps : List.of(line.bends(), line.slopes(), line.falls())) {
            double gone = 0;
            for (final Step step : steps) {
                gone += step.length();
                final Double near = places.floor(gone + SAME);
                if (gone < length && (near == null || near < gone - SAME)) {
                    places.add(gone);
                }
            }
        }
        return places;
    }

    /** How it goes on from {@code begun} along it to {@code ended}, where nothing begins to change between them. */
    public Run run(final double begun, final double ended) {
        return new Run(ended - begun, new Curvature(bend(ended)), new Grade(value(line.slopes(), edge().slope()
                .percent(), ended, false)), new Crossfall(value(line.falls(), from.fall().percent(), ended, true)));
    }

    /** All its runs, one after another. */
    public List<Run> runs() {
        final List<Run> runs = new ArrayList<>();
        double s = 0;
        for (final double next : places().tailSet(0.0, false)) {
            runs.add(run(s, next));
            s = next;
        }
        return runs;
    }

    /** What something comes to {@code s} along, that is {@code first} where the road begins. */
    private double value(final List<Step> steps, final double first, final double s, final boolean eased) {
        double at = first;
        double gone = 0;
        for (final Step step : steps) {
            if (s < gone + step.length() - SAME) {
                final double t = (s - gone) / step.length();
                return at + (step.to() - at) * (eased ? t * t * (3 - 2 * t) : t);
            }
            gone += step.length();
            at = step.to();
        }
        return at;
    }
}
