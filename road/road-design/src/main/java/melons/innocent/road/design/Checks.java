package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.core.Eased;
import melons.innocent.road.core.Seam;
import melons.innocent.road.spec.Crossing;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoublePredicate;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.Stream;

/**
 * What is wrong with roads as they are asked to be, found with no land under them: too steep at an edge, folded over
 * in a bend, asking more grip than there is, standing in water, its changes too close together, or too low over what
 * it crosses for a bridge; and with more lanes than the road it leaves or joins, or coming out beside those it joins.
 *
 * @param standards what they are built to
 */
public record Checks(Standards standards) implements StatelessFunctionalObject {

    /** How far apart along a road it is looked at, in centimetres. */
    private static final double LOOK = 50;
    /** How many times its depth a bridge's deck spans. */
    private static final double SLENDER = 20;
    private static final double PERCENT = 100;
    /** How far off the lanes it joins a road may come out. */
    private static final double ASTRAY = 10;

    /**
     * What is wrong with {@code network}'s roads, which nothing is wrong with between themselves. A road some of whose
     * lengths are still to be derived is not looked at.
     */
    public List<Finding> findings(final Network network) {
        final List<Finding> findings = new ArrayList<>(network.roads().stream()
                .filter(road -> road.length().isPresent())
                .flatMap(road -> findings(road, standards.rules(road.asked(), network.over(road)).orElseThrow())
                        .stream()).toList());
        findings.addAll(forks(new Layout(network, standards)));
        return findings;
    }

    /** What is wrong where one road leaves or joins another: more lanes than there are, or an end off its lanes. */
    private List<Finding> forks(final Layout layout) {
        final List<Finding> findings = new ArrayList<>();
        layout.network().forks().forEach(fork -> layout.forked(fork).filter(f -> f.lanes() > f.beside()[0])
                .ifPresent(f -> findings.add(new Finding(f.branch().road().name(), Finding.Kind.LANES, f.leaving() ? 0
                        : f.branch().length(), f.leaving() ? 0 : f.branch().length(), f.lanes() - f.beside()[0], 0))));
        for (final Layout.Joined joined : layout.joined()) {
            if (joined.off() > ASTRAY) {
                final double end = layout.lines().get(joined.road()).road().length();
                findings.add(new Finding(joined.road(), Finding.Kind.ASTRAY, end, end, joined.off(), ASTRAY));
            }
        }
        return findings;
    }

    /** What is wrong with {@code road}, built to {@code rules}. */
    public List<Finding> findings(final Road road, final Rules rules) {
        final Worked worked = new Worked(road, rules);
        final List<Finding> findings = new ArrayList<>();
        findings.addAll(along(worked, Finding.Kind.STEEP, s -> steep(worked, s), rules.falls().steepest(), true));
        findings.addAll(along(worked, Finding.Kind.FOLDED, s -> inward(worked, s), 1, true));
        findings.addAll(along(worked, Finding.Kind.GRIP, s -> leant(worked, rules, s), rules.motion().grip(), true));
        findings.addAll(along(worked, Finding.Kind.UNDRAINED, s -> drained(worked, s), rules.falls().drained(),
                false));
        Stream.of(Stream.of(worked.slope(), worked.bend()), worked.falls().stream(), worked.widths().stream())
                .flatMap(all -> all).forEach(eased -> findings.addAll(cramped(worked, eased)));
        road.crossings().forEach(crossing -> findings.addAll(shallow(worked, crossing)));
        return findings.stream().distinct().toList();
    }

    /** Each stretch where {@code value} is past {@code allowed}: over it, or under. */
    private List<Finding> along(final Worked worked, final Finding.Kind kind, final DoubleUnaryOperator value,
                                final double allowed, final boolean over) {
        final DoublePredicate wrong = v -> over ? v > allowed + 1e-9 : v < allowed - 1e-9;
        final List<Finding> findings = new ArrayList<>();
        final int looks = (int) Math.ceil(worked.length() / LOOK);
        Finding open = null;
        for (int k = 0; k <= looks; k++) {
            final double s = Math.min(k * LOOK, worked.length());
            final double v = value.applyAsDouble(s);
            if (wrong.test(v)) {
                final double worst = open == null ? v : over ? Math.max(open.worst(), v) : Math.min(open.worst(), v);
                open = new Finding(worked.road().name(), kind, open == null ? s : open.from(), s, worst, allowed);
            } else if (open != null) {
                findings.add(open);
                open = null;
            }
        }
        if (open != null) {
            findings.add(open);
        }
        return findings;
    }

