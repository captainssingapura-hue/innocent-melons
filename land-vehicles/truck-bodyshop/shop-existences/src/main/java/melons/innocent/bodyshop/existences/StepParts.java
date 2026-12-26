package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Step parts: the kinds of part that what a truck is climbed into by is broken down into: what is trodden on, and what
 * holds that to the frame.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code StepParts.md}.
 */
public record StepParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("step parts", new StepPart(), List.of(new StepTread(), new StepHanger()),
                Meanings.INSTANCE.beside(StepParts.class));
    }

    /** The root: a part of a truck's steps. */
    public record StepPart() implements L0 {
    }

    // What is trodden on
    public record Treading() implements L1<StepPart> { public StepPart parent() { return new StepPart(); } }
    public record StepTread() implements Leaf<Treading> { public Treading parent() { return new Treading(); } }

    // What that is held by
    public record Hanging() implements L1<StepPart> { public StepPart parent() { return new StepPart(); } }
    public record StepHanger() implements Leaf<Hanging> { public Hanging parent() { return new Hanging(); } }
}
