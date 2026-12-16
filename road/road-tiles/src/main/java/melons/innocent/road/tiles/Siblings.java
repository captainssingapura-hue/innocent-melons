package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Roads that leave one road at much the same place, or join it there: they lie over one another where they do, as the
 * lanes of the one road, and only part, or come together, further off.
 *
 * @param ends each end of a road that is at another, by the road
 */
record Siblings(Map<String, List<End>> ends) implements Scalar {

    /** How far apart along the one road two leave it at most; and how far on from there they may still be together. */
    private static final double NEAR = 20_000;
    private static final double TOGETHER = 30_000;

    /**
     * An end of a road at another.
     *
     * @param at    the other road
     * @param along how far along that
     * @param from  how far along the road itself the end is
     */
    record End(String at, double along, double from) implements Scalar {
    }

    Siblings(final Layout layout) {
        this(new HashMap<>());
        for (final Fork fork : layout.network().forks()) {
            final Road branch = layout.network().at(fork.name(), Fork.GATE).orElseThrow();
            ends.computeIfAbsent(branch.name(), road -> new ArrayList<>()).add(new End(fork.road(), fork.at(),
                    branch.start().equals(fork.gate()) ? 0 : layout.lines().get(branch.name()).road().length()));
        }
    }

    /** Whether {@code one} and {@code other} are near where both leave a road, or join it, so far along each. */
    boolean at(final String one, final double s, final String other, final double t) {
        return ends.getOrDefault(one, List.of()).stream().filter(end -> Math.abs(end.from() - s) < TOGETHER)
                .anyMatch(end -> ends.getOrDefault(other, List.of()).stream().anyMatch(beside -> beside.at()
                        .equals(end.at()) && Math.abs(beside.along() - end.along()) < NEAR
                        && Math.abs(beside.from() - t) < TOGETHER));
    }
}
