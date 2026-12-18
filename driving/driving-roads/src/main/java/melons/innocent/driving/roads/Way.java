package melons.innocent.driving.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Passage;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A way over the roads, from one onto the next: each gone along from where it is come onto to where the next leaves it,
 * or to its own end, where it joins the next.
 *
 * @param layout the roads
 */
public record Way(Layout layout) implements Scalar {

    /** One that turns by less goes straight on: the sine of it. */
    private static final double STRAIGHT = 0.5;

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
            final Optional<Passage> through = through(road, next);
            if (through.isPresent()) {
                legs.addAll(List.of(new Guide.Leg(road, at, end), new Guide.Leg(through.get())));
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

    /**
     * The way from {@code road} to {@code next} through the junction between them, if there is one there: from the
     * outermost lane of those on the side it turns to, and to the outermost on that side.
     */
    private Optional<Passage> through(final String road, final String next) {
        final Network network = layout.network();
        return network.road(road).map(Road::finish).filter(End.Gate.class::isInstance).map(End.Gate.class::cast)
                .flatMap(gate -> network.junction(gate.piece())).stream().flatMap(junction -> new Area(layout, junction)
                        .passages().stream()).filter(passage -> passage.from().road().equals(road) && passage.to()
                                .road().equals(next)).max(Comparator.comparingDouble(this::outermost));
    }

    /** How far out its lanes are on the side it turns to; on the right, if it goes straight on. */
    private double outermost(final Passage passage) {
        final double turned = passage.from().way().x() * passage.to().way().z() - passage.from().way().z() * passage
                .to().way().x();
        final double side = turned < -STRAIGHT ? -1 : 1;
        // going in, what is on the right is on the left of one who looks out
        return side * (passage.onto().across() - passage.lane().across());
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
