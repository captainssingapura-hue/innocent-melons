package melons.innocent.road.sections.listed;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.BothWays;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.Collectors;

/**
 * How the figures of a road are written: lengths in metres, bends as one over kilometres, slopes and falls in percent,
 * and each as finely as nobody could tell it from the road it was written from.
 */
record Figures() {

    /** What is told of an end, in order. */
    static final List<String> END = List.of("east", "north", "up", "heading", "slope", "fall", "bend");

    private static final String NONE = "-";
    private static final String APART = " / ";
    private static final double METRE = 100;
    private static final double KILOMETRE = 100_000;

    String metres(final double centimetres) {
        return told(centimetres / METRE, 4);
    }

    double centimetres(final String metres) {
        return Double.parseDouble(metres) * METRE;
    }

    String percent(final double percent) {
        return told(percent, 6);
    }

    /** So finely that a road of kilometres comes to where it did. */
    private String bend(final double bend) {
        return told(bend * KILOMETRE, 8);
    }

    /** {@code value} to so many places, and none that say nothing. */
    private String told(final double value, final int places) {
        String text = String.format(Locale.ROOT, "%." + places + "f", value);
        while (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
        }
        text = text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
        return text.equals(NONE + "0") ? "0" : text;
    }

    /** What lies across a way: the shoulder on its left, each lane, and the shoulder on its right. */
    String lanes(final Lanes lanes) {
        final List<String> all = new ArrayList<>(List.of(metres(lanes.left())));
        lanes.wide().forEach(wide -> all.add(metres(wide)));
        all.add(metres(lanes.right()));
        return String.join(" ", all);
    }

    Lanes lanes(final String text) {
        final List<Double> all = new Table.Words(text, ' ').all().stream().map(this::centimetres).toList();
        return new Lanes(all.getFirst(), all.subList(1, all.size() - 1), all.getLast());
    }

    /** What comes the other way on the left, how far apart the two ways are, and what goes ahead. */
    String both(final BothWays both) {
        return lanes(both.against()) + APART + metres(both.apart()) + APART + lanes(both.ahead());
    }

    BothWays both(final String text) {
        final int one = text.indexOf(APART);
        final int other = text.lastIndexOf(APART);
        return new BothWays(lanes(text.substring(0, one)), centimetres(text.substring(one + APART.length(), other)),
                lanes(text.substring(other + APART.length())));
    }

    List<String> end(final End end) {
        return List.of(metres(end.at().x()), metres(end.at().z()), metres(end.at().up()), told(end.at().heading(), 7),
                percent(end.slope().percent()), percent(end.fall().percent()), bend(end.bend().value()));
    }

    End end(final Table.Row row, final Lanes lanes) {
        return new End(new Pose(centimetres(row.said("east")), centimetres(row.said("north")), centimetres(row.said(
                "up")), Double.parseDouble(row.said("heading"))), new Grade(Double.parseDouble(row.said("slope"))),
                new Crossfall(Double.parseDouble(row.said("fall"))), new Curvature(Double.parseDouble(row.said("bend"))
                        / KILOMETRE), lanes);
    }

    String bends(final List<Step> steps) {
        return steps(steps, this::bend);
    }

    List<Step> bends(final String text) {
        return steps(text, bend -> bend / KILOMETRE);
    }

    String percents(final List<Step> steps) {
        return steps(steps, this::percent);
    }

    List<Step> percents(final String text) {
        return steps(text, percent -> percent);
    }

    /** How fast a fall changes, in percent for each metre. */
    String going(final double going) {
        return told(going * METRE, 6);
    }

    double going(final String text) {
        return Double.parseDouble(text) / METRE;
    }

    /** Each as so far on, and what it comes to there; and how fast it is still changing, where it is. */
    private String steps(final List<Step> steps, final DoubleFunction<String> as) {
        return steps.isEmpty() ? NONE : steps.stream().map(step -> metres(step.length()) + ":" + as.apply(step.to())
                + (step.going() == 0 ? "" : ":" + going(step.going()))).collect(Collectors.joining(" "));
    }

    private List<Step> steps(final String text, final DoubleUnaryOperator from) {
        return text.equals(NONE) ? List.of() : new Table.Words(text, ' ').all().stream().map(one -> new Table.Words(one,
                ':').all()).map(one -> new Step(centimetres(one.getFirst()), from.applyAsDouble(Double.parseDouble(one
                        .get(1))), one.size() > 2 ? going(one.get(2)) : 0)).toList();
    }
}
