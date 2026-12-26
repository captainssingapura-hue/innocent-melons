package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Inside parts: the kinds of part the inside of a truck's cab is broken down into: what a driver has
 * their feet on, and a sleeper's bed. Its seats, and what it is steered by, are of the kinds any vehicle's are, among
 * the vehicle's parts.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code InsideParts.md}.
 */
public record InsideParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("inside parts", new InsidePart(), List.of(
                new PedalBracket(), new Accelerator(), new BrakePedal(), new FootRest(),
                new BunkBeam(), new BunkPan(), new BunkFront(), new Mattress(), new BunkStrap(), new StrapBuckle(),
                new StrapAnchor(), new BunkNet()),
                Meanings.INSTANCE.beside(InsideParts.class));
    }

    /** The root: a part inside a cab. */
    public record InsidePart() implements L0 {
    }

    // What feet are on
    public record FootControl() implements L1<InsidePart> { public InsidePart parent() { return new InsidePart(); } }
    public record PedalBracket() implements Leaf<FootControl> {
        public FootControl parent() { return new FootControl(); }
    }
    public record Accelerator() implements Leaf<FootControl> {
        public FootControl parent() { return new FootControl(); }
    }
    public record BrakePedal() implements Leaf<FootControl> {
        public FootControl parent() { return new FootControl(); }
    }
    public record FootRest() implements Leaf<FootControl> { public FootControl parent() { return new FootControl(); } }

    // What is slept on
    public record Sleeping() implements L1<InsidePart> { public InsidePart parent() { return new InsidePart(); } }
    public record BunkBeam() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkPan() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkFront() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record Mattress() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkStrap() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record StrapBuckle() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record StrapAnchor() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkNet() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
}
