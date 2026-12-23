package melons.innocent.frame.spec;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.HashMap;
import java.util.Map;

/**
 * How thick the steel of each kind of part is, in centimetres: each kind its own where one is said, and all the others
 * the same. No source gives any of them; they are chosen, and changed one kind at a time.
 *
 * @param otherwise how thick a kind is that has none of its own
 * @param own       each kind's own
 */
public record Thicknesses(double otherwise, Map<Leaf<?>, Double> own) {

    /** The thinnest and the thickest a frame is pressed or cut from. */
    public static final double THINNEST = 0.1;
    public static final double THICKEST = 1.2;

    public Thicknesses {
        own = Map.copyOf(own);
        checked(otherwise);
        own.values().forEach(this::checked);
    }

    /** Every kind {@code otherwise} thick. */
    public Thicknesses(final double otherwise) {
        this(otherwise, Map.of());
    }

    /** How thick {@code kind} is. */
    public double of(final Leaf<?> kind) {
        return own.getOrDefault(kind, otherwise);
    }

    /** The same, {@code kind} {@code thick} thick and no other changed. */
    public Thicknesses with(final Leaf<?> kind, final double thick) {
        final Map<Leaf<?>, Double> changed = new HashMap<>(own);
        changed.put(kind, thick);
        return new Thicknesses(otherwise, changed);
    }

    private void checked(final double thick) {
        if (!(thick >= THINNEST && thick <= THICKEST)) {
            throw new IllegalArgumentException("steel from " + THINNEST + " to " + THICKEST + " cm thick, not "
                    + thick);
        }
    }
}
