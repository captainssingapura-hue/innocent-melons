package com.example.fxsuite.catalogue;

import com.example.fxsuite.taxonomy.Design;
import com.example.fxsuite.taxonomy.Leaf;

import java.util.Locale;

/**
 * A design told from the others of its kind by its name and nothing else: a make of car, a species of tree. One that
 * some code has to know by itself is written as a type of its own instead.
 *
 * @param kind  the kind it is a design of
 * @param title what it is called
 * @param <K>   that kind
 */
public record Named<K extends Leaf<?>>(K kind, String title) implements Design<K> {

    @Override
    public String name() {
        return title.toLowerCase(Locale.ROOT).replace(' ', '-');
    }
}
