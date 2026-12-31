package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Going;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Lengths of road that go on from one into another made one section, that lies where they do: however it bends, rises
 * and leans over on the way, it is told by as few places as say the same. Part of making a specification.
 *
 * @param lengths them, the way they go: alike across, and all told along the same edge
 */
public record Joining(List<Length> lengths) implements Scalar {

    /** How much of what changes may be let go of: nothing that is anywhere to be seen. */
    private static final double BEND = 1e-10;
    private static final double SHARE = 1e-6;

    /** How near the beginning of a section counts as that, in centimetres. */
    private static final double SAME = 0.1;

    /**
     * As much of a section as is from so far along it to so far, in centimetres.
     */
    public record Length(PlainSection of, double from, double to) implements Scalar {

        private Going going() {
            return new Going(of.from(), of.line(), of.along());
        }

        private Line line() {
            return going().between(from, to);
        }

        /** The end it begins from. */
        private End begins() {
            return from < SAME ? of.from() : ((PlainWorks) new PlainSection(of.name(), of.from(), going().between(0,
                    from), of.along(), of.lanes()).works()).out();
        }
    }

    public Joining {
        lengths = List.copyOf(lengths);
        final PlainSection first = lengths.getFirst().of();
        for (final Length one : lengths) {
            final PlainSection next = one.of();
            if (next.along() != first.along() || !next.both().equals(first.both()) || lengths.size() > 1 && !(next
                    .lanes().equals(first.lanes()) && next.from().lanes().equals(first.lanes()))) {
                throw new IllegalArgumentException(next.name() + " is not as " + first.name() + " is across");
            }
        }
    }

    /** All of them as one, called {@code name}. */
    public PlainSection as(final String name) {
        final PlainSection first = lengths.getFirst().of();
        final End from = lengths.getFirst().begins();
        final End edge = first.along() == Side.LEFT ? from : from.along(from.lanes().width());
        final List<Step> bends = new ArrayList<>();
        final List<Step> slopes = new ArrayList<>();
        final List<Step> falls = new ArrayList<>();
        for (final Length one : lengths) {
            final Line line = one.line();
            bends.addAll(line.bends());
            slopes.addAll(line.slopes());
            falls.addAll(line.falls());
        }
        return new PlainSection(name, from, new Line(even(bends, edge.bend().value(), BEND), even(slopes, edge.slope()
                .percent(), SHARE), resting(falls, from.fall().percent()), lengths.getFirst().line().going()), first
                        .along(), first.lanes(), first.both());
    }

    /** {@code steps} that change evenly, where one goes on just as the one before it told as one. */
    private List<Step> even(final List<Step> steps, final double first, final double off) {
        final List<Step> fewer = new ArrayList<>();
        double before = first;
        for (final Step step : steps) {
            if (!fewer.isEmpty()) {
                final Step last = fewer.getLast();
                final double rate = (last.to() - before) / last.length() - (step.to() - last.to()) / step.length();
                if (Math.abs(rate) * Math.min(last.length(), step.length()) < off) {
                    fewer.set(fewer.size() - 1, new Step(last.length() + step.length(), step.to()));
                    continue;
                }
                before = last.to();
            }
            fewer.add(step);
        }
        return fewer;
    }

    /** {@code steps} of how it falls across, where it stays as it is told once. */
    private List<Step> resting(final List<Step> steps, final double first) {
        final List<Step> fewer = new ArrayList<>();
        double before = first;
        for (final Step step : steps) {
            if (!fewer.isEmpty()) {
                final Step last = fewer.getLast();
                if (Math.abs(last.to() - before) < SHARE && Math.abs(step.to() - last.to()) < SHARE && last.going() == 0
                        && step.going() == 0) {
                    fewer.set(fewer.size() - 1, new Step(last.length() + step.length(), step.to()));
                    continue;
                }
                before = last.to();
            }
            fewer.add(step);
        }
        return fewer;
    }
}
