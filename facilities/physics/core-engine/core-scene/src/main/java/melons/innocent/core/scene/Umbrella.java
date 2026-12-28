package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;

/**
 * Anything that other things can be attached to: a building, a storey of it, a room, a train, a table with a cup on
 * it. It is asked in its own frame and answers in it, and it is the same at every level.
 *
 * <p>It is a design, shared by every thing made alike, and never changes. So it says nothing of four things, and
 * whoever uses it may not ask: how it is made, where it stands, whether it moves, and how it is drawn. Nor does it know
 * what is attached to it, which is the scene's.
 */
public interface Umbrella {

    /** The box round all of it: whatever of its own lies outside it is never found. */
    Bounds bounds();

    /** What kind of space it is to be in, a leaf of the physics' tree of them; nothing, where it is none. */
    Optional<Leaf<?>> space();

    /**
     * Its shape, where it is solid; nothing, where it is a space, or is solid only in its parts. One that has both a
     * shape and parts is the same solid either way, and its parts are there to be attached to and not to be asked.
     */
    Optional<Form> form();

    /**
     * The same object as it is in {@code state}, which is one of its own: a door, its leaf swung so far. It has the
     * same parts by the same names and is within the same {@link #bounds}, whatever its state, since it is first looked
     * for by those. One that has no states is as it is.
     */
    default Umbrella as(final State state) {
        return this;
    }

    /** Its own parts that may reach into {@code where}, in order of name: too many perhaps, and never one too few. */
    List<String> parts(Bounds where);

    /** Its own part called {@code name}, and how that lies in it. */
    Fitted part(String name);

    /**
     * What it is made of at {@code spot} of its surface, in its own frame: a leaf of the tree of materials, and the one
     * it is drawn with there. Nothing, where it does not say, and then what it is a part of may.
     */
    default Optional<Node> madeOf(final Spot spot) {
        return Optional.empty();
    }

    /**
     * A part of an umbrella object, which is one itself.
     *
     * @param stands   how the part's frame lies in what it is a part of
     * @param umbrella the part
     */
    record Fitted(Frame stands, Umbrella umbrella) {

        /** The upright box round the part, in the frame of what it is a part of. */
        public Bounds round() {
            return stands.outward(umbrella.bounds());
        }
    }
}
