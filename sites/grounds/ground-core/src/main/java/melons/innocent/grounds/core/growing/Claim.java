package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Flat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The ground that a groundwork takes for its own, wherever the land turns out to be over or under it: what it digs,
 * what it banks up or builds on, and what lies under it where it goes over the land. It is the groundwork's to say, and
 * says nothing of the land nor of any other groundwork.
 *
 * @param parts the pieces of it, in order: at a spot that several are over or under, the first the ground is of counts
 */
public record Claim(List<Part> parts) implements Scalar {

    public Claim {
        parts = List.copyOf(parts);
    }

    /** No ground at all, as of what is bored under the land. */
    public Claim() {
        this(List.of());
    }

    /** It and, after all that is said already, whatever of some flat pieces {@code is} so. */
    public Claim and(final Part.Is is, final List<Flat> flats) {
        final List<Part> all = new ArrayList<>(parts);
        flats.forEach(flat -> all.add(new Part(flat, is)));
        return new Claim(all);
    }

    /** It and all that is dug, but for what is bored, which leaves the land's top as it was. */
    public Claim dug(final List<Dug> dug) {
        return and(Part.Is.DUG, dug.stream().flatMap(one -> one.flats().stream()).toList());
    }

    /**
     * It and an earthwork of a surface with a side to it, dug in where the land is higher and banked up where it is
     * lower: its surface bears what lies on it, and on its sides grows what is low.
     */
    public Claim earthwork(final List<Flat> dug, final List<Flat> cut, final List<Flat> raised,
                           final List<Flat> banked) {
        return and(Part.Is.DUG, dug).and(Part.Is.RAISED, raised).and(Part.Is.CUT, cut).and(Part.Is.BANKED, banked);
    }

    /**
     * The same, of the very pieces among {@code had} that are as its own are: what a groundwork digs and what it banks
     * up it has already, and a land with many has no room for all of it twice.
     */
    public Claim sharing(final List<Flat> had) {
        final Map<Flat, Flat> same = new HashMap<>();
        had.forEach(flat -> same.put(flat, flat));
        return new Claim(parts.stream().map(part -> new Part(same.getOrDefault(part.flat(), part.flat()), part.is()))
                .toList());
    }

    /** The same from {@code corner}. */
    public Claim from(final Spot corner) {
        return new Claim(parts.stream().map(part -> part.from(corner)).toList());
    }
}
