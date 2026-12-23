package melons.innocent.extended.pipes;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Course;

import java.util.ArrayList;
import java.util.List;

/**
 * A round pipe bent along its course, open at both ends, its wall as thick all along; as far round at each of its
 * course's points as is said there, and evenly wider or narrower between.
 *
 * @param course the line its middle follows
 * @param rounds how far out its outside is at each point of its course, as many as there are
 * @param wall   how thick its wall is
 * @param round  how many points round it is drawn in
 */
public record BentPipe(Course course, List<Double> rounds, double wall, int round) {

    public BentPipe {
        rounds = List.copyOf(rounds);
        if (rounds.size() != course.through().size() || rounds.stream().anyMatch(r -> r <= wall)) {
            throw new IllegalArgumentException("a pipe has a size at each point of its course: " + rounds);
        }
    }

    /** As far round all along. */
    public BentPipe(final Course course, final double out, final double wall, final int round) {
        this(course, course.through().stream().map(p -> out).toList(), wall, round);
    }

    /** It. */
    public Mesh mesh() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final List<Vec3> points = course.points();
        final List<Vec3> ways = course.ways();
        final List<Double> shares = course.shares();
        final List<int[]> outside = new ArrayList<>();
        final List<int[]> inside = new ArrayList<>();
        Vec3 up = square(ways.getFirst());
        for (int k = 0; k < points.size(); k++) {
            final Vec3 way = ways.get(k);
            up = up.minus(way.times(up.dot(way))).unit();
            final double out = out(shares.get(k));
            outside.add(ring(forming, points.get(k), way, up, out, 1));
            inside.add(ring(forming, points.get(k), way, up, out - wall, -1));
            if (k == 0 || k == points.size() - 1) {
                ended(forming, points.get(k), way.times(k == 0 ? -1 : 1), up, out);
            }
        }
        for (int k = 1; k < points.size(); k++) {
            between(forming, outside.get(k - 1), outside.get(k));
            between(forming, inside.get(k - 1), inside.get(k));
        }
        return forming.formed();
    }

    private double out(final double share) {
        final int k = Math.min((int) Math.floor(share), rounds.size() - 2);
        return rounds.get(k) + (rounds.get(k + 1) - rounds.get(k)) * (share - k);
    }

    /** Any way square to {@code way}. */
    private Vec3 square(final Vec3 way) {
        return way.cross(Math.abs(way.y()) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).unit();
    }

    private int[] ring(final Forming forming, final Vec3 middle, final Vec3 way, final Vec3 up, final double out,
                       final int facing) {
        final int[] made = new int[round];
        for (int k = 0; k < round; k++) {
            final Vec3 off = off(way, up, k);
            made[k] = forming.point(middle.plus(off.times(out)), off.times(facing));
        }
        return made;
    }

    private Vec3 off(final Vec3 way, final Vec3 up, final int k) {
        final double turn = 2 * Math.PI * k / round;
        return up.times(Math.cos(turn)).plus(way.cross(up).times(Math.sin(turn)));
    }

    private void between(final Forming forming, final int[] a, final int[] b) {
        for (int k = 0; k < round; k++) {
            final int next = (k + 1) % round;
            forming.faced(a[k], b[k], b[next]);
            forming.faced(a[k], b[next], a[next]);
        }
    }

    /** The end of its wall at {@code middle}, facing {@code out}. */
    private void ended(final Forming forming, final Vec3 middle, final Vec3 facing, final Vec3 up, final double out) {
        final int[] a = new int[round];
        final int[] b = new int[round];
        for (int k = 0; k < round; k++) {
            final Vec3 off = off(facing, up, k);
            a[k] = forming.point(middle.plus(off.times(out)), facing);
            b[k] = forming.point(middle.plus(off.times(out - wall)), facing);
        }
        between(forming, a, b);
    }
}
