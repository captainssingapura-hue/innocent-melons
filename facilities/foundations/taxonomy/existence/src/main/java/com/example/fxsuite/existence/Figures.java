package com.example.fxsuite.existence;

import com.example.fxsuite.taxonomy.Design;
import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Figures: bodies that move themselves, stand and walk, each seen as one: an avatar, one of a crowd. Its kinds are by
 * how each goes: on two legs or on four. A figure of either kind may be a person, a robot or a beast; which is its
 * design's to say, as is how it is made.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Figures.md}. After
 * the kinds, the designs of them that more than one module names; they are in no tree, and whoever makes one says in
 * the catalogue what it is.
 */
public final class Figures {

    private Figures() {
    }

    /** The tree, read once from its leaves. */
    public static final Taxonomy TREE = new Taxonomy("figures", new Figure(), List.of(new TwoLegged(),
            new FourLegged()), Meanings.INSTANCE.beside(Figures.class));

    /** The root. A body that moves itself. */
    public record Figure() implements L0 {
    }

    // the kinds
    public record TwoLegged() implements Leaf<Figure> { public Figure parent() { return new Figure(); } }
    public record FourLegged() implements Leaf<Figure> { public Figure parent() { return new Figure(); } }

    // designs of the two-legged one: robots, each a machine built as a person is
    public record FramedRobot() implements Design<TwoLegged> { public TwoLegged kind() { return new TwoLegged(); } }
    public record ShelledRobot() implements Design<TwoLegged> { public TwoLegged kind() { return new TwoLegged(); } }
}
