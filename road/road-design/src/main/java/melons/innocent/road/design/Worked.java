package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Eased;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.RunOff;
import melons.innocent.road.core.Seam;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.core.Taper;
import melons.innocent.road.core.VerticalCurve;
import melons.innocent.road.core.Width;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Profile;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Settling;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

/**
 * A road worked out all along it, from what it is asked to be and the rules it keeps: its slope and its bend, and how
 * each of its strips falls and how wide it is, each eased from section to section. Where a bend and its banking change
 * together, both take the longer of the two. In centimetres.
 *
 * @param road   it, settled
 * @param slope  how it rises along
 * @param bend   how it bends
 * @param falls  how each strip falls across, left to right
 * @param widths how wide each strip is
 */
public record Worked(Road road, Eased<Grade> slope, Eased<Curvature> bend, List<Eased<Crossfall>> falls,
                     List<Eased<Width>> widths) implements Scalar {

    private static final double PERCENT = 100;

    public Worked {
        falls = List.copyOf(falls);
        widths = List.copyOf(widths);
    }

    /** {@code road}, every section's length stated, worked out by {@code rules}. */
    public Worked(final Road road, final Rules rules) {
        this(road, rules, List.of());
    }

    /**
     * The same, some of its lanes {@code handed} to another road or from one at those places along it: there it is as
     * wide as it is to be at once, the lanes going on beside it.
     */
    public Worked(final Road road, final Rules rules, final List<Double> handed) {
        this(new Easing(new Settling(rules).settled(new Profile(road).graded(OptionalDouble.empty(),
                OptionalDouble.empty())), rules, handed));
    }

    private Worked(final Easing easing) {
        this(easing.road(), easing.slope(), easing.bend().noShorter(easing.turns()),
                easing.falls().stream().map(fall -> fall.noShorter(easing.bend().seams())).toList(), easing.widths());
    }

    /** How long it is. */
    public double length() {
        return road.length().orElseThrow();
    }

    /** The section {@code s} along it is in. */
    public Section section(final double s) {
        double end = 0;
        for (final Section section : road.sections()) {
            end += section.length().or(0.0);
            if (s < end) {
                return section;
            }
        }
        return road.sections().getLast();
    }

    /** How much higher its line is {@code s} along it than at its start. */
    public double risen(final double s) {
        return slope.sum(s, grade -> grade.percent() / PERCENT);
    }

    /** How far round it has turned {@code s} along it, in radians: to the right, above nothing. */
    public double turned(final double s) {
        return bend.sum(s, Curvature::value);
    }

    /** How far its edge on {@code side} is from its line, {@code s} along it. */
    public double edge(final Side side, final double s) {
        double edge = 0;
        for (final int k : strips(side).toArray()) {
            edge += widths.get(k).at(s).wide();
        }
        return edge;
    }

    /** Its strips on {@code side} of its line, by their places left to right, going out from it. */
    IntStream strips(final Side side) {
        final int line = road.strips().line();
        return side == Side.RIGHT ? IntStream.range(line, road.strips().count())
                : IntStream.range(0, line).map(k -> line - 1 - k);
    }

    /** Each attribute through a road's sections. */
    private record Easing(Road road, Rules rules, List<Double> handed) {

        private Design design() {
            final double widest = road.sections().stream().mapToDouble(section -> Math.max(
                    wide(section, 0, road.strips().line()), wide(section, road.strips().line(), road.strips().count())))
                    .max().orElseThrow();
            return new Design(rules.motion().speed(), 2 * widest);
        }

        Eased<Grade> slope() {
            return new Eased<>(starts(), through(section -> section.slope().or(new Grade(0))), VerticalCurve::new,
                    (curve, rising) -> rising ? curve.sag(design()) : curve.crest(design()));
        }

        Eased<Curvature> bend() {
            return new Eased<>(starts(), through(section -> new Curvature(section.bend().curvature())), Spiral::new,
                    (spiral, rising) -> spiral.length(design()));
        }

        List<Eased<Crossfall>> falls() {
            return strips(k -> new Eased<>(starts(), through(section -> section.laid().get(k).fall()
                    .or(new Crossfall(0))), RunOff::new, (runOff, rising) -> runOff.length(design())));
        }

        List<Eased<Width>> widths() {
            return strips(k -> new Eased<>(starts(), through(section -> new Width(section.laid().get(k).wide())),
                    Taper::new, (taper, rising) -> taper.length(design())).broken(handed));
        }

        /** Every change of fall, whichever strip's. */
        List<Seam<Crossfall>> turns() {
            return falls().stream().flatMap(fall -> fall.seams().stream()).toList();
        }

        private <T> List<T> strips(final IntFunction<T> each) {
            return IntStream.range(0, road.strips().count()).mapToObj(each).toList();
        }

        private <T> List<T> through(final Function<Section, T> value) {
            return road.sections().stream().map(value).toList();
        }

        private List<Double> starts() {
            final List<Double> starts = new ArrayList<>();
            double start = 0;
            for (final Section section : road.sections()) {
                starts.add(start);
                if (!(section.length() instanceof Given.Stated<Double>(final Double length))) {
                    throw new IllegalArgumentException(road.name() + " has a length still to be derived");
                }
                start += length;
            }
            return starts;
        }

        private double wide(final Section section, final int from, final int to) {
            double wide = 0;
            for (int k = from; k < to; k++) {
                wide += section.laid().get(k).wide();
            }
            return wide;
        }
    }
}
