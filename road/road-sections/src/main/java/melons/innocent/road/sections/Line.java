package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * How a road goes on along a section: how it bends, how it rises and how it falls across, each by itself and each in as
 * many steps as it takes. Where the one begins to change otherwise the others need not. All are told along the one
 * edge, from where the section begins; how sharply it bends, how steep it is and how it falls there is the section's
 * end to say. What is said of slopes and falls for less than its length stays as it is from there on.
 *
 * @param bends  what its bend comes to, to the right, changing evenly: one over centimetres
 * @param slopes what its slope comes to, changing evenly, in percent
 * @param falls  what its fall to the right comes to, changing gently where each change begins and ends, in percent
 */
public record Line(List<Step> bends, List<Step> slopes, List<Step> falls) implements Scalar {

    public Line {
        // what takes no way changes nothing
        bends = bends.stream().filter(step -> step.length() > 0).toList();
        slopes = slopes.stream().filter(step -> step.length() > 0).toList();
        falls = falls.stream().filter(step -> step.length() > 0).toList();
        if (bends.isEmpty()) {
            throw new IllegalArgumentException("a road goes on some way, and this goes nowhere");
        }
    }

    /** One that changes the one way from its beginning to its end. */
    public Line(final Run run) {
        this(List.of(new Step(run.length(), run.bend().value())), List.of(new Step(run.length(), run.slope()
                .percent())), List.of(new Step(run.length(), run.fall().percent())));
    }

    /** How long it is, in centimetres. */
    public double length() {
        double length = 0;
        for (final Step step : bends) {
            length += step.length();
        }
        return length;
    }
}
