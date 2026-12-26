package melons.innocent.core.aspects;

import com.example.fxsuite.taxonomy.Leaf;
import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.HashMap;
import java.util.Map;

/**
 * What the answer to each aspect is an instance of: said by whoever defines the aspect, beside the engine that asks
 * for it. It grows by {@link #and}; nothing that is in it changes.
 */
public record Contracts(Map<Leaf<?>, Class<? extends ValueObject>> answers) {

    public Contracts {
        answers = Map.copyOf(answers);
    }

    /** None yet. */
    public Contracts() {
        this(Map.of());
    }

    /** These, and that {@code aspect} is answered by a {@code value}. */
    public Contracts and(final Leaf<?> aspect, final Class<? extends ValueObject> value) {
        final Map<Leaf<?>, Class<? extends ValueObject>> all = new HashMap<>(answers);
        all.put(aspect, value);
        return new Contracts(all);
    }
}
