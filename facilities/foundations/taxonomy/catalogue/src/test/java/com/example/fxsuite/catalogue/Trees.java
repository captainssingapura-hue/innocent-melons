package com.example.fxsuite.catalogue;

import com.example.fxsuite.taxonomy.Design;
import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;
import java.util.Map;

/** A small tree to catalogue things of: seats, of two kinds; two designs of the one; and one of a kind outside it. */
record Trees() {

    Taxonomy seats() {
        return new Taxonomy("seats", new Seat(), List.of(new Chair(), new Swing()), Map.of("Seat", "Sat on.",
                "Chair", "It stands.", "Swing", "It hangs."));
    }

    record Seat() implements L0 {
    }

    record Chair() implements Leaf<Seat> { public Seat parent() { return new Seat(); } }
    record Swing() implements Leaf<Seat> { public Seat parent() { return new Seat(); } }
    /** Of the same root, and not in the tree. */
    record Hammock() implements Leaf<Seat> { public Seat parent() { return new Seat(); } }

    record Stool() implements Design<Chair> { public Chair kind() { return new Chair(); } }
    record Armchair() implements Design<Chair> { public Chair kind() { return new Chair(); } }
}
