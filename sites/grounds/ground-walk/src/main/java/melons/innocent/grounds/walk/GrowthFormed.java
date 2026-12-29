package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;

import java.util.List;

/**
 * Each sort of thing that grows as a few flat-faced meshes, each of one colour: a tree as a trunk under a crown, a
 * patch as rows, bushes or tufts over as much ground as its sort has, its middle the frame's and the ground at height
 * nothing. Low in triangles on purpose: a stand-in that says what grows here. In centimetres, with no card asked.
 */
public record GrowthFormed() {

    /** One colour's part of a sort. */
    public record Part(Mesh mesh, Vec3 tint) {
    }

    private static final double PATCH = 1_000;
    /** Grass, a little deeper than the ground it grows on, and what of it is dry. */
    private static final Vec3 GRASS = new Vec3(0.38, 0.54, 0.20);
    private static final Vec3 DRY = new Vec3(0.58, 0.66, 0.32);

    /** The parts of a sort. */
    public List<Part> of(final Growing sort) {
        return switch (sort) {
            case BROADLEAF -> List.of(trunk(350, 28), crown(new Vec3(0.20, 0.42, 0.16)));
            case PALE_BROADLEAF -> List.of(trunk(350, 28), crown(new Vec3(0.36, 0.52, 0.18)));
            case CONIFER -> List.of(trunk(220, 22), spire());
            case SHRUBS -> List.of(new Strewn(sort, 1).bushes(3, 55, 110, new Vec3(0.30, 0.42, 0.20)), new Strewn(sort,
                    2).tufts(12, 25, 55, GRASS));
            case GRASS -> List.of(new Strewn(sort, 1).tufts(44, 16, 44, GRASS), new Strewn(sort, 2).tufts(26, 12, 34,
                    DRY));
            case FLOWERS -> List.of(new Strewn(sort, 1).tufts(56, 16, 46, GRASS), new Strewn(sort, 1).heads(0, 14, 16,
                    46, new Vec3(0.92, 0.78, 0.20)), new Strewn(sort, 1).heads(14, 10, 16, 46, new Vec3(0.88, 0.86,
                            0.90)));
            case UNDERGROWTH -> List.of(new Strewn(sort, 1).ferns(9, 30, 60, new Vec3(0.24, 0.42, 0.16)), new Strewn(
                    sort, 2).bushes(2, 30, 60, new Vec3(0.20, 0.34, 0.15)));
            case CABBAGE -> List.of(rows(60, 45, 28, new Vec3(0.40, 0.60, 0.50)));
            case LETTUCE -> List.of(rows(40, 32, 18, new Vec3(0.56, 0.76, 0.28)));
            case CAULIFLOWER -> List.of(rows(70, 55, 36, new Vec3(0.52, 0.64, 0.46)));
            case TOMATO -> List.of(rows(110, 40, 150, new Vec3(0.22, 0.44, 0.18)));
            case MAIZE -> List.of(rows(75, 34, 210, new Vec3(0.42, 0.60, 0.20)));
            case POTATO -> List.of(rows(80, 60, 45, new Vec3(0.24, 0.40, 0.20)));
        };
    }

    /** A trunk of four sides, so high and so far out. */
    private Part trunk(final double high, final double out) {
        final LowPoly shaping = new LowPoly(new Vec3(0, high / 2, 0));
        final Vec3 middle = new Vec3(0, high / 2, 0);
        for (int side = 0; side < 4; side++) {
            final Vec3 one = shaping.round(side, 4, out, -60);
            final Vec3 next = shaping.round(side + 1, 4, out, -60);
            shaping.flat(middle, one, next, new Vec3(next.x(), high, next.z()), new Vec3(one.x(), high, one.z()));
        }
        return new Part(shaping.formed(), new Vec3(0.34, 0.26, 0.18));
    }

    /** A broadleaf's crown: two rings of six between a point under and a point over. */
    private Part crown(final Vec3 tint) {
        final LowPoly shaping = new LowPoly(new Vec3(0, 800, 0));
        shaping.blob(new Vec3(0, 800, 0), 400, 500);
        return new Part(shaping.formed(), tint);
    }

    /** A conifer's crown: two cones, one standing in the other. */
    private Part spire() {
        final LowPoly shaping = new LowPoly(new Vec3(0, 800, 0));
        for (final double[] cone : new double[][] {{180, 320, 820}, {620, 230, 1_450}}) {
            final Vec3 middle = new Vec3(0, (cone[0] + cone[2]) / 2, 0);
            for (int side = 0; side < 6; side++) {
                final Vec3 one = shaping.round(side, 6, cone[1], cone[0]);
                final Vec3 next = shaping.round(side + 1, 6, cone[1], cone[0]);
                shaping.flat(middle, one, next, new Vec3(0, cone[2], 0));
                shaping.flat(new Vec3(0, cone[0] + 1, 0), one, next, new Vec3(0, cone[0], 0));
            }
        }
        return new Part(shaping.formed(), new Vec3(0.12, 0.30, 0.18));
    }

    /** Rows of a crop along a patch, so far apart, each a ridge so wide and so high. */
    private Part rows(final double apart, final double wide, final double high, final Vec3 tint) {
        final LowPoly shaping = new LowPoly(new Vec3(0, high / 2, 0));
        final int count = (int) (PATCH / apart);
        final double z = PATCH / 2;
        for (int row = 0; row < count; row++) {
            final double x = (row + 0.5) * apart - count * apart / 2;
            final Vec3 middle = new Vec3(x, high / 3, 0);
            for (final int side : new int[] {-1, 1}) {
                shaping.flat(middle, new Vec3(x + side * wide / 2, 0, -z), new Vec3(x + side * wide / 2, 0, z),
                        new Vec3(x, high, z), new Vec3(x, high, -z));
                shaping.flat(middle, new Vec3(x - wide / 2, 0, side * z), new Vec3(x + wide / 2, 0, side * z),
                        new Vec3(x, high, side * z));
            }
        }
        return new Part(shaping.formed(), tint);
    }
}
