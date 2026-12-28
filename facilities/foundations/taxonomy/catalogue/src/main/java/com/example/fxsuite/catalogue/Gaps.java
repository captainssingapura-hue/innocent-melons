package com.example.fxsuite.catalogue;

import com.example.fxsuite.taxonomy.Branch;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * What the things of a catalogue give and what they do not, laid out to be read: under each kind, each thing of it on a
 * line with a mark under whatever it gives, and after them the kinds there is nothing of. Read from the catalogue each
 * time, so it is never out of date.
 *
 * @param catalogue the catalogue
 * @param from      which kinds are gone through, in order
 */
public record Gaps(Catalogue catalogue, List<From> from) {

    private static final int WIDE = 11;

    /** Those kinds of {@code tree} that are under {@code branch}: all of them, where it is the root. */
    public record From(Taxonomy tree, Branch branch) {

        List<Leaf<?>> kinds() {
            return tree.under(branch);
        }
    }

    public Gaps {
        from = List.copyOf(from);
    }

    /** The kinds gone through that there is nothing of. */
    public List<Leaf<?>> empty() {
        return from.stream().<Leaf<?>>flatMap(one -> one.kinds().stream())
                .filter(kind -> catalogue.under(kind).isEmpty()).toList();
    }

    /** The whole of it, line by line. */
    public List<String> lines() {
        final int names = Stream.concat(catalogue.entries().stream(), catalogue.usual().stream())
                .mapToInt(entry -> entry.name().length()).max().orElse(0) + 4;
        final StringBuilder heading = new StringBuilder(" ".repeat(names));
        for (final Gives gives : Gives.values()) {
            heading.append(padded(gives.name().toLowerCase(Locale.ROOT), WIDE));
        }
        final List<String> lines = new ArrayList<>(List.of(heading.toString().stripTrailing()));
        for (final From one : from) {
            for (final Leaf<?> kind : one.kinds()) {
                final List<Entry> things = Stream.concat(catalogue.usual(kind).stream(), catalogue.under(kind).stream())
                        .toList();
                if (!things.isEmpty()) {
                    lines.add(kind.name());
                    things.forEach(entry -> lines.add(line(entry, names)));
                }
            }
        }
        if (!empty().isEmpty()) {
            lines.add("nothing yet: " + String.join(", ", empty().stream().map(Leaf::name).toList()));
        }
        return lines;
    }

    /** Which of {@code entry} it gives, marked under their headings, its name before them. */
    private String line(final Entry entry, final int names) {
        final StringBuilder line = new StringBuilder(padded("  " + entry.name(), names));
        for (final Gives gives : Gives.values()) {
            line.append(padded(entry.gives().containsKey(gives) ? "yes" : "-", WIDE));
        }
        return line.toString().stripTrailing();
    }

    private String padded(final String text, final int wide) {
        return text + " ".repeat(Math.max(1, wide - text.length()));
    }
}
