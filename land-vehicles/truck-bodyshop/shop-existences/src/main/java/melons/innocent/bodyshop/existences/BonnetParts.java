package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Bonnet parts: the kinds of part a truck's tipping bonnet is broken down into, by what each does in it: what is
 * moulded, what the air goes in through, what it tips on ahead, and what it rests on behind.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code BonnetParts.md}.
 */
public record BonnetParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("bonnet parts", new BonnetPart(), List.of(
                new BonnetShell(), new BonnetWing(), new GrilleSurround(),
                new Grille(), new GrilleScreen(),
                new BonnetHingeBracket(), new BonnetHingeArm(),
                new BonnetRest(), new BonnetRestRubber()),
                Meanings.INSTANCE.beside(BonnetParts.class));
    }

    /** The root: a part of a bonnet. */
    public record BonnetPart() implements L0 {
    }

    // What is moulded, and bonded together
    public record Moulded() implements L1<BonnetPart> { public BonnetPart parent() { return new BonnetPart(); } }
    public record BonnetShell() implements Leaf<Moulded> { public Moulded parent() { return new Moulded(); } }
    public record BonnetWing() implements Leaf<Moulded> { public Moulded parent() { return new Moulded(); } }
    public record GrilleSurround() implements Leaf<Moulded> { public Moulded parent() { return new Moulded(); } }

    // What the air goes in through
    public record Breathing() implements L1<BonnetPart> { public BonnetPart parent() { return new BonnetPart(); } }
    public record Grille() implements Leaf<Breathing> { public Breathing parent() { return new Breathing(); } }
    public record GrilleScreen() implements Leaf<Breathing> { public Breathing parent() { return new Breathing(); } }

    // What it tips on
    public record Hinging() implements L1<BonnetPart> { public BonnetPart parent() { return new BonnetPart(); } }
    public record BonnetHingeBracket() implements Leaf<Hinging> { public Hinging parent() { return new Hinging(); } }
    public record BonnetHingeArm() implements Leaf<Hinging> { public Hinging parent() { return new Hinging(); } }

    // What it rests on, shut
    public record Resting() implements L1<BonnetPart> { public BonnetPart parent() { return new BonnetPart(); } }
    public record BonnetRest() implements Leaf<Resting> { public Resting parent() { return new Resting(); } }
    public record BonnetRestRubber() implements Leaf<Resting> { public Resting parent() { return new Resting(); } }
}
