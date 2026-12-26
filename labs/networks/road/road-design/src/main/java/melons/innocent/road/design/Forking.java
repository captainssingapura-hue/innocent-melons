package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Where roads fork: how far along each of the two they run together or are no more than just apart, so that neither can
 * be said to pass over the other there, as it may somewhere else.
 *
 * @param forks each fork's, by the names of its two roads, the one that leaves or joins first
 */
public record Forking(Map<String, List<Near>> forks) implements Scalar {

    /** How far on from where their edges part two roads are still just apart, in centimetres. */
    private static final double APART = 4_000;

    /** A fork: from where to where along the road that leaves or joins, and along the other. */
    public record Near(double from, double to, double start, double end) implements Scalar {

        /** Whether both are at it, so far along each. */
        public boolean at(final double branch, final double road) {
            return branch >= from && branch <= to && road >= start && road <= end;
        }
    }

    /** {@code layout}'s forks, two roads run together till their edges are {@code nose} apart. */
    public Forking(final Layout layout, final double nose) {
        this(new HashMap<>());
        layout.network().forks().stream().map(fork -> layout.forked(fork).orElseThrow()).forEach(forked -> {
            final String branch = forked.branch().road().name();
            final double length = forked.branch().length();
            final Parting.Beside last = new Parting(forked, layout.lines().get(branch)).until(nose).getLast();
            final double on = last.out() + APART;
            forks.computeIfAbsent(branch + "/" + forked.fork().road(), name -> new ArrayList<>()).add(new Near(
                    forked.leaving() ? 0 : length - on, forked.leaving() ? on : length,
                    Math.min(forked.fork().at(), last.along()) - APART, Math.max(forked.fork().at(), last.along())
                            + APART));
        });
    }

    /** Whether {@code one} and {@code other} are at a fork of theirs, so far along each. */
    public boolean at(final String one, final double s, final String other, final double t) {
        return forks.getOrDefault(one + "/" + other, List.of()).stream().anyMatch(near -> near.at(s, t))
                || forks.getOrDefault(other + "/" + one, List.of()).stream().anyMatch(near -> near.at(t, s));
    }
}
