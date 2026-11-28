package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Sub-worlds: the kinds of thing that the world at large takes as a few plain blocks and that have an inside of
 * their own to be gone into, through or under. Seen from far a block of flats is a box; come up to, it is walls,
 * floors and openings, and what an engine is told of those is not the same for one that flies as for one that
 * walks. A sub-world's kind is one half of what decides that; the other is the kind of engine ({@link SubEngines}).
 * What is fed to an engine is bound to a pair of leaves, one of each tree, and never to either tree alone.
 *
 * <p>Every kind is a branch with its {@link Generic} leaf, and the root has one, so a pair said of a kind in
 * general serves every finer kind under it until one is said of that.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code SubWorlds.md}.
 */
public record SubWorlds() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("sub-worlds", new SubWorld(), List.of(new GenericSubWorld(), new GenericOpenGround(),
                new GenericRoad(),
                new GenericBuilding(),
                new BlockOfFlats(), new GenericElevatedRoad()), Meanings.INSTANCE.beside(SubWorlds.class));
    }

    /** The root: a kind of thing with an inside of its own. */
    public record SubWorld() implements L0 {
    }

    public record GenericSubWorld() implements Leaf<SubWorld>, Generic {
        public SubWorld parent() { return new SubWorld(); }
    }

    // Open: under the sky, with nothing round it

    public record Open() implements L1<SubWorld> { public SubWorld parent() { return new SubWorld(); } }
    public record OpenGround() implements L2<Open> { public Open parent() { return new Open(); } }
    public record GenericOpenGround() implements Leaf<OpenGround>, Generic {
        public OpenGround parent() { return new OpenGround(); }
    }

    // Way: laid to be gone along

    public record Way() implements L1<SubWorld> { public SubWorld parent() { return new SubWorld(); } }
    public record Road() implements L2<Way> { public Way parent() { return new Way(); } }
    public record GenericRoad() implements Leaf<Road>, Generic { public Road parent() { return new Road(); } }

    // Enclosing: gone into

    public record Enclosing() implements L1<SubWorld> { public SubWorld parent() { return new SubWorld(); } }
    public record Building() implements L2<Enclosing> { public Enclosing parent() { return new Enclosing(); } }
    public record GenericBuilding() implements Leaf<Building>, Generic {
        public Building parent() { return new Building(); }
    }
    public record BlockOfFlats() implements Leaf<Building> { public Building parent() { return new Building(); } }

    // Spanning: gone over and under

    public record Spanning() implements L1<SubWorld> { public SubWorld parent() { return new SubWorld(); } }
    public record ElevatedRoad() implements L2<Spanning> { public Spanning parent() { return new Spanning(); } }
    public record GenericElevatedRoad() implements Leaf<ElevatedRoad>, Generic {
        public ElevatedRoad parent() { return new ElevatedRoad(); }
    }
}
