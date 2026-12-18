package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Grade;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.TreeMap;

/**
 * The curve a road's surface makes up and down, as its sections say it: the places where one section goes over into the
 * next, or the road begins or ends, whose heights are said; the slopes that are stated; and straight between, each run
 * of sections whose slopes are not stated as steep, all of it, as takes it from the one place said to the next. Before
 * the first place said and past the last, it lies level. However each change of slope is eased is the standard's to
 * say, as a bend is eased round a corner. In centimetres.
 *
 * @param road it
 */
public record Profile(Road road) implements Scalar {

    /** How near two heights are to be one, in centimetres. */
    private static final double NEAR = 1;
    private static final double PERCENT = 100;

    /**
     * The same road, each section's slope stated: as it says, or else as its profile has it, its start {@code start}
     * high and its far end {@code finish}, where those are known. The same road, if any section's length is not stated.
     */
    public Road graded(final OptionalDouble start, final OptionalDouble finish) {
        final List<Section> sections = road.sections();
        if (sections.stream().anyMatch(section -> section.length().stated().isEmpty())
                || sections.stream().allMatch(section -> section.slope().stated().isPresent())) {
            return road;
        }
        final double[] grades = grades(start, finish);
        final List<Section> graded = new ArrayList<>();
        for (int k = 0; k < sections.size(); k++) {
            graded.add(sections.get(k).rising(new Grade(grades[k])));
        }
        return road.laid(graded);
    }

    /** What is wrong with it: two heights said of one place, or slopes and heights said that cannot both be so. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final List<Section> sections = road.sections();
        for (int k = 0; k + 1 < sections.size(); k++) {
            final OptionalDouble end = up(sections.get(k).end());
            final OptionalDouble next = up(sections.get(k + 1).start());
            if (end.isPresent() && next.isPresent() && Math.abs(end.getAsDouble() - next.getAsDouble()) > NEAR) {
                problems.add(String.format(Locale.ROOT, "%s is said to be %.2f m and %.2f m high where its section %d"
                        + " ends", road.name(), end.getAsDouble() / PERCENT, next.getAsDouble() / PERCENT, k + 1));
            }
        }
        if (sections.stream().allMatch(section -> section.length().stated().isPresent())) {
            final TreeMap<Integer, Double> said = said(OptionalDouble.empty(), OptionalDouble.empty());
            Integer from = null;
            for (final int to : said.keySet()) {
                if (from != null && derived(from, to) == 0 && Math.abs(said.get(to) - said.get(from) - risen(from, to))
                        > NEAR) {
                    problems.add(String.format(Locale.ROOT, "%s rises %.2f m from where its section %d begins to"
                            + " where its section %d ends, as its slopes are stated, and is said to rise %.2f m",
                            road.name(), risen(from, to) / PERCENT, from + 1, to, (said.get(to) - said.get(from))
                                    / PERCENT));
                }
                from = to;
            }
        }
        return List.copyOf(problems);
    }

    /** Each section's slope, in percent: its road {@code start} high where it begins, {@code finish} at its end. */
    private double[] grades(final OptionalDouble start, final OptionalDouble finish) {
        final List<Section> sections = road.sections();
        final double[] grades = new double[sections.size()];
        for (int k = 0; k < sections.size(); k++) {
            grades[k] = sections.get(k).slope().stated().map(Grade::percent).orElse(0.0);
        }
        final TreeMap<Integer, Double> said = said(start, finish);
        Integer from = null;
        for (final int to : said.keySet()) {
            final double derived = from == null ? 0 : derived(from, to);
            if (derived > 0) {
                final double steep = (said.get(to) - said.get(from) - risen(from, to)) / derived * PERCENT;
                for (int k = from; k < to; k++) {
                    grades[k] = sections.get(k).slope().stated().isPresent() ? grades[k] : steep;
                }
            }
            from = to;
        }
        return grades;
    }

    /** How high it is at each place that is said, by the place's number: 0 where it begins, k where section k ends. */
    private TreeMap<Integer, Double> said(final OptionalDouble start, final OptionalDouble finish) {
        final List<Section> sections = road.sections();
        final TreeMap<Integer, Double> said = new TreeMap<>();
        start.ifPresent(up -> said.put(0, up));
        finish.ifPresent(up -> said.put(sections.size(), up));
        for (int k = 0; k < sections.size(); k++) {
            final int at = k;
            up(sections.get(k).start()).ifPresent(up -> said.put(at, up));
            up(sections.get(k).end()).ifPresent(up -> said.put(at + 1, up));
        }
        return said;
    }

    /** How far its sections from the {@code from}th to before the {@code to}th rise as their slopes are stated. */
    private double risen(final int from, final int to) {
        double risen = 0;
        for (int k = from; k < to; k++) {
            final Section section = road.sections().get(k);
            risen += section.slope().stated().map(Grade::percent).orElse(0.0) / PERCENT * section.length().or(0.0);
        }
        return risen;
    }

    /** How long its sections from the {@code from}th to before the {@code to}th are, whose slopes are not stated. */
    private double derived(final int from, final int to) {
        double derived = 0;
        for (int k = from; k < to; k++) {
            final Section section = road.sections().get(k);
            derived += section.slope().stated().isPresent() ? 0 : section.length().or(0.0);
        }
        return derived;
    }

    private OptionalDouble up(final Given<Elevation> said) {
        return said.stated().map(elevation -> OptionalDouble.of(elevation.up())).orElse(OptionalDouble.empty());
    }
}
