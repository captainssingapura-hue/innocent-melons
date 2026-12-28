package com.example.fxsuite.catalogue;

import com.example.fxsuite.taxonomy.Concrete;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What there is: every thing of the kinds the trees have, as whoever makes it says it. The trees say what kinds there
 * are, and are the engines'; this is open, and grows by an entry whenever something is made. Each owner says its
 * own, and whoever wants them all puts them together.
 *
 * @param entries the things in it, in the order they were said
 */
public record Catalogue(List<Entry> entries) {

    public Catalogue {
        entries = List.copyOf(entries);
    }

    /** Whatever there is under {@code node}: a design, a kind, or a branch of kinds. */
    public List<Entry> under(final Node node) {
        return entries.stream().filter(entry -> entry.design().lineage().contains(node)).toList();
    }

    /** What is called {@code name}, if anything is. */
    public Optional<Entry> named(final String name) {
        return entries.stream().filter(entry -> entry.name().equals(name)).findFirst();
    }

    /** What is said of the first thing made to the design {@code thing}, or of that kind; nothing, if there is none. */
    public String said(final Concrete thing) {
        return under(thing).stream().findFirst().map(Entry::said).orElse("");
    }

    /**
     * Everything wrong with it, the kinds being those of {@code trees}: two things called the same; one of which
     * nothing is said; one of a kind no tree has.
     */
    public List<String> problems(final List<Taxonomy> trees) {
        final List<String> problems = new ArrayList<>();
        final Set<String> names = new HashSet<>();
        for (final Entry entry : entries) {
            if (!names.add(entry.name())) {
                problems.add("two things called " + entry.name());
            }
            if (entry.said().isBlank()) {
                problems.add(entry.name() + ": nothing is said of it");
            }
            final Leaf<?> kind = entry.design().kind();
            if (trees.stream().noneMatch(tree -> tree.has(kind))) {
                problems.add(entry.name() + ": " + kind.title() + " is a kind in no tree");
            }
        }
        return problems;
    }
}