    /** How steep it is at its steeper edge, in percent: steeper than its line inside a bend, where it is shorter. */
    private double steep(final Worked worked, final double s) {
        final double inward = inward(worked, s);
        return Math.abs(worked.slope().at(s).percent()) / Math.max(1 - inward, 1e-9);
    }

    /** How far in to the middle of its bend its inner edge reaches, as a share of the way: all the way, it folds. */
    private double inward(final Worked worked, final double s) {
        final double curvature = worked.bend().at(s).value();
        return Math.abs(curvature) * worked.edge(curvature > 0 ? Side.RIGHT : Side.LEFT, s);
    }

    /** How much grip the lane asking most asks, over and above what its banking gives. */
    private double leant(final Worked worked, final Rules rules, final double s) {
        final double push = rules.motion().push(worked.bend().at(s).value());
        double most = 0;
        for (int k = 0; k < worked.falls().size(); k++) {
            if (worked.road().strips().listed().get(k) instanceof Strip.Lane && worked.widths().get(k).at(s).wide() > 0
                    && push != 0) {
                most = Math.max(most, Math.abs(push - worked.falls().get(k).at(s).percent() / PERCENT));
            }
        }
        return most;
    }

    /** How steeply the paved strip falling least falls, whichever way it falls most. */
    private double drained(final Worked worked, final double s) {
        double least = Double.POSITIVE_INFINITY;
        for (int k = 0; k < worked.falls().size(); k++) {
            final Strip strip = worked.road().strips().listed().get(k);
            if ((strip instanceof Strip.Lane || strip instanceof Strip.Shoulder)
                    && worked.widths().get(k).at(s).wide() > 0) {
                least = Math.min(least, StrictMath.hypot(worked.slope().at(s).percent(),
                        worked.falls().get(k).at(s).percent()));
            }
        }
        return least;
    }

    /** Each change that begins before the one before it has ended, or off either end of the road. */
    private List<Finding> cramped(final Worked worked, final Eased<?> eased) {
        final List<Finding> findings = new ArrayList<>();
        double from = 0;
        double taken = 0;
        for (final Seam<?> seam : eased.seams()) {
            findings.addAll(cramped(worked, from, seam.at(), taken + seam.length() / 2));
            from = seam.at();
            taken = seam.length() / 2;
        }
        findings.addAll(cramped(worked, from, worked.length(), taken));
        return findings;
    }

    private List<Finding> cramped(final Worked worked, final double from, final double to, final double wanted) {
        return wanted <= to - from + 1e-6 ? List.of() : List.of(new Finding(worked.road().name(),
                Finding.Kind.CRAMPED, from, to, wanted, to - from));
    }

    /** Whether a deck over {@code crossing} has less depth than its opening wants, on a road whose height is said. */
    private List<Finding> shallow(final Worked worked, final Crossing crossing) {
        if (!(worked.road().start() instanceof End.Placed(final var at))) {
            return List.of();
        }
        final double wide = worked.edge(Side.LEFT, crossing.at()) + worked.edge(Side.RIGHT, crossing.at());
        final double opening = crossing.opening(wide);
        final double from = Math.max(0, crossing.at() - opening / 2);
        final double to = Math.min(worked.length(), crossing.at() + opening / 2);
        double lowest = Double.POSITIVE_INFINITY;
        for (double s = from; s <= to; s += LOOK) {
            lowest = Math.min(lowest, worked.risen(s) + lowest(worked, s));
        }
        final double left = at.up() + lowest - crossing.level() - crossing.headroom();
        return left >= opening / SLENDER ? List.of() : List.of(new Finding(worked.road().name(),
                Finding.Kind.SHALLOW, from, to, left, opening / SLENDER));
    }

    /** How high the foot of its pavement is at its lowest across, over its line. */
    private double lowest(final Worked worked, final double s) {
        double lowest = Double.POSITIVE_INFINITY;
        for (final Side side : Side.values()) {
            double top = 0;
            for (final int k : worked.strips(side).toArray()) {
                final double depth = worked.section(s).laid().get(k).pavement().stated().orElseThrow().depth();
                final double outer = top - side.sign() * worked.falls().get(k).at(s).percent() / PERCENT
                        * worked.widths().get(k).at(s).wide();
                lowest = Math.min(lowest, Math.min(top, outer) - depth);
                top = outer;
            }
        }
        return lowest;
    }
}
