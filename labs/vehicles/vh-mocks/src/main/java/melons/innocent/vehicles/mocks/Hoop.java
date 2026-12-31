package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A wide body cut across: rounded, so eight-sided, in centimetres.
 *
 * @param along where
 * @param low   how high its foot is
 * @param high  how high its top is
 * @param half  how far it reaches to either side
 */
record Hoop(double along, double low, double high, double half) {

    /** How far up it is widest, from there, to there; and how wide its foot and its top are, of that. */
    private static final double FROM = 0.25;
    private static final double TO = 0.72;
    private static final double FOOT = 0.62;
    private static final double TOP = 0.5;
    /** How many corners it has. */
    static final int CORNERS = 8;

    private double up(final double share) {
        return low + (high - low) * share;
    }

    Rib foot() {
        return new Rib(along, low, up(FROM), FOOT * half, half);
    }

    Rib side() {
        return new Rib(along, up(FROM), up(TO), half, half);
    }

    Rib top() {
        return new Rib(along, up(TO), high, half, TOP * half);
    }

    /** Its {@code k}th corner, from the left of its foot on to the right and up round it. */
    Vec3 corner(final int k) {
        return switch (k % CORNERS) {
            case 0 -> at(-FOOT, 0);
            case 1 -> at(FOOT, 0);
            case 2 -> at(1, FROM);
            case 3 -> at(1, TO);
            case 4 -> at(TOP, 1);
            case 5 -> at(-TOP, 1);
            case 6 -> at(-1, TO);
            default -> at(-1, FROM);
        };
    }

    private Vec3 at(final double out, final double share) {
        return new Vec3(out * half, up(share), along);
    }

    /** Between this and {@code other}, so much of the way on to that. */
    Hoop towards(final Hoop other, final double share) {
        return new Hoop(on(along, other.along, share), on(low, other.low, share), on(high, other.high, share), on(half,
                other.half, share));
    }

    private double on(final double one, final double other, final double share) {
        return one + (other - one) * share;
    }
}
