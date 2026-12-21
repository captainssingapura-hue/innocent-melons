package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.Step;

import java.util.ArrayList;
import java.util.List;

/**
 * How something changes along a road, a part of the road at a time: what it does between two places of it, told from
 * the first.
 *
 * @param steps how it changes all along
 * @param first what it is where the road begins
 */
record Slice(List<Step> steps, double first) {

    private static final double NOTHING = 1e-9;

    List<Step> between(final double from, final double to) {
        final List<Step> part = new ArrayList<>();
        double gone = 0;
        double was = first;
        for (final Step step : steps) {
            final double next = gone + step.length();
            final double end = Math.min(next, to);
            if (end - Math.max(gone, from) > NOTHING) {
                part.add(new Step(end - Math.max(gone, from), was + (step.to() - was) * (end - gone) / step.length()));
            }
            gone = next;
            was = step.to();
        }
        if (part.isEmpty()) {
            throw new IllegalArgumentException("nothing is said from " + from + " to " + to);
        }
        return part;
    }
}
