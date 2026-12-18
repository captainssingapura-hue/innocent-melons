package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Makes one place of any two where streets meet that no street has a length to speak of between, once each is cut for
 * its corners to have room.
 *
 * @param layout the streets
 * @param least  how long a street between two junctions is at least
 */
record Merged(Layout layout, double least) implements Scalar {

    /** {@code places}, any two made one that a street has no length to speak of between. */
    List<Meets.Place> places(final List<Meets.Place> places) {
        final List<Meets.Place> all = new ArrayList<>(places);
        boolean merged = true;
        while (merged) {
            merged = false;
            final List<Map<String, List<double[]>>> cuts = all.stream().map(place -> {
                final Map<String, List<double[]>> cut = new TreeMap<>();
                new Mouthed("", place, layout).gone(cut);
                return cut;
            }).toList();
            for (int a = 0; a < all.size() && !merged; a++) {
                for (int b = a + 1; b < all.size() && !merged; b++) {
                    if (meet(cuts.get(a), cuts.get(b))) {
                        all.set(a, all.get(a).with(all.remove(b)));
                        merged = true;
                    }
                }
            }
        }
        return all;
    }

    /** Whether any street is cut by the one so near where it is by the other that nothing is left between. */
    private boolean meet(final Map<String, List<double[]>> one, final Map<String, List<double[]>> other) {
        return one.entrySet().stream().filter(cut -> other.containsKey(cut.getKey())).anyMatch(cut -> {
            final double[] a = cut.getValue().getFirst();
            final double[] b = other.get(cut.getKey()).getFirst();
            return Math.max(a[0], b[0]) - Math.min(a[1], b[1]) < least;
        });
    }
}
