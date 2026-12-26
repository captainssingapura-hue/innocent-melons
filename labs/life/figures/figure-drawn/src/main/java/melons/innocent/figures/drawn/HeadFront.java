package melons.innocent.figures.drawn;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalDouble;

/**
 * The front of a figure's head, as a height over the across and up of a patch of it: at each spot of a fine grid,
 * how far forward the furthest-forward of the head's own triangles reaches there, found once from the head's meshes
 * and kept; between the grid's spots, as far as its four nearest say. Where the head's outline does not reach, there
 * is no front. Forward is the way the third number grows, up the second, across the first; in centimetres.
 *
 * @param least  the grid's least across and up: its first spot
 * @param step   how far apart its spots are
 * @param across how many spots across
 * @param ahead  how far forward the head reaches at each spot, row by row up; not a number where it has no front
 */
public record HeadFront(double[] least, double step, int across, double[] ahead) {

    /** The front of the head made of {@code meshes}, from {@code from} to {@code to}, a grid {@code step} fine. */
    public HeadFront(final List<Mesh> meshes, final Vec3 from, final Vec3 to, final double step) {
        this(new double[] {from.x(), from.y()}, step, (int) Math.ceil((to.x() - from.x()) / step) + 1,
                new Heights(meshes, from, to, step).found());
    }

    /** How far forward the head reaches at {@code x} across and {@code y} up; none, where it has no front there. */
    public OptionalDouble at(final double x, final double y) {
        final double i = (x - least[0]) / step;
        final double j = (y - least[1]) / step;
        final int rows = ahead.length / across;
        if (i < 0 || j < 0 || i > across - 1 || j > rows - 1) {
            return OptionalDouble.empty();
        }
        final int i0 = Math.min(across - 2, (int) Math.floor(i));
        final int j0 = Math.min(rows - 2, (int) Math.floor(j));
        final double u = i - i0;
        final double v = j - j0;
        final double z = (ahead(i0, j0) * (1 - u) + ahead(i0 + 1, j0) * u) * (1 - v)
                + (ahead(i0, j0 + 1) * (1 - u) + ahead(i0 + 1, j0 + 1) * u) * v;
        return Double.isNaN(z) ? OptionalDouble.empty() : OptionalDouble.of(z);
    }

    /** Which way the head's front faces at {@code x} across and {@code y} up; straight ahead where unknown. */
    public Vec3 facing(final double x, final double y) {
        final double near = step;
        final OptionalDouble left = at(x - near, y);
        final OptionalDouble right = at(x + near, y);
        final OptionalDouble below = at(x, y - near);
        final OptionalDouble above = at(x, y + near);
        if (left.isEmpty() || right.isEmpty() || below.isEmpty() || above.isEmpty()) {
            return new Vec3(0, 0, 1);
        }
        final double slopeAcross = (right.getAsDouble() - left.getAsDouble()) / (2 * near);
        final double slopeUp = (above.getAsDouble() - below.getAsDouble()) / (2 * near);
        return new Vec3(-slopeAcross, -slopeUp, 1).unit();
    }

    /** The spot {@code offset} out from the head's front at {@code x} and {@code y}, along the way it faces. */
    public Vec3 out(final double x, final double y, final double offset) {
        return new Vec3(x, y, at(x, y).orElse(Double.NaN)).plus(facing(x, y).times(offset));
    }

    private double ahead(final int i, final int j) {
        return ahead[j * across + i];
    }

    /**
     * How far forward each of a grid's spots the head reaches, from its meshes: each triangle seen from ahead raises
     * the spots it covers to as far forward as it is there.
     *
     * @param meshes the head's meshes
     * @param from   the grid's least across and up
     * @param to     its most
     * @param step   how far apart its spots are
     */
    private record Heights(List<Mesh> meshes, Vec3 from, Vec3 to, double step) {

        double[] found() {
            final int across = (int) Math.ceil((to.x() - from.x()) / step) + 1;
            final int rows = (int) Math.ceil((to.y() - from.y()) / step) + 1;
            final double[] ahead = new double[across * rows];
            Arrays.fill(ahead, Double.NaN);
            for (final Mesh mesh : meshes) {
                for (int t = 0; t < mesh.triangles(); t++) {
                    raised(ahead, across, rows, mesh.corner(t, 0), mesh.corner(t, 1), mesh.corner(t, 2));
                }
            }
            return ahead;
        }

        /** {@code ahead} raised over the spots the triangle {@code a}, {@code b}, {@code c} covers seen from ahead. */
        private void raised(final double[] ahead, final int across, final int rows, final Vec3 a, final Vec3 b,
                            final Vec3 c) {
            final double area = (b.x() - a.x()) * (c.y() - a.y()) - (c.x() - a.x()) * (b.y() - a.y());
            if (Math.abs(area) < 1e-12) {
                return;
            }
            final int i0 = Math.max(0, (int) Math.ceil((Math.min(a.x(), Math.min(b.x(), c.x())) - from.x()) / step));
            final int i1 = Math.min(across - 1, (int) Math.floor((Math.max(a.x(), Math.max(b.x(), c.x())) - from.x())
                    / step));
            final int j0 = Math.max(0, (int) Math.ceil((Math.min(a.y(), Math.min(b.y(), c.y())) - from.y()) / step));
            final int j1 = Math.min(rows - 1, (int) Math.floor((Math.max(a.y(), Math.max(b.y(), c.y())) - from.y())
                    / step));
            for (int j = j0; j <= j1; j++) {
                for (int i = i0; i <= i1; i++) {
                    final double x = from.x() + i * step;
                    final double y = from.y() + j * step;
                    final double wb = ((x - a.x()) * (c.y() - a.y()) - (c.x() - a.x()) * (y - a.y())) / area;
                    final double wc = ((b.x() - a.x()) * (y - a.y()) - (x - a.x()) * (b.y() - a.y())) / area;
                    if (wb >= -1e-9 && wc >= -1e-9 && wb + wc <= 1 + 1e-9) {
                        final double z = a.z() + wb * (b.z() - a.z()) + wc * (c.z() - a.z());
                        final int at = j * across + i;
                        ahead[at] = Double.isNaN(ahead[at]) ? z : Math.max(ahead[at], z);
                    }
                }
            }
        }
    }
}
