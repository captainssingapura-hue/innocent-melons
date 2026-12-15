package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Composed;

import java.util.List;

/**
 * A sub-world: a thing the index takes as plain blocks and that has an inside of its own. It says what kind of
 * sub-world it is, a leaf of the physics' tree of them, and what it is made of, piece by piece. What an engine is
 * fed of it is not its own to say alone: that is bound to its kind paired with the engine's, and whatever is bound
 * there reads the sub-world as it sees fit.
 */
public interface Inner extends Composed {

    /** What kind of sub-world it is. */
    Leaf<?> kind();

    /** The boxes round its pieces, where they are: its walls, floors, columns and the like, with no openings. */
    List<Bounds> parts();
}
