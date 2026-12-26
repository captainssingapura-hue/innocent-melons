package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Mount parts: the kinds of part a cab or a body is held to a truck's frame by, over what the frame itself has for it.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code MountParts.md}.
 */
public record MountParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("mount parts", new MountPart(), List.of(
                new MountFoot(), new MountRubber(), new MountBolt(), new SpringSeat()),
                Meanings.INSTANCE.beside(MountParts.class));
    }

    /** The root. */
    public record MountPart() implements L0 {
    }

    // By rubber, a bolt through it
    public record RubberMounting() implements L1<MountPart> { public MountPart parent() { return new MountPart(); } }
    public record MountFoot() implements Leaf<RubberMounting> {
        public RubberMounting parent() { return new RubberMounting(); }
    }
    public record MountRubber() implements Leaf<RubberMounting> {
        public RubberMounting parent() { return new RubberMounting(); }
    }
    public record MountBolt() implements Leaf<RubberMounting> {
        public RubberMounting parent() { return new RubberMounting(); }
    }

    // By a spring, but for that and its damper, which an axle has too
    public record SpringMounting() implements L1<MountPart> { public MountPart parent() { return new MountPart(); } }
    public record SpringSeat() implements Leaf<SpringMounting> {
        public SpringMounting parent() { return new SpringMounting(); }
    }
}
