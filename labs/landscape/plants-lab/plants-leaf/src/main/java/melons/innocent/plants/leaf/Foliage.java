package melons.innocent.plants.leaf;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * The kinds of leaf there are, by the shape of what is seen and handled: one blade or several leaflets or a needle,
 * and how a blade's edge runs. A species' leaf is a design of one of them. Listed before any leaf is made, so each
 * leaf made is typed to its kind.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Foliage.md}.
 */
public record Foliage() {

    /** The tree, read from its leaves. */
    public Taxonomy tree() {
        return new Taxonomy("foliage", new Foliar(), List.of(new Entire(), new Toothed(), new PalmatelyLobed(),
                new PinnatelyLobed(), new PinnateCompound(), new PalmateCompound(), new Needle(), new Scale()),
                Meanings.INSTANCE.beside(Foliage.class));
    }

    public record Foliar() implements L0 {
    }

    // One flat blade on a stalk.
    public record Bladed() implements L1<Foliar> { public Foliar parent() { return new Foliar(); } }
    public record Entire() implements Leaf<Bladed> { public Bladed parent() { return new Bladed(); } }
    public record Toothed() implements Leaf<Bladed> { public Bladed parent() { return new Bladed(); } }
    public record PalmatelyLobed() implements Leaf<Bladed> { public Bladed parent() { return new Bladed(); } }
    public record PinnatelyLobed() implements Leaf<Bladed> { public Bladed parent() { return new Bladed(); } }

    // Several leaflets on one stalk.
    public record Compound() implements L1<Foliar> { public Foliar parent() { return new Foliar(); } }
    public record PinnateCompound() implements Leaf<Compound> { public Compound parent() { return new Compound(); } }
    public record PalmateCompound() implements Leaf<Compound> { public Compound parent() { return new Compound(); } }

    // No blade to speak of.
    public record Narrow() implements L1<Foliar> { public Foliar parent() { return new Foliar(); } }
    public record Needle() implements Leaf<Narrow> { public Narrow parent() { return new Narrow(); } }
    public record Scale() implements Leaf<Narrow> { public Narrow parent() { return new Narrow(); } }
}
