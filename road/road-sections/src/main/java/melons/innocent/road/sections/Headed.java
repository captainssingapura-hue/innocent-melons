package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;

import java.util.List;
import java.util.stream.IntStream;

/**
 * A line told by the places along it, one after another, each of which is to say which way the line heads there: as it
 * goes from the place before it to the one after.
 *
 * @param line the places, their headings not said yet
 */
record Headed(List<Pose> line) {

    /** How near two places are to be one, in centimetres, and tell of no way. */
    private static final double HAIR = 1e-2;

    List<Pose> poses() {
        return IntStream.range(0, line.size()).mapToObj(k -> new Pose(line.get(k).x(), line.get(k).z(), line.get(k)
                .up(), heading(k))).toList();
    }

    private double heading(final int k) {
        int from = Math.max(0, k - 1);
        int to = Math.min(line.size() - 1, k + 1);
        while (near(line.get(from), line.get(to)) && (from > 0 || to < line.size() - 1)) {
            from = Math.max(0, from - 1);
            to = Math.min(line.size() - 1, to + 1);
        }
        return StrictMath.toDegrees(StrictMath.atan2(line.get(to).x() - line.get(from).x(), line.get(to).z() - line.get(
                from).z()));
    }

    private boolean near(final Pose one, final Pose other) {
        return Math.abs(one.x() - other.x()) < HAIR && Math.abs(one.z() - other.z()) < HAIR;
    }
}
