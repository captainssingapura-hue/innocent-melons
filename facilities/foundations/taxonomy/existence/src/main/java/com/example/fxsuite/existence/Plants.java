package com.example.fxsuite.existence;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Plants: what grows on the land. Its kinds are by what whoever comes to one meets; a species is a design of one of
 * them, whatever a botanist calls it.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Plants.md}.
 */
public final class Plants {

    private Plants() {
    }

    /** The tree, read once from its leaves. */
    public static final Taxonomy TREE = new Taxonomy("plants", new Plant(), List.of(new Tree(), new Shrub(),
            new GroundCover()), Meanings.INSTANCE.beside(Plants.class));

    /** The root. What grows on the land. */
    public record Plant() implements L0 {
    }

    public record Tree() implements Leaf<Plant> { public Plant parent() { return new Plant(); } }
    public record Shrub() implements Leaf<Plant> { public Plant parent() { return new Plant(); } }
    public record GroundCover() implements Leaf<Plant> { public Plant parent() { return new Plant(); } }
}
