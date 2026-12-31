package melons.innocent.road.sections.making;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Going;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.Step;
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
    private final Going going;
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
        final Side along = branches == Side.RIGHT ? Side.LEFT : Side.RIGHT;
        this.going = new Going(from, new Going(from, new Line(bends, slopes, falls), along).resting(), along);
        End at = from;
        knots.add(at);
        for (final Step step : going.line().bends()) {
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
        return going.line().length();
    }

    /**
     * The end it would have {@code s} along it, if it were as wide there as where it begins; level, and flat across.
     */
    public End at(final double s) {
        final List<Step> bends = going.line().bends();
        double gone = 0;
        for (int k = 0; k < bends.size(); k++) {
            final double next = gone + bends.get(k).length();
            if (s <= next || k == bends.size() - 1) {
                return s - gone < SAME / 100 ? knots.get(k) : run("", knots.get(k), s - gone, going.bend(s), 0,
                        0, from.lanes()).works().out(Way.MAIN);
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
        final TreeSet<Double> places = going.places();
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
                    " m along", at, going.run(s, next), at.lanes()) : forked(fork, at, next);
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

    private ForkSection forked(final Forked fork, final End at, final double next) {
        final Run run = going.run(next - fork.length(), next);
        return new ForkSection(name + ", " + fork.where(), fork.kind(), at, new Run(fork.length(), run.bend(), run
                .slope(), run.fall(), run.going(), run.ending()), fork.main(), branches, fork.branch(),
                    new Crossfall(fork
                                .banked()), fork.nose());
    }

    private PlainSection run(final String called, final End at, final double length, final double bend,
                             final double slope, final double fall, final Lanes lanes) {
        return run(called.isEmpty() ? "a trace" : called, at, new Run(length, new Curvature(bend), new Grade(slope),
                new Crossfall(fall)), lanes);
    }

    private PlainSection run(final String called, final End at, final Run run, final Lanes lanes) {
        return new PlainSection(called, at, run, going.along(), lanes);
    }

    /** All of it as one section: what it is where nothing is on it and nothing else is asked of any of it. */
    public PlainSection whole() {
        return new PlainSection(name, from, going.line(), going.along(), from.lanes());
    }
}
