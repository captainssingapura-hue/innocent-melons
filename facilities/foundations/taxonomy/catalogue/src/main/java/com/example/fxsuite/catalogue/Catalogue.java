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
import java.util.stream.Stream;

/**
 * What there is: every thing of the kinds the trees have, as whoever makes it says it. The trees say what kinds there
 * are, and are the engines'; this is open, and grows by an entry whenever something is made. Each owner says its
 * own, and whoever wants them all puts them together.
 *
 * <p>And of some kinds it says what is usual: the figures an engine goes by where a design says none of its own, and a
 * mock made to them. That is no design, and a kind there is nothing more of is still one that nothing has been made of.
 *
 * @param entries the things in it, in the order they were said
 * @param usual   what is usual of a kind, for those it is said of
 */
public record Catalogue(List<Entry> entries, List<Entry> usual) {

    public Catalogue {
        entries = List.copyOf(entries);
        usual = List.copyOf(usual);
    }

    /** One that says of no kind what is usual. */
    public Catalogue(final List<Entry> entries) {
        this(entries, List.of());
    }

    /** What is usual of {@code kind}; nothing, where that is not said. */
    public Optional<Entry> usual(final Leaf<?> kind) {
        return usual.stream().filter(entry -> entry.design().kind().equals(kind)).findFirst();
    }

    /** {@code what} of {@code entry}: its own, or its kind's where it gives none. */
    public Optional<Given<?>> given(final Entry entry, final Gives what) {
        return Optional.<Given<?>>ofNullable(entry.gives().get(what)).or(() -> usual(entry.design().kind())
                .map(one -> one.gives().get(what)));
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
     * nothing is said; one of a kind no tree has; what is usual of a kind said twice, or said as if it were a design.
     */
    public List<String> problems(final List<Taxonomy> trees) {
        final List<String> problems = new ArrayList<>();
        final Set<String> names = new HashSet<>();
        final Set<Leaf<?>> said = new HashSet<>();
        for (final Entry entry : usual) {
            final Leaf<?> kind = entry.design().kind();
            if (!said.add(kind)) {
                problems.add("what is usual of " + kind.title() + " is said twice");
            }
            if (!(entry.design() instanceof Usual<?>)) {
                problems.add(entry.name() + " is a design, and is said to be usual");
            }
        }
        for (final Entry entry : Stream.concat(entries.stream(), usual.stream()).toList()) {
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
