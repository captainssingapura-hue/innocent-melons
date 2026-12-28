package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.motion.Spot;

import java.util.Optional;

/** What something is made of at a spot of its surface: the one question, asked and answered in its own frame. */
@FunctionalInterface
public interface Stuff {

    /** The material there, a leaf of the tree of them; nothing, where it does not say. */
    Optional<Node> at(Spot spot);
}
