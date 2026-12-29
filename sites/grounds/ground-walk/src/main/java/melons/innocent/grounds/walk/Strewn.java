package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;

/**
 * Low things of one kind and colour strewn by chance over a patch of a sort: where each is, how large, and which way it
 * leans is worked out from a number and is the same every time.
 *
 * @param sort whose patch it is
 * @param kind which of the patch's kinds of thing they are: each is strewn otherwise
 */
record Strewn(Growing sort, int kind) {

    /** How many blades a tuft has. */
    private static final int BLADES = 5;
    /** How near a tuft's foot is to its patch's border at the least, as a share of how high the highest is. */
    private static final double BENT = 0.6;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /**
     * Tufts, each a few thin blades bending out from one foot and one upright, between so high at least and at most.
     * They face up as the ground does, whichever way they bend, so they are as light as the ground they stand on.
     */
    GrowthFormed.Part tufts(final int count, final double least, final double most, final Vec3 tint) {
        final LowPoly shaping = new LowPoly(new Vec3(0, most / 2, 0));
        for (int one = 0; one < count; one++) {
            final double high = size(one, least, most);
            final Vec3 foot = foot(one, most * BENT);
            shaping.lit(UP, foot.plus(new Vec3(-1, -4, 0)), foot.plus(new Vec3(1, -4, 0)), foot.plus(new Vec3(0, high,
                    0)));
            for (int blade = 0; blade < BLADES; blade++) {
                final double way = blade + shared(one, 4) + 0.5 * shared(one * BLADES + blade, 5);
                final double tall = high * (0.65 + 0.35 * shared(one * BLADES + blade, 6));
                final Vec3 root = foot.plus(shaping.round(way, BLADES, high * 0.08, -4));
                final Vec3 aside = shaping.round(way + BLADES / 4.0, BLADES, 1.2 + high * 0.04, 0);
                shaping.lit(UP, root.minus(aside), root.plus(aside), foot.plus(shaping.round(way, BLADES,
                        tall * 0.45, tall)));
            }
        }
        return new GrowthFormed.Part(shaping.formed(), tint);
    }

    /** Bushes, rounded lumps between so far out at least and at most. */
    GrowthFormed.Part bushes(final int count, final double least, final double most, final Vec3 tint) {
        final LowPoly shaping = new LowPoly(new Vec3(0, most / 2, 0));
        for (int one = 0; one < count; one++) {
            final double size = size(one, least, most);
            shaping.blob(foot(one, most).plus(new Vec3(0, size * 0.6, 0)), size, size * 0.85);
        }
        return new GrowthFormed.Part(shaping.formed(), tint);
    }

    /** Flower heads on the upright blades of the tufts strewn so, from the {@code first} on, so many. */
    GrowthFormed.Part heads(final int first, final int count, final double least, final double most, final Vec3 tint) {
        final LowPoly shaping = new LowPoly(new Vec3(0, most / 2, 0));
        for (int one = first; one < first + count; one++) {
            final Vec3 foot = foot(one, most * BENT).plus(new Vec3(0, size(one, least, most), 0));
            for (int side = 0; side < 4; side++) {
                final Vec3 out = foot.plus(shaping.round(side, 4, 4.5, 0));
                final Vec3 next = foot.plus(shaping.round(side + 1, 4, 4.5, 0));
                shaping.flat(foot, out, next, foot.plus(new Vec3(0, 3, 0)));
                shaping.flat(foot, out, next, foot.plus(new Vec3(0, -7, 0)));
            }
        }
        return new GrowthFormed.Part(shaping.formed(), tint);
    }

    /** Ferns, each five fronds bending out from one foot, between so far out at least and at most. */
    GrowthFormed.Part ferns(final int count, final double least, final double most, final Vec3 tint) {
        final LowPoly shaping = new LowPoly(new Vec3(0, most / 2, 0));
        for (int one = 0; one < count; one++) {
            final double out = size(one, least, most);
            final Vec3 foot = foot(one, most);
            final double turned = shared(one, 4);
            for (int frond = 0; frond < 5; frond++) {
                final Vec3 left = foot.plus(shaping.round(frond + turned - 0.22, 5, out * 0.55, out * 0.62));
                final Vec3 right = foot.plus(shaping.round(frond + turned + 0.22, 5, out * 0.55, out * 0.62));
                final Vec3 under = foot.plus(new Vec3(0, -out, 0));
                shaping.flat(under, foot, left, right);
                shaping.flat(under, left, right, foot.plus(shaping.round(frond + turned, 5, out, out * 0.4)));
            }
        }
        return new GrowthFormed.Part(shaping.formed(), tint);
    }

    /** Where the foot of one is on the patch, no nearer than so far to its border. */
    private Vec3 foot(final int one, final double within) {
        final double wide = 2 * (sort.aside() - within);
        return new Vec3((shared(one, 1) - 0.5) * wide, 0, (shared(one, 2) - 0.5) * wide);
    }

    private double size(final int one, final double least, final double most) {
        return least + shared(one, 3) * (most - least);
    }

    /** A share of one worked out from two numbers, the same every time. */
    private double shared(final int one, final int other) {
        long mixed = one * 0x9E3779B97F4A7C15L ^ (8L * kind + other) * 0xC2B2AE3D27D4EB4FL;
        mixed = (mixed ^ mixed >>> 31) * 0xBF58476D1CE4E5B9L;
        return ((mixed ^ mixed >>> 29) >>> 11 & 0xFFFF) / 65_535.0;
    }
}
