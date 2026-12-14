package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Sub-engines: the kinds of small engine that move a thing, told apart by what each needs to be told of what is
 * round it. One that flies asks only whether there is room; one that walks asks what is under its feet. An
 * engine's kind is one half of what decides what a sub-world ({@link SubWorlds}) feeds it; what is fed is bound
 * to a pair of leaves, one of each tree.
 *
 * <p>Every kind is a branch with its {@link Generic} leaf, and the root has one, so a pair said of a kind in
 * general serves every finer kind under it until one is said of that.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code SubEngines.md}.
 */
public record SubEngines() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("sub-engines", new SubEngine(), List.of(new GenericSubEngine(), new GenericFlying(),
                new GenericFalling(),
                new Jetpack(), new GenericWalking()), Meanings.INSTANCE.beside(SubEngines.class));
    }

    /** The root: a kind of small engine that moves a thing. */
    public record SubEngine() implements L0 {
    }

    public record GenericSubEngine() implements Leaf<SubEngine>, Generic {
        public SubEngine parent() { return new SubEngine(); }
    }

    // Airborne: borne by nothing it stands on

    public record Airborne() implements L1<SubEngine> { public SubEngine parent() { return new SubEngine(); } }
    public record Flying() implements L2<Airborne> { public Airborne parent() { return new Airborne(); } }
    public record GenericFlying() implements Leaf<Flying>, Generic {
        public Flying parent() { return new Flying(); }
    }
    public record Jetpack() implements Leaf<Flying> { public Flying parent() { return new Flying(); } }
    public record Falling() implements L2<Airborne> { public Airborne parent() { return new Airborne(); } }
    public record GenericFalling() implements Leaf<Falling>, Generic {
        public Falling parent() { return new Falling(); }
    }

    // Borne: borne by what it stands on

    public record Borne() implements L1<SubEngine> { public SubEngine parent() { return new SubEngine(); } }
    public record Walking() implements L2<Borne> { public Borne parent() { return new Borne(); } }
    public record GenericWalking() implements Leaf<Walking>, Generic {
        public Walking parent() { return new Walking(); }
    }
}
