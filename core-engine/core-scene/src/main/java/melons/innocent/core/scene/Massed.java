package melons.innocent.core.scene;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A thing's own shape, in its own frame, as the solids it is: each with the room it takes and a form that is asked how
 * far off its surface is. Blocks are the plainest of them; a thing whose top is not level, or whose side is not square,
 * says its solids otherwise and is gone about all the same.
 */
public interface Massed extends Scalar {

    /** Its solids, each a part with no parts of its own. */
    List<Umbrella> solids();
}
