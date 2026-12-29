package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/** A mesh of a few flat faces while it is being made, about a middle of its own: what every mock here is formed of. */
final class LowPoly {

    private final Forming forming;

    LowPoly(final Vec3 middle) {
        this.forming = new Forming(middle);
    }

    /** All that was made. */
    Mesh formed() {
        return forming.formed();
    }

    /** A rounded lump about a middle: a wide ring low, a narrower one high, a point under and a point over. */
    void blob(final Vec3 middle, final double out, final double tall) {
        final Vec3 under = middle.plus(new Vec3(0, -tall * 0.75, 0));
        final Vec3 over = middle.plus(new Vec3(0, tall, 0));
        for (int side = 0; side < 6; side++) {
            final Vec3 low = middle.plus(round(side, 6, out, -tall * 0.2));
            final Vec3 lowNext = middle.plus(round(side + 1, 6, out, -tall * 0.2));
            final Vec3 high = middle.plus(round(side + 0.5, 6, out * 0.7, tall * 0.5));
            final Vec3 highNext = middle.plus(round(side + 1.5, 6, out * 0.7, tall * 0.5));
            flat(middle, under, low, lowNext);
            flat(middle, low, lowNext, high);
            flat(middle, lowNext, highNext, high);
            flat(middle, high, highNext, over);
        }
    }

    /** A point so far round a ring of so many, so far out and so high. */
    Vec3 round(final double which, final int of, final double out, final double high) {
        final double angle = 2 * Math.PI * which / of;
        return new Vec3(out * Math.cos(angle), high, out * Math.sin(angle));
    }

    /** A flat piece through corners going round, facing away from {@code middle}. */
    void flat(final Vec3 middle, final Vec3... corners) {
        final Vec3 square = corners[1].minus(corners[0]).cross(corners[2].minus(corners[0])).unit();
        lit(square.dot(corners[0].minus(middle)) < 0 ? square.times(-1) : square, corners);
    }

    /** A flat piece through corners going round, taking the light as if it faced {@code facing}. */
    void lit(final Vec3 facing, final Vec3... corners) {
        final int[] points = new int[corners.length];
        for (int corner = 0; corner < corners.length; corner++) {
            points[corner] = forming.point(corners[corner], facing, corners[corner]);
        }
        for (int corner = 1; corner + 1 < corners.length; corner++) {
            forming.faced(points[0], points[corner], points[corner + 1]);
        }
    }
}
