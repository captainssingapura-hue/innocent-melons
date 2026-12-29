package melons.innocent.core.collision;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

/**
 * As few of many touches as hold a body as well as all of them: of those before one plane only the outermost, since a
 * body does not bend, and the one that is furthest in.
 *
 * @param stands how the body stands
 */
record Fewest(Frame stands) {

    /** How alike the ways out are of what is one plane, and how far apart, in centimetres. */
    private static final double ALIKE = 0.9998;
    private static final double LEVEL = 0.5;
    /** As many as are all kept. */
    private static final int FEW = 4;

    List<Touch> of(final List<Touch> all) {
        final List<Touch> left = new ArrayList<>(all);
        final List<Touch> kept = new ArrayList<>();
        while (!left.isEmpty()) {
            final Touch first = left.getFirst();
            final List<Touch> plane = left.stream().filter(one -> one.out().dot(first.out()) > ALIKE && Math.abs(one
                    .plane() - first.plane()) < LEVEL).toList();
            // two far out along nearly one way may differ so much and more, and then the first is alone
            left.removeAll(plane);
            left.remove(first);
            kept.addAll(plane.size() <= FEW ? plane.isEmpty() ? List.of(first) : plane : outermost(plane, first
                    .out()));
        }
        return List.copyOf(kept);
    }

    private Set<Touch> outermost(final List<Touch> plane, final Spot out) {
        final Spot aside = out.cross(Math.abs(out.up()) < 0.7 ? new Spot(0, 1, 0) : new Spot(1, 0, 0)).unit();
        final Spot along = out.cross(aside);
        final Set<Touch> kept = new LinkedHashSet<>();
        for (final double one : new double[] {-1, 1}) {
            for (final double other : new double[] {-1, 1}) {
                kept.add(most(plane, aside.times(one).plus(along.times(other))));
            }
        }
        kept.add(most(plane, out.times(-1)));
        return kept;
    }

    private Touch most(final List<Touch> plane, final Spot toward) {
        return plane.stream().max(Comparator.comparingDouble(one -> stands.outward(one.own()).dot(toward)))
                .orElseThrow();
    }
}
