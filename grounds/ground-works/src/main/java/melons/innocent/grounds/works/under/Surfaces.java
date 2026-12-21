package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Begun;
import melons.innocent.grounds.core.Strip;

import java.util.List;

/**
 * The surfaces of a groundwork: one, of whatever goes along with what it supports, and several of a tower, a floor to
 * each road that winds round it.
 */
public record Surfaces(List<Strip> each) implements Scalar, Begun {

    public Surfaces {
        each = List.copyOf(each);
        if (each.isEmpty()) {
            throw new IllegalArgumentException("a groundwork has a surface");
        }
    }

    /** The one there is. */
    public Strip only() {
        if (each.size() > 1) {
            throw new IllegalStateException("there are " + each.size() + " surfaces, and not one");
        }
        return each.getFirst();
    }

    /** Where the frame of the groundwork begins: the left corner of where the first of them does. */
    @Override
    public Spot begins() {
        return each.getFirst().left().getFirst();
    }

    Surfaces from(final Spot corner) {
        return new Surfaces(each.stream().map(one -> one.from(corner)).toList());
    }
}
