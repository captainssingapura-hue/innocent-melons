package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.FunctionalObject;
import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.List;

/**
 * How an attribute is derived: stages that find what it is derived from, always as many, and then what it comes to.
 * It holds nothing but its settings, and two that are equal derive alike.
 */
public interface Derivation extends FunctionalObject {

    /** What it is called, for whoever asks why a value is as it is. */
    String name();

    /** Its stages, in order. */
    List<Stage> stages();

    /**
     * The value, all its stages having been told {@code told}. It is not said whose value it is, so that it is the
     * same for all for whom the same is told; what it needs of an identity is an attribute, and asked for as any is.
     * What cannot be derived from is refused, by an {@link IllegalArgumentException} that says why.
     */
    ValueObject computed(Told told);
}
