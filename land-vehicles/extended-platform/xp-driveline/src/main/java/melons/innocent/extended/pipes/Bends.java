package melons.innocent.extended.pipes;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Course;

import java.util.ArrayList;
import java.util.List;

/**
 * A line of straight runs with a round bend between each two, as a bent pipe's is: from its first corner to its last,
 * the corners between rounded off, each as far as the radius says or, where the runs are too short for that, as far as
 * they leave room.
 *
 * @param corners where the straight runs would meet
 * @param radius  how round its bends are
 */
public record Bends(List<Vec3> corners, double radius) {

    /** The most of a run one bend may take; how much of a turn is one step, in radians. */
    private static final double MOST = 0.48;
    private static final double STEP = Math.PI / 18;

    public Bends {
        corners = List.copyOf(corners);
        if (corners.size() < 2 || radius <= 0) {
            throw new IllegalArgumentException("a line runs from one place to another: " + corners);
        }
    }

    /** It, walked straight from each of its points to the next. */
    public Course course() {
        final List<Vec3> path = new ArrayList<>(List.of(corners.getFirst()));
        for (int k = 1; k + 1 < corners.size(); k++) {
            path.addAll(bend(corners.get(k - 1), corners.get(k), corners.get(k + 1)));
        }
        path.add(corners.getLast());
        return new Course(path, 1);
    }

    private List<Vec3> bend(final Vec3 before, final Vec3 at, final Vec3 after) {
        final Vec3 in = at.minus(before);
        final Vec3 on = after.minus(at);
        final Vec3 way = in.unit();
        final double turn = Math.acos(Math.clamp(way.dot(on.unit()), -1, 1));
        if (turn < 1e-6) {
            return List.of(at);
        }
        final double half = Math.tan(turn / 2);
        final double back = Math.min(radius * half, MOST * Math.min(in.length(), on.length()));
        final double round = back / half;
        final Vec3 from = at.minus(way.times(back));
        final Vec3 side = on.minus(way.times(on.dot(way))).unit();
        final int steps = Math.max(2, (int) Math.ceil(turn / STEP));
        final List<Vec3> made = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double a = turn * k / steps;
            made.add(from.plus(way.times(round * Math.sin(a))).plus(side.times(round * (1 - Math.cos(a)))));
        }
        return made;
    }
}
