package melons.innocent.core.faces;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A part of a thing's faces that is neither flat nor square to it: a surface in patches, all of one cover. As fine as
 * whoever made it was asked for; the same surface asked more coarsely is fewer and larger patches.
 */
public record Sheet(List<Patch> patches, Cover cover) implements Scalar {

    public Sheet {
        patches = List.copyOf(patches);
    }
}
