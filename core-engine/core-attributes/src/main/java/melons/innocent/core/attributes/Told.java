package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.Scalar;
import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.ArrayList;
import java.util.List;

/**
 * The values that the stages of a derivation asked for, stage by stage, each in the order it was asked for in. Whose
 * they are is not said: where it matters, a stage is told by asking for something that says so.
 */
public record Told(List<List<ValueObject>> stages) implements Scalar {

    public Told {
        stages = stages.stream().map(List::copyOf).toList();
    }

    /** Nothing, before the first stage. */
    public Told() {
        this(List.of());
    }

    /** The same, and then what one more stage asked for. */
    Told and(final List<ValueObject> next) {
        final List<List<ValueObject>> all = new ArrayList<>(stages);
        all.add(next);
        return new Told(all);
    }

    /** What the stage so numbered, the first being none, asked for: all of it. */
    public <V extends ValueObject> List<V> all(final int stage, final Class<V> as) {
        return stages.get(stage).stream().map(as::cast).toList();
    }

    /** The one thing that the stage so numbered asked for. */
    public <V extends ValueObject> V one(final int stage, final Class<V> as) {
        if (stages.get(stage).size() != 1) {
            throw new IllegalArgumentException("stage " + (stage + 1) + " was told " + stages.get(stage).size()
                    + " things, not one");
        }
        return as.cast(stages.get(stage).getFirst());
    }
}
