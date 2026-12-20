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
