package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The fronds of a palm: each goes up and out to where it bends and hangs from there to its tip, its leaflets lower to
 * either side than the rib between them.
 *
 * @param crown the crown
 */
record Spread(Crown.Fronds crown) {

    /** How far to either side of its rib a frond reaches where it bends, and how far they hang there. */
    private static final double ASIDE = 105;
    private static final double HANGS = 45;
    /** So far under it all that every face takes the light on its upper side. */
    private static final Vec3 UNDER = new Vec3(0, -100_000, 0);

    /** Every one of them; or, where {@code deep} is anything, what lies so deep on them up to where they bend. */
    void faces(final LowPoly shaping, final double deep) {
        double turned = 0;
        for (final Crown.Fan fan : crown.fans()) {
            for (int one = 0; one < fan.many(); one++) {
                frond(shaping, fan, turned + (double) one / fan.many(), deep);
            }
            // each hangs between those under it
            turned += 0.5 / fan.many() + 0.02;
        }
    }

    /** One so far round, in turns. */
    private void frond(final LowPoly shaping, final Crown.Fan fan, final double round, final double deep) {
        final Vec3 foot = new Vec3(0, crown.foot() + deep, 0);
        final Vec3 bend = shaping.round(round, 1, fan.out() / 2, fan.up() + deep);
        final Vec3 tip = shaping.round(round, 1, fan.out(), fan.end() + deep);
        for (final int side : new int[] {-1, 1}) {
            final Vec3 edge = bend.plus(shaping.round(round + 0.25 * side, 1, ASIDE, -HANGS));
            shaping.flat(UNDER, foot, bend, edge);
            if (deep == 0) {
                shaping.flat(UNDER, bend, tip, edge);
            }
        }
    }
}
