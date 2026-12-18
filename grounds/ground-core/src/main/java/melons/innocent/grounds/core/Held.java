package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Set;

/**
 * What a cell holds: one thing throughout, be it a kind of ground or nothing; or more than one, in which case a finer
 * cell may be asked.
 */
public record Held(Set<Ground> all) implements Scalar {

    public Held {
        all = Set.copyOf(all);
        if (all.isEmpty()) {
            throw new IllegalArgumentException("a cell holds something, if only nothing");
        }
    }

    /** Whether it is one thing throughout. */
    public boolean throughout() {
        return all.size() == 1;
    }

    /** Whether there is any ground in it at all. */
    public boolean solid() {
        return all.stream().anyMatch(one -> one != Ground.NOTHING);
    }
}
