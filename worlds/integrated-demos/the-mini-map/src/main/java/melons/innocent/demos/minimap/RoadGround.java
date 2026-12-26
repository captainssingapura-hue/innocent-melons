package melons.innocent.demos.minimap;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.villages.Oblong;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/** The ground the roads of a map take, their banks with them, as short oblongs one after another. */
record RoadGround(RoadMap map) {

    /** How far beside a road's edge its banks may come, how long an oblong is, and how far two lie over each other. */
    private static final double BANKS = 450;
    private static final double APART = 800;
    private static final double OVER = 100;

    List<Oblong> all() {
        final List<Oblong> all = new ArrayList<>();
        map.sections().forEach(one -> {
            final List<List<Pose>> sides = one.section().works().sides(APART);
            for (int k = 1; k < sides.getFirst().size(); k++) {
                final Pose left = sides.getFirst().get(k);
                final Pose right = sides.getLast().get(k);
                final Spot from = middle(sides.getFirst().get(k - 1), sides.getLast().get(k - 1));
                final Spot to = middle(left, right);
                final Spot ahead = to.minus(from).unit();
                all.add(new Oblong(from.plus(to).times(0.5), new Spot(ahead.along(), 0, -ahead.across()), ahead,
                        Math.hypot(left.x() - right.x(), left.z() - right.z()) / 2 + BANKS, to.minus(from).length() / 2
                                + OVER));
            }
        });
        return all;
    }

    private Spot middle(final Pose left, final Pose right) {
        return new Spot((left.x() + right.x()) / 2, 0, (left.z() + right.z()) / 2);
    }
}
