package melons.innocent.building.scene;

import melons.innocent.core.motion.Spot;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * The least solid, hollow nowhere, that some few corners are in: its faces, each a plane through corners of it that has
 * all the others behind it. What order the corners are given in does not matter, nor whether two of them are one.
 *
 * @param corners the corners, a few
 */
record Bulging(List<Spot> corners) {

    /** How far from a plane a corner may be and still be in it, in centimetres. */
    private static final double SLACK = 1e-5;
    /** How big a triangle of corners is, twice, for a plane to be told by it, in square centimetres. */
    private static final double TOLD = 1e-3;

    /**
     * Its faces, each the corners of one in order round it; fewer than four, where its corners are all in one plane.
     */
    List<List<Spot>> faces() {
        final Map<Integer, List<Spot>> faces = new HashMap<>();
        for (int one = 0; one < corners.size(); one++) {
            for (int two = one + 1; two < corners.size(); two++) {
                for (int three = two + 1; three < corners.size(); three++) {
                    face(corners.get(one), corners.get(two), corners.get(three), faces);
                }
            }
        }
        return faces.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(Map.Entry::getValue).toList();
    }

    /** Puts the face through three corners among {@code faces}, by which corners are in it, if it is one. */
    private void face(final Spot one, final Spot two, final Spot three, final Map<Integer, List<Spot>> faces) {
        final Spot square = two.minus(one).cross(three.minus(one));
        if (square.length() < TOLD) {
            return;
        }
        final Spot out = square.unit();
        final double[] over = corners.stream().mapToDouble(corner -> corner.minus(one).dot(out)).toArray();
        if (IntStream.range(0, over.length).anyMatch(k -> over[k] > SLACK)
                && IntStream.range(0, over.length).anyMatch(k -> over[k] < -SLACK)) {
            return;
        }
        final int[] in = IntStream.range(0, over.length).filter(k -> Math.abs(over[k]) <= SLACK).toArray();
        faces.computeIfAbsent(IntStream.of(in).map(k -> 1 << k).sum(), fresh -> round(
                IntStream.of(in).mapToObj(corners::get).distinct().toList(), out, two.minus(one).unit()));
    }

    /** {@code face}'s corners in order round its middle, seen from {@code out}, from the way {@code from} on. */
    private List<Spot> round(final List<Spot> face, final Spot out, final Spot from) {
        final Spot middle = face.stream().reduce(Spot::plus).orElseThrow().times(1.0 / face.size());
        final Spot aside = out.cross(from);
        return face.stream().sorted(Comparator.comparingDouble(corner -> Math.atan2(corner.minus(middle).dot(aside),
                corner.minus(middle).dot(from)))).toList();
    }
}
