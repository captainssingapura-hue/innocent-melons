package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Low things of one form and colour as a mesh, strewn over their patch: where each is, how large, and which way it
 * leans is by chance worked out from its number.
 *
 * @param aside how far the patch reaches from its middle each way
 * @param what  what is strewn over it
 */
record Strewing(double aside, Strewn what) {

    /** How many blades a tuft has. */
    private static final int BLADES = 5;
    /** How near a tuft's foot is to its patch's border at the least, as a share of how high the highest is. */
    private static final double BENT = 0.6;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** All of them. */
    PlantMock.Part part() {
        final LowPoly shaping = new LowPoly(new Vec3(0, what.most() / 2, 0));
        for (int one = what.first(); one < what.first() + what.count(); one++) {
            switch (what.form()) {
                case TUFTS -> tuft(shaping, one);
                case BUSHES -> bush(shaping, one);
                case HEADS -> head(shaping, one);
                case FERNS -> fern(shaping, one);
            }
        }
        return new PlantMock.Part(shaping.formed(), what.tint());
    }

    /**
     * A few thin blades bending out from one foot, and one upright. They face up as the ground does, whichever way they
     * bend, so they are as light as the ground they stand on.
     */
    private void tuft(final LowPoly shaping, final int one) {
        final double high = size(one);
        final Vec3 foot = foot(one, what.most() * BENT);
        shaping.lit(UP, foot.plus(new Vec3(-1, -4, 0)), foot.plus(new Vec3(1, -4, 0)), foot.plus(new Vec3(0, high,
                0)));
        for (int blade = 0; blade < BLADES; blade++) {
            final double way = blade + share(one, 4) + 0.5 * share(one * BLADES + blade, 5);
            final double tall = high * (0.65 + 0.35 * share(one * BLADES + blade, 6));
            final Vec3 root = foot.plus(shaping.round(way, BLADES, high * 0.08, -4));
            final Vec3 aside = shaping.round(way + BLADES / 4.0, BLADES, 1.2 + high * 0.04, 0);
            shaping.lit(UP, root.minus(aside), root.plus(aside), foot.plus(shaping.round(way, BLADES, tall * 0.45,
                    tall)));
        }
    }

    private void bush(final LowPoly shaping, final int one) {
        final double size = size(one);
        shaping.blob(foot(one, what.most()).plus(new Vec3(0, size * 0.6, 0)), size, size * 0.85);
    }

    /** On the upright blade of the tuft strewn by the same number. */
    private void head(final LowPoly shaping, final int one) {
        final Vec3 foot = foot(one, what.most() * BENT).plus(new Vec3(0, size(one), 0));
        for (int side = 0; side < 4; side++) {
            final Vec3 out = foot.plus(shaping.round(side, 4, 4.5, 0));
            final Vec3 next = foot.plus(shaping.round(side + 1, 4, 4.5, 0));
            shaping.flat(foot, out, next, foot.plus(new Vec3(0, 3, 0)));
            shaping.flat(foot, out, next, foot.plus(new Vec3(0, -7, 0)));
        }
    }

    private void fern(final LowPoly shaping, final int one) {
        final double out = size(one);
        final Vec3 foot = foot(one, what.most());
        final double turned = share(one, 4);
        final Vec3 under = foot.plus(new Vec3(0, -out, 0));
        for (int frond = 0; frond < 5; frond++) {
            final Vec3 left = foot.plus(shaping.round(frond + turned - 0.22, 5, out * 0.55, out * 0.62));
            final Vec3 right = foot.plus(shaping.round(frond + turned + 0.22, 5, out * 0.55, out * 0.62));
            shaping.flat(under, foot, left, right);
            shaping.flat(under, left, right, foot.plus(shaping.round(frond + turned, 5, out, out * 0.4)));
        }
    }

    /** Where the foot of one is on the patch, no nearer than so far to its border. */
    private Vec3 foot(final int one, final double within) {
        final double wide = 2 * (aside - within);
        return new Vec3((share(one, 1) - 0.5) * wide, 0, (share(one, 2) - 0.5) * wide);
    }

    private double size(final int one) {
        return what.least() + share(one, 3) * (what.most() - what.least());
    }

    private double share(final int one, final int figure) {
        return new Chance(what.kind()).share(one, figure);
    }
}
