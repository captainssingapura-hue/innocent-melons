package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A passage with a wall round it, as a port cast in a head is: its section carried from station to station, changing
 * and turning as each says, its outside facing out, its inside facing in, open at both ends.
 *
 * @param stations where it goes, at least two
 * @param round    how many points round its section is drawn in
 */
public record Duct(List<Station> stations, int round) {

    public Duct {
        stations = List.copyOf(stations);
        if (stations.size() < 2 || round < 3) {
            throw new IllegalArgumentException("a passage from somewhere to somewhere: " + stations.size());
        }
    }

    /**
     * A place it goes through.
     *
     * @param middle its middle there
     * @param across the way its section's across runs
     * @param up     the way its section's up runs, square to that; it goes on the way across turned to up points
     * @param inside its section, inside its wall
     * @param wall   how thick its wall is
     */
    public record Station(Vec3 middle, Vec3 across, Vec3 up, Section inside, double wall) {

        private Vec3 at(final double turn, final double out) {
            final double[] at = grown(out).at(turn);
            return middle.plus(across.times(at[0])).plus(up.times(at[1]));
        }

        private Vec3 facing(final double turn, final double out) {
            final double[] way = grown(out).facing(turn);
            return across.times(way[0]).plus(up.times(way[1]));
        }

        private Section grown(final double by) {
            return new Section(inside.wide() + 2 * by, inside.high() + 2 * by, inside.round());
        }

        private Vec3 way() {
            return across.cross(up).unit();
        }
    }

    /** It. */
    public Mesh mesh() {
        final Forming forming = new Forming(stations.getFirst().middle());
        for (int s = 0; s + 1 < stations.size(); s++) {
            final Station here = stations.get(s);
            final Station next = stations.get(s + 1);
            for (int k = 0; k < round; k++) {
                final double a = turn(k);
                final double b = turn(k + 1);
                wall(forming, here, next, a, b, 1);
                wall(forming, here, next, a, b, -1);
            }
        }
        end(forming, stations.getFirst(), -1);
        end(forming, stations.getLast(), 1);
        return forming.formed();
    }

    /** A strip of its outside ({@code out} 1) or of its inside (-1), from {@code a} round to {@code b}. */
    private void wall(final Forming forming, final Station here, final Station next, final double a, final double b,
                      final int out) {
        final double h = out > 0 ? here.wall() : 0;
        final double n = out > 0 ? next.wall() : 0;
        final int p = forming.point(here.at(a, h), here.facing(a, h).times(out));
        final int q = forming.point(here.at(b, h), here.facing(b, h).times(out));
        final int r = forming.point(next.at(b, n), next.facing(b, n).times(out));
        final int t = forming.point(next.at(a, n), next.facing(a, n).times(out));
        forming.faced(p, q, r);
        forming.faced(p, r, t);
    }

    /** What is between its inside and its outside at an end, facing on ({@code way} 1) or back (-1). */
    private void end(final Forming forming, final Station at, final int way) {
        final Vec3 facing = at.way().times(way);
        for (int k = 0; k < round; k++) {
            final int p = forming.point(at.at(turn(k), 0), facing);
            final int q = forming.point(at.at(turn(k), at.wall()), facing);
            final int r = forming.point(at.at(turn(k + 1), at.wall()), facing);
            final int t = forming.point(at.at(turn(k + 1), 0), facing);
            forming.faced(p, q, r);
            forming.faced(p, r, t);
        }
    }

    private double turn(final int k) {
        return 2 * Math.PI * (k % round) / round;
    }
}
