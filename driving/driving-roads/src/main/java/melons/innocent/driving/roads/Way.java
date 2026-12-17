package melons.innocent.driving.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A way over the roads, from one onto the next: each gone along from where it is come onto to where the next leaves it,
 * or to its own end, where it joins the next.
 *
 * @param layout the roads
 */
public record Way(Layout layout) implements Scalar {

    /** From {@code from} along the first of {@code roads}, by them all, to the last one's end. */
    public List<Guide.Leg> along(final List<String> roads, final double from) {
        final List<Guide.Leg> legs = new ArrayList<>();
        double at = from;
        for (int k = 0; k < roads.size(); k++) {
            final String road = roads.get(k);
            if (!layout.lines().containsKey(road)) {
                throw new IllegalArgumentException("no road here is called " + road + "; there are " + layout.lines()
                        .keySet());
            }
            final double end = layout.lines().get(road).road().length();
            if (k == roads.size() - 1) {
                legs.add(new Guide.Leg(road, at, end));
                return legs;
            }
            final String next = roads.get(k + 1);
            if (next.equals(road) && round(road)) {
                legs.add(new Guide.Leg(road, at, end));
                at = 0;
                continue;
            }
            final double here = at;
            final Optional<Fork> leaves = fork(road, next, true).filter(fork -> fork.at() >= here);
            final Fork turn = leaves.or(() -> fork(next, road, false)).orElseThrow(() -> new IllegalArgumentException(
                    "there is no way from " + road + ", " + Math.round(here / 100) + " m along it, onto " + next));
            legs.add(new Guide.Leg(road, at, leaves.isPresent() ? turn.at() : end));
            at = leaves.isPresent() ? 0 : turn.at();
        }
        return legs;
    }

    /** Whether {@code road} goes round, and comes back to where it begins. */
    boolean round(final String road) {
        return layout.network().road(road).filter(one -> one.finish() instanceof End.Round).isPresent();
    }

    double length(final String road) {
        return layout.lines().get(road).road().length();
    }

    /** The fork on {@code road} where {@code branch} leaves it; or where that joins it. */
    private Optional<Fork> fork(final String road, final String branch, final boolean leaving) {
        final Road other = layout.network().road(branch).orElseThrow();
        return layout.network().forks().stream().filter(fork -> fork.road().equals(road) && fork.gate().equals(leaving
                ? other.start() : other.finish())).findFirst();
    }
}
