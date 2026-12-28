package com.example.fxsuite.catalogue;

import com.example.fxsuite.taxonomy.Design;
import com.example.fxsuite.taxonomy.Leaf;

/**
 * No design, but what is usual of a kind: what stands for it where no design of it has been made, and what a design
 * has that says nothing of its own.
 *
 * @param kind the kind
 * @param <K>  that kind
 */
public record Usual<K extends Leaf<?>>(K kind) implements Design<K> {

    @Override
    public String name() {
        return "usual-" + kind.name();
    }
}
