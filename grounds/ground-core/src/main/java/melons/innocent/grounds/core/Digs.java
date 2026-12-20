package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/** What something long digs, in short lengths one after another, so that the land looks only at those near it. */
public record Digs(List<Dug> lengths) implements Scalar {

    /** How many pieces of its bed make a length. */
    private static final int MANY = 4;

    public Digs {
        lengths = List.copyOf(lengths);
    }

    /** All that is over {@code formed}. */
    public Digs(final Formed formed) {
        this(new Digs(List.of()).made(formed.lengths()));
    }

    /** All that is over flat pieces, those at each piece of a bed together, and none over or under another. */
    public Digs of(final List<List<Flat>> pieces) {
        return new Digs(made(pieces));
    }

    /** A round void along a line told at each place of a bed, so far round that. */
    public Digs bored(final List<Spot> line, final double wide) {
        final List<Dug> made = new ArrayList<>();
        for (int k = 0; k + 1 < line.size(); k += MANY) {
            final int next = Math.min(line.size() - 1, k + MANY);
            made.add(new Bore(line.subList(k, next + 1), wide));
        }
        return new Digs(made);
    }

    private List<Dug> made(final List<List<Flat>> pieces) {
        final List<Dug> made = new ArrayList<>();
        for (int k = 0; k < pieces.size(); k += MANY) {
            made.add(new Trench(pieces.subList(k, Math.min(pieces.size(), k + MANY)).stream().flatMap(List::stream)
                    .toList()));
        }
        return made;
    }

    /** The same from {@code corner}. */
    public Digs from(final Spot corner) {
        return new Digs(lengths.stream().map(one -> one.from(corner)).toList());
    }
}
