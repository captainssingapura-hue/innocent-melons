package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Bed parts: the kinds of part a truck's open cargo bed is broken down into, by what each does in it: its deck, that
 * the load stands on; what is round the edge of that; its headboard; and the panels that stand round it and lift out.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code BedParts.md}.
 */
public record BedParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("bed parts", new BedPart(), List.of(
                new BedSill(), new SillStrip(), new BedCrossmember(), new BedSideRail(), new BedEndRail(),
                new FloorSheet(), new BedGusset(), new BedFoot(), new StakePocket(), new RubRail(),
                new HeadboardPost(), new HeadboardSheet(), new HeadboardTop(), new PanelPost(), new PanelSlat()),
                Meanings.INSTANCE.beside(BedParts.class));
    }

    /** The root. */
    public record BedPart() implements L0 {
    }

    // What the load stands on, and what that lies on
    public record Deck() implements L1<BedPart> { public BedPart parent() { return new BedPart(); } }
    public record BedSill() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }
    public record SillStrip() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }
    public record BedCrossmember() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }
    public record BedSideRail() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }
    public record BedEndRail() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }
    public record FloorSheet() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }
    public record BedGusset() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }
    public record BedFoot() implements Leaf<Deck> { public Deck parent() { return new Deck(); } }

    // What is round its edge, outside
    public record DeckEdge() implements L1<BedPart> { public BedPart parent() { return new BedPart(); } }
    public record StakePocket() implements Leaf<DeckEdge> { public DeckEdge parent() { return new DeckEdge(); } }
    public record RubRail() implements Leaf<DeckEdge> { public DeckEdge parent() { return new DeckEdge(); } }

    // What keeps the load off the cab
    public record Headboard() implements L1<BedPart> { public BedPart parent() { return new BedPart(); } }
    public record HeadboardPost() implements Leaf<Headboard> { public Headboard parent() { return new Headboard(); } }
    public record HeadboardSheet() implements Leaf<Headboard> { public Headboard parent() { return new Headboard(); } }
    public record HeadboardTop() implements Leaf<Headboard> { public Headboard parent() { return new Headboard(); } }

    // What keeps it in at the sides and behind, and lifts out
    public record LiftOutPanels() implements L1<BedPart> { public BedPart parent() { return new BedPart(); } }
    public record PanelPost() implements Leaf<LiftOutPanels> {
        public LiftOutPanels parent() { return new LiftOutPanels(); }
    }
    public record PanelSlat() implements Leaf<LiftOutPanels> {
        public LiftOutPanels parent() { return new LiftOutPanels(); }
    }
}
