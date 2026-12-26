package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Bumper parts: the kinds of part a truck's front bumper is broken down into: what is seen of it, and what it is held
 * to the frame by. The lamps in it are lamps, wherever they are.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code BumperParts.md}.
 */
public record BumperParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("bumper parts", new BumperPart(), List.of(
                new BumperSkin(), new BumperBezel(), new BumperScreen(), new BumperBracket(), new BumperStay()),
                Meanings.INSTANCE.beside(BumperParts.class));
    }

    /** The root: a part of a bumper. */
    public record BumperPart() implements L0 {
    }

    // What is seen of it
    public record Facing() implements L1<BumperPart> { public BumperPart parent() { return new BumperPart(); } }
    public record BumperSkin() implements Leaf<Facing> { public Facing parent() { return new Facing(); } }
    public record BumperBezel() implements Leaf<Facing> { public Facing parent() { return new Facing(); } }
    public record BumperScreen() implements Leaf<Facing> { public Facing parent() { return new Facing(); } }

    // What it is held by
    public record Holding() implements L1<BumperPart> { public BumperPart parent() { return new BumperPart(); } }
    public record BumperBracket() implements Leaf<Holding> { public Holding parent() { return new Holding(); } }
    public record BumperStay() implements Leaf<Holding> { public Holding parent() { return new Holding(); } }
}
