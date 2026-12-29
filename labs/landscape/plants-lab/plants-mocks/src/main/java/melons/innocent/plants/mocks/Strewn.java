package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Low things of one form and colour strewn by chance over a patch of what grows wild.
 *
 * @param form  what they are
 * @param kind  by which number they are strewn: things of the same patch with the same number are strewn alike, as
 *              flowers' heads are on the very tufts they grow on
 * @param first from which of those on
 * @param count how many
 * @param least how high, or how far out, the least of them is
 * @param most  and the largest
 * @param tint  their colour
 */
public record Strewn(Form form, int kind, int first, int count, double least, double most, Vec3 tint) {

    /** What is strewn. */
    public enum Form {
        /** A few thin blades from one foot. */
        TUFTS,
        /** Rounded lumps. */
        BUSHES,
        /** Flowers' heads, on the upright blades of the tufts strewn by the same number. */
        HEADS,
        /** Five fronds bending out from one foot. */
        FERNS
    }

    /** The same things of another colour. */
    Strewn tinted(final Vec3 other) {
        return new Strewn(form, kind, first, count, least, most, other);
    }

    /** How high the highest may be: a bush is a little higher than it is out, a fern lower. */
    double high() {
        return switch (form) {
            case TUFTS, HEADS -> most;
            case BUSHES -> most * 1.45;
            case FERNS -> most * 0.62;
        };
    }
}
