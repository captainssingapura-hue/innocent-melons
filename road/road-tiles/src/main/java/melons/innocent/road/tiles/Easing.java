package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Where a road leaves or joins another on its right, that one gains or loses its lanes on its left, where its own line
 * is not, with no road there to take them on: so its left edge, which would step in or out by a lane, goes over a
 * length of road instead, as wide as it is at its widest at the fork.
 *
 * @param steps each such fork's, by the road it is on
 */
record Easing(Map<String, List<Step>> steps) implements Scalar {

    /** How long the edge takes, in centimetres: about as long as the two roads take to part. */
    private static final double LONG = 8_000;

    /**
     * An edge that steps.
     *
     * @param at   how far along the road
     * @param wide how much wider the road is on the one side of it than on the other
     * @param on   whether it is made wider past it, and not before it
     */
    record Step(double at, double wide, boolean on) implements Scalar {

        /** How much wider the road is made {@code s} along it. */
        double wider(final double s) {
            final double off = on ? s - at : at - s;
            return off < 0 || off > LONG ? 0 : wide * (1 - off / LONG);
        }
    }

    Easing(final Layout layout) {
        this(new HashMap<>());
        for (final Fork fork : layout.network().forks()) {
            if (fork.side() == Side.RIGHT) {
                final Worked road = layout.lines().get(fork.road()).road();
                final double before = road.edge(Side.LEFT, Math.max(0, fork.at() - Roads.STEP));
                final double after = road.edge(Side.LEFT, Math.min(road.length(), fork.at() + Roads.STEP));
                steps.computeIfAbsent(fork.road(), name -> new ArrayList<>()).add(new Step(fork.at(), Math.abs(before
                        - after), before > after));
            }
        }
    }

    /** How much wider {@code road} is made on its left {@code s} along it. */
    double wider(final String road, final double s) {
        return steps.getOrDefault(road, List.of()).stream().mapToDouble(step -> step.wider(s)).max().orElse(0);
    }
}
