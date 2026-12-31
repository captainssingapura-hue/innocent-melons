package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.function.DoubleFunction;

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
        return even(line.bends(), edge().bend().value(), s);
    }

    /** And how steep it is there, in percent. */
    private double slope(final double s) {
        return even(line.slopes(), edge().slope().percent(), s);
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
        final Step comes = fall(begun);
        final Step goes = fall(ended);
        return new Run(ended - begun, new Curvature(bend(ended)), new Grade(slope(ended)), new Crossfall(goes.to()),
                comes.going(), goes.going());
    }

    /** The line from {@code begins} along it to {@code ends}: the same road, told from there to there. */
    public Line between(final double begins, final double ends) {
        return new Line(steps(line.bends(), begins, ends, s -> new Step(0, bend(s))), steps(line.slopes(), begins, ends,
                s -> new Step(0, slope(s))), steps(line.falls(), begins, ends, this::fall), fall(begins).going());
    }

    /**
     * The same line, but that its fall comes to rest wherever its bend or its slope begins to change otherwise: as a
     * road does that is made of lengths, each of which changes the one way from its beginning to its end.
     */
    public Line resting() {
        final List<Step> falls = new ArrayList<>();
        double last = 0;
        for (final double next : places().tailSet(0.0, false)) {
            falls.add(new Step(next - last, fall(next).to()));
            last = next;
        }
        return new Line(line.bends(), line.slopes(), falls);
    }

    /** What is told by {@code steps} from the one place to the other: what it is at each, and how far that is on. */
    private List<Step> steps(final List<Step> steps, final double begins, final double ends,
                             final DoubleFunction<Step> told) {
        final List<Step> all = new ArrayList<>();
        double gone = 0;
        double last = begins;
        for (final Step step : steps) {
            gone += step.length();
            if (gone > begins + SAME && gone < ends - SAME) {
                final Step at = told.apply(gone);
                all.add(new Step(gone - last, at.to(), at.going()));
                last = gone;
            }
        }
        final Step at = told.apply(ends);
        all.add(new Step(ends - last, at.to(), at.going()));
        return all;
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

    /** What something that changes evenly comes to {@code s} along, that is {@code first} where the road begins. */
    private double even(final List<Step> steps, final double first, final double s) {
        double at = first;
        double gone = 0;
        for (final Step step : steps) {
            if (s < gone + step.length() - SAME) {
                return at + (step.to() - at) * ((s - gone) / step.length());
            }
            gone += step.length();
            at = step.to();
        }
        return at;
    }

    /** How the road falls across {@code s} along it, and how fast that is changing there. */
    private Step fall(final double s) {
        Step at = new Step(0, from.fall().percent(), line.going());
        double gone = 0;
        for (final Step step : line.falls()) {
            if (s < gone + step.length() - SAME) {
                return s < gone + SAME ? at : between(at, step, (s - gone) / step.length());
            }
            gone += step.length();
            at = step;
        }
        // what is said of it for less than its length stays as it is from there on
        return s > gone + SAME ? new Step(0, at.to()) : at;
    }

    /** What lies between two places it is said at, so great a share of the way from the one to the other. */
    private Step between(final Step one, final Step other, final double t) {
        final double length = other.length();
        final double more = other.to() - one.to();
        return new Step(0, one.to() + more * (t * t * (3 - 2 * t)) + length * t * (1 - t) * (one.going() * (1 - t)
                - other.going() * t), more * 6 * t * (1 - t) / length + one.going() * (1 - t) * (1 - 3 * t) + other
                        .going() * t * (3 * t - 2));
    }
}
