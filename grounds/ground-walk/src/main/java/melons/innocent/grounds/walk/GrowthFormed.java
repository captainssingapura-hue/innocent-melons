package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;

import java.util.List;

/**
 * Each sort of thing that grows as a few flat-faced meshes, each of one colour: a tree as a trunk under a crown, a
 * patch as rows or tufts over ten metres of ground each way, its middle the frame's and the ground at height nothing.
 * Low in triangles on purpose: a stand-in that says what grows here. In centimetres, with no card asked.
 */
public record GrowthFormed() {

    /** One colour's part of a sort. */
    public record Part(Mesh mesh, Vec3 tint) {
    }

    private static final double PATCH = 1_000;

    /** The parts of a sort. */
    public List<Part> of(final Growing sort) {
        return switch (sort) {
            case BROADLEAF -> List.of(trunk(350, 28), crown(new Vec3(0.20, 0.42, 0.16)));
            case PALE_BROADLEAF -> List.of(trunk(350, 28), crown(new Vec3(0.36, 0.52, 0.18)));
            case CONIFER -> List.of(trunk(220, 22), spire());
            case SHRUBS -> List.of(scattered(9, 70, 110, true, new Vec3(0.30, 0.42, 0.20)));
            case GRASS -> List.of(scattered(40, 12, 38, false, new Vec3(0.46, 0.62, 0.24)));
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
        final Forming forming = new Forming(new Vec3(0, high / 2, 0));
        final Vec3 middle = new Vec3(0, high / 2, 0);
        for (int side = 0; side < 4; side++) {
            final Vec3 one = round(side, 4, out, -60);
            final Vec3 next = round(side + 1, 4, out, -60);
            flat(forming, middle, one, next, new Vec3(next.x(), high, next.z()), new Vec3(one.x(), high, one.z()));
        }
        return new Part(forming.formed(), new Vec3(0.34, 0.26, 0.18));
    }

    /** A broadleaf's crown: two rings of six between a point under and a point over. */
    private Part crown(final Vec3 tint) {
        final Forming forming = new Forming(new Vec3(0, 800, 0));
        blob(forming, new Vec3(0, 800, 0), 400, 500);
        return new Part(forming.formed(), tint);
    }

    /** A conifer's crown: two cones, one standing in the other. */
    private Part spire() {
        final Forming forming = new Forming(new Vec3(0, 800, 0));
        for (final double[] cone : new double[][] {{180, 320, 820}, {620, 230, 1_450}}) {
            final Vec3 middle = new Vec3(0, (cone[0] + cone[2]) / 2, 0);
            for (int side = 0; side < 6; side++) {
                flat(forming, middle, round(side, 6, cone[1], cone[0]), round(side + 1, 6, cone[1], cone[0]),
                        new Vec3(0, cone[2], 0));
                flat(forming, new Vec3(0, cone[0] + 1, 0), round(side, 6, cone[1], cone[0]), round(side + 1, 6,
                        cone[1], cone[0]), new Vec3(0, cone[0], 0));
            }
        }
        return new Part(forming.formed(), new Vec3(0.12, 0.30, 0.18));
    }

    /** So many low things strewn over a patch, each between so far out and so high: blobs, or pointed tufts. */
    private Part scattered(final int count, final double least, final double most, final boolean blobs,
                           final Vec3 tint) {
        final Forming forming = new Forming(new Vec3(0, most / 2, 0));
        for (int one = 0; one < count; one++) {
            final double x = (shared(one, 1) - 0.5) * (PATCH - 2 * most);
            final double z = (shared(one, 2) - 0.5) * (PATCH - 2 * most);
            final double size = least + shared(one, 3) * (most - least);
            if (blobs) {
                blob(forming, new Vec3(x, size * 0.8, z), size, size * 0.9);
            } else {
                final Vec3 middle = new Vec3(x, size / 3, z);
                for (int side = 0; side < 3; side++) {
                    flat(forming, middle, round(side, 3, size * 0.6, 0).plus(new Vec3(x, 0, z)), round(side + 1, 3,
                            size * 0.6, 0).plus(new Vec3(x, 0, z)), new Vec3(x, size, z));
                }
            }
        }
        return new Part(forming.formed(), tint);
    }

    /** Rows of a crop along a patch, so far apart, each a ridge so wide and so high. */
    private Part rows(final double apart, final double wide, final double high, final Vec3 tint) {
        final Forming forming = new Forming(new Vec3(0, high / 2, 0));
        final int count = (int) (PATCH / apart);
        final double z = PATCH / 2;
        for (int row = 0; row < count; row++) {
            final double x = (row + 0.5) * apart - count * apart / 2;
            final Vec3 middle = new Vec3(x, high / 3, 0);
            for (final int side : new int[] {-1, 1}) {
                flat(forming, middle, new Vec3(x + side * wide / 2, 0, -z), new Vec3(x + side * wide / 2, 0, z),
                        new Vec3(x, high, z), new Vec3(x, high, -z));
                flat(forming, middle, new Vec3(x - wide / 2, 0, side * z), new Vec3(x + wide / 2, 0, side * z),
                        new Vec3(x, high, side * z));
            }
        }
        return new Part(forming.formed(), tint);
    }

    /** A rounded lump about a middle: a wide ring low, a narrower one high, a point under and a point over. */
    private void blob(final Forming forming, final Vec3 middle, final double out, final double tall) {
        final Vec3 under = middle.plus(new Vec3(0, -tall * 0.75, 0));
        final Vec3 over = middle.plus(new Vec3(0, tall, 0));
        for (int side = 0; side < 6; side++) {
            final Vec3 low = middle.plus(round(side, 6, out, -tall * 0.2));
            final Vec3 lowNext = middle.plus(round(side + 1, 6, out, -tall * 0.2));
            final Vec3 high = middle.plus(round(side + 0.5, 6, out * 0.7, tall * 0.5));
            final Vec3 highNext = middle.plus(round(side + 1.5, 6, out * 0.7, tall * 0.5));
            flat(forming, middle, under, low, lowNext);
            flat(forming, middle, low, lowNext, high);
            flat(forming, middle, lowNext, highNext, high);
            flat(forming, middle, high, highNext, over);
        }
    }

    /** A point so far round a ring of so many, so far out and so high. */
    private Vec3 round(final double which, final int of, final double out, final double high) {
        final double angle = 2 * Math.PI * which / of;
        return new Vec3(out * Math.cos(angle), high, out * Math.sin(angle));
    }

    /** A flat piece through corners going round, facing away from {@code middle}. */
    private void flat(final Forming forming, final Vec3 middle, final Vec3... corners) {
        final Vec3 square = corners[1].minus(corners[0]).cross(corners[2].minus(corners[0])).unit();
        final Vec3 facing = square.dot(corners[0].minus(middle)) < 0 ? square.times(-1) : square;
        final int[] points = new int[corners.length];
        for (int corner = 0; corner < corners.length; corner++) {
            points[corner] = forming.point(corners[corner], facing, corners[corner]);
        }
        for (int corner = 1; corner + 1 < corners.length; corner++) {
            forming.faced(points[0], points[corner], points[corner + 1]);
        }
    }

    /** A share of one worked out from two numbers, the same every time. */
    private double shared(final int one, final int other) {
        long mixed = one * 0x9E3779B97F4A7C15L ^ other * 0xC2B2AE3D27D4EB4FL;
        mixed = (mixed ^ mixed >>> 31) * 0xBF58476D1CE4E5B9L;
        return ((mixed ^ mixed >>> 29) >>> 11 & 0xFFFF) / 65_535.0;
    }
}
