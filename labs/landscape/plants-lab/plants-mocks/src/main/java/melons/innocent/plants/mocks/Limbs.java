package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The stem, the boughs and the twigs of a crown with no leaves, each a spike of three sides.
 *
 * @param crown the crown
 */
record Limbs(Crown.Boughs crown) {

    /** How far round a twig goes off its bough, in turns, how far along that it begins, and how much thinner it is. */
    private static final double ASIDE = 0.075;
    private static final double ALONG = 0.45;
    private static final double THINNER = 0.6;
    private static final double STEM = 26;

    /**
     * One spike.
     *
     * @param foot  where it begins
     * @param end   its point
     * @param thick how thick it is where it begins
     */
    record Limb(Vec3 foot, Vec3 end, double thick) {

        /** Its three sides, one of them its upper one. */
        void sides(final LowPoly shaping) {
            final Vec3 right = right();
            final Vec3 under = foot.plus(over().times(-thick));
            final Vec3 middle = foot.plus(end).times(0.5);
            shaping.flat(middle, right, left(), end);
            shaping.flat(middle, right, under, end);
            shaping.flat(middle, left(), under, end);
        }

        /** What lies along the top of it, so thick, and hangs over its sides. */
        void covered(final LowPoly shaping, final double deep) {
            final Vec3 lifted = new Vec3(0, deep, 0);
            final Vec3 aside = aside().times(thick / 4);
            shaping.flat(foot.plus(end).times(0.5), right().plus(aside).plus(lifted), left().minus(aside).plus(lifted),
                    end.plus(lifted));
        }

        private Vec3 aside() {
            final Vec3 way = end.minus(foot);
            final Vec3 level = new Vec3(way.z(), 0, -way.x());
            return level.length() < 1e-6 ? new Vec3(1, 0, 0) : level.unit();
        }

        /** Square to it and to its side, on the upper side of it. */
        private Vec3 over() {
            final Vec3 over = end.minus(foot).cross(aside()).unit();
            return over.y() < 0 ? over.times(-1) : over;
        }

        private Vec3 right() {
            return foot.plus(aside().times(thick / 2)).plus(over().times(thick / 4));
        }

        private Vec3 left() {
            return foot.plus(aside().times(-thick / 2)).plus(over().times(thick / 4));
        }
    }

    /** Every one of them, the stem first. */
    List<Limb> all() {
        final List<Limb> all = new ArrayList<>();
        all.add(new Limb(new Vec3(0, crown.foot(), 0), new Vec3(0, crown.top(), 0), STEM));
        double turned = 0;
        for (final Crown.Whorl whorl : crown.whorls()) {
            for (int one = 0; one < whorl.many(); one++) {
                bough(all, whorl, turned + (double) one / whorl.many());
            }
            // each stands between those under it
            turned += 0.5 / whorl.many() + 0.03;
        }
        return all;
    }

    /** A bough so far round, in turns, and its twigs, to one side of it and the other. */
    private void bough(final List<Limb> all, final Crown.Whorl whorl, final double round) {
        final Vec3 foot = new Vec3(0, whorl.foot(), 0);
        final Vec3 end = out(round, whorl.out(), whorl.up());
        all.add(new Limb(foot, end, whorl.thick()));
        final Vec3 from = foot.plus(end.minus(foot).times(ALONG));
        for (int twig = 0; twig < whorl.twigs(); twig++) {
            final double way = twig % 2 == 0 ? ASIDE : -ASIDE;
            all.add(new Limb(from, out(round + way, whorl.out() * 0.9, whorl.up() + (whorl.up() - whorl.foot()) * 0.1),
                    whorl.thick() * THINNER));
        }
    }

    private Vec3 out(final double round, final double far, final double high) {
        return new Vec3(far * Math.cos(2 * Math.PI * round), high, far * Math.sin(2 * Math.PI * round));
    }
}
