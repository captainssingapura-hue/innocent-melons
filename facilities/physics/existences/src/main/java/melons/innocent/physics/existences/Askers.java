package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/** Who asks things of things: the engines, and what makes pictures, each of which says the aspects it needs. */
public record Askers() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("askers", new Asker(), List.of(new CoarseCollision(), new FineCollision(),
                new MeshGenerator(), new SurfaceMoves()), Meanings.INSTANCE.beside(Askers.class));
    }

    /** The root: whatever asks something of a thing. */
    public record Asker() implements L0 {
    }

    public record Colliding() implements L1<Asker> { public Asker parent() { return new Asker(); } }
    public record CoarseCollision() implements Leaf<Colliding> { public Colliding parent() { return new Colliding(); } }
    public record FineCollision() implements Leaf<Colliding> { public Colliding parent() { return new Colliding(); } }

    public record Picturing() implements L1<Asker> { public Asker parent() { return new Asker(); } }
    public record MeshGenerator() implements Leaf<Picturing> { public Picturing parent() { return new Picturing(); } }

    public record Going() implements L1<Asker> { public Asker parent() { return new Asker(); } }
    public record SurfaceMoves() implements Leaf<Going> { public Going parent() { return new Going(); } }
}
