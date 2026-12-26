package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * How high a tenancy's floors are, in its own frame, lowest first: the first is the floor it is let on, which is the
 * building's; each above it is the top of a floor the tenancy builds itself.
 */
public record Levels(List<Double> tops) implements Scalar {

    public Levels {
        tops = List.copyOf(tops);
        if (tops.isEmpty()) {
            throw new IllegalArgumentException("a tenancy has a floor at least");
        }
        for (int level = 1; level < tops.size(); level++) {
            if (!(tops.get(level) > tops.get(level - 1))) {
                throw new IllegalArgumentException("each floor higher than the one under it: " + tops);
            }
        }
    }
}
