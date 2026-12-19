package melons.innocent.road.sections.making;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * A road, one way, drawn along a line before it is cut into sections: where it begins, and how it bends, rises and
 * falls across as it goes on, each said by itself. It is told along the edge that no branch is on. Cut, it is a section
 * from each place where anything begins to change otherwise to the next, and one for each fork on it. Part of making a
 * specification.
 */
public final class Trace {

    /** How near two places along it are to be one, in centimetres: so near that nothing is out by it further on. */
    private static final double SAME = 0.1;
    private static final double METRE = 100;
    private static final double TENTHS = 10;
    /** How far apart the first places are that the nearest is sought at. */
    private static final double COARSE = 10_000;

    /**
     * A fork on a road.
     *
     * @param where  what is said of it, after the road's name
     * @param of     whose it is
     * @param from   how far along the road it begins
     * @param length how long it is
     * @param kind   whether a branch leaves or joins
     * @param main   what lies across the road after it
     * @param branch and across the branch
     * @param banked how that falls across at the nose, to the right
     * @param nose   how far apart the two are there
     */
    public record Forked(String where, Owned.Owner of, double from, double length, ForkSection.Kind kind, Lanes main,
                         Lanes branch, double banked, double nose) {
    }

    /**
     * A road cut into sections.
     *
     * @param sections them, one after another
     * @param branches the end of each fork's branch, by what is said of the fork
     * @param out      where the road ends
     */
    public record Cut(List<Owned> sections, Map<String, End> branches, End out) {
    }

    private final String name;
    private final End from;
    private final Side branches;
    private final List<Step> bends;
    private final List<Step> slopes;
    private final List<Step> falls;
    /** Where it has come to at each place where its bend begins to change otherwise, with nothing else of it told. */
    private final List<End> knots = new ArrayList<>();

    /**
     * {@code name}, from {@code from}, its branches all on the side {@code branches}; how it bends and rises told along
     * its other edge. What is said of slopes and falls for less than its length stays as it is from there on.
     */
    public Trace(final String name, final End from, final Side branches, final List<Step> bends,
                 final List<Step> slopes, final List<Step> falls) {
        this.name = name;
        this.from = from;
        this.branches = branches;
        this.bends = bends.stream().filter(step -> step.length() > 0).toList();
        this.slopes = slopes.stream().filter(step -> step.length() > 0).toList();
        this.falls = falls.stream().filter(step -> step.length() > 0).toList();
        End at = from;
        knots.add(at);
        for (final Step step : this.bends) {
            at = run("", at, step.length(), step.to(), 0, 0, from.lanes()).works().out(Way.MAIN);
            knots.add(at);
        }
    }

    public String name() {
        return name;
    }

    public End from() {
        return from;
    }

    /** How long it is, along the edge it is told by. */
    public double length() {
        double length = 0;
        for (final Step step : bends) {
            length += step.length();
        }
        return length;
    }

    /**
     * The end it would have {@code s} along it, if it were as wide there as where it begins; level, and flat across.
     */
    public End at(final double s) {
        double gone = 0;
        for (int k = 0; k < bends.size(); k++) {
            final double next = gone + bends.get(k).length();
            if (s <= next || k == bends.size() - 1) {
                return s - gone < SAME / 100 ? knots.get(k) : run("", knots.get(k), s - gone, value(bends, bend(), s,
                        false), 0, 0, from.lanes()).works().out(Way.MAIN);
            }
            gone = next;
        }
        return from;
    }

    /** How far along it is nearest to a place on the map. */
    public double nearest(final double x, final double z) {
        double step = length() / Math.ceil(length() / COARSE);
        double best = 0;
        for (double s = 0; s <= length() + SAME; s += step) {
            best = far(s, x, z) < far(best, x, z) ? s : best;
        }
        for (; step > SAME / METRE; step /= 2) {
            final double before = Math.max(0, best - step);
            final double after = Math.min(length(), best + step);
            best = far(before, x, z) < far(best, x, z) ? before : far(after, x, z) < far(best, x, z) ? after : best;
        }
        return best;
    }

    private double far(final double s, final double x, final double z) {
        final End end = at(s);
        return StrictMath.hypot(end.at().x() - x, end.at().z() - z);
    }

    /** It cut into sections: plain ones of {@code road}, and {@code forks}. */
    public Cut cut(final List<Forked> forks, final Owned.Owner road) {
        final TreeSet<Double> places = new TreeSet<>(List.of(0.0, length()));
        for (final List<Step> steps : List.of(bends, slopes, falls)) {
            double gone = 0;
            for (final Step step : steps) {
                gone += step.length();
                added(places, gone);
            }
        }
        for (final Forked fork : forks) {
            for (final double place : places) {
                if (place > fork.from() + SAME && place < fork.from() + fork.length() - SAME) {
                    throw new IllegalArgumentException(name + " changes otherwise " + place / 100 + " m along it, in"
                            + " the middle of " + fork.where());
                }
            }
            places.removeIf(place -> place > 0 && place < length() && (Math.abs(place - fork.from()) <= SAME ||
                    Math.abs(place - fork.from() - fork.length()) <= SAME));
            places.add(fork.from());
            places.add(fork.from() + fork.length());
        }
        final List<Owned> sections = new ArrayList<>();
        final Map<String, End> ends = new LinkedHashMap<>();
        End at = from;
        double s = 0;
        for (final double next : places.tailSet(0.0, false)) {
            final double begun = s;
            final Forked fork = forks.stream().filter(one -> one.from() == begun).findFirst().orElse(null);
            final Section section = fork == null ? run(name + ", " + Math.round(s * TENTHS) / (METRE * TENTHS) +
                    " m along", at, next - s, value(bends, bend(), next, false), value(slopes, slope(), next, false),
                            value(falls, from.fall().percent(), next, true), at.lanes()) : forked(fork, at, next);
            sections.add(new Owned(section, fork == null ? road : fork.of()));
            if (fork != null) {
                ends.put(fork.where(), fork.kind() == ForkSection.Kind.PARTING ? section.works().out(Way.BRANCH)
                        : section.works().in(Way.BRANCH));
            }
            at = section.works().out(Way.MAIN);
            s = next;
        }
        return new Cut(List.copyOf(sections), ends, at);
    }

    private void added(final TreeSet<Double> places, final double place) {
        final Double near = places.floor(place + SAME);
        if (place < length() && (near == null || near < place - SAME)) {
            places.add(place);
        }
    }

    private ForkSection forked(final Forked fork, final End at, final double next) {
        return new ForkSection(name + ", " + fork.where(), fork.kind(), at, new Run(fork.length(), new Curvature(value(
                bends, bend(), next, false)), new Grade(value(slopes, slope(), next, false)), new Crossfall(value(falls,
                        from.fall().percent(), next, true))), fork.main(), branches, fork.branch(), new Crossfall(fork
                                .banked()), fork.nose());
    }

    private PlainSection run(final String called, final End at, final double length, final double bend,
                             final double slope, final double fall, final Lanes lanes) {
        return new PlainSection(called.isEmpty() ? "a trace" : called, at, new Run(length, new Curvature(bend),
                new Grade(slope), new Crossfall(fall)), branches == Side.RIGHT ? Side.LEFT : Side.RIGHT, lanes);
    }

    /** How sharply it bends where it begins, along the edge it is told by; and how steep it is. */
    private double bend() {
        return edge().bend().value();
    }

    private double slope() {
        return edge().slope().percent();
    }

    private End edge() {
        return branches == Side.RIGHT ? from : from.along(from.lanes().width());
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
