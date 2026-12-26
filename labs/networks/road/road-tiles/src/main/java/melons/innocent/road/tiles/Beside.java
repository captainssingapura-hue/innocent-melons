package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Parting;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where along each road another runs beside it as part of one carriageway, a slip road leaving or joining: there no
 * unbroken line parts the two.
 *
 * @param runs each such run, by the road it is along
 */
record Beside(Map<String, List<Run>> runs) implements Scalar {

    /**
     * A run along a road, and on which side of it the other is.
     *
     * @param branch whether it is the road that leaves or joins; or the one it does that to
     */
    record Run(double from, double to, Side side, boolean branch) implements Scalar {
    }

    Beside(final Layout layout) {
        this(new HashMap<>());
        layout.network().forks().forEach(fork -> layout.forked(fork).ifPresent(forked -> {
            final String name = forked.branch().road().name();
            final List<Parting.Beside> beside = new Parting(forked, layout.lines().get(name)).until(0);
            final double out = beside.getLast().out();
            final double length = forked.branch().length();
            final Side inner = fork.side() == Side.LEFT ? Side.RIGHT : Side.LEFT;
            added(name, forked.leaving() ? new Run(0, out, inner, true) : new Run(length - out, length, inner, true));
            added(fork.road(), new Run(Math.min(fork.at(), beside.getLast().along()), Math.max(fork.at(),
                    beside.getLast().along()), fork.side(), false));
        }));
    }

    private void added(final String road, final Run run) {
        runs.computeIfAbsent(road, name -> new ArrayList<>()).add(run);
    }

    /** The run {@code s} along {@code road} is in on {@code side} of it: none, if in none. */
    Optional<Run> at(final String road, final double s, final Side side) {
        return runs.getOrDefault(road, List.of()).stream().filter(run -> run.side() == side && s >= run.from()
                && s <= run.to()).findFirst();
    }
}
