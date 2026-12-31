package melons.innocent.core.flying;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Gasbag;
import melons.innocent.core.wing.Flow;

/**
 * What the air does to an airship's bag as it goes through it, and what of the air goes along with that.
 *
 * @param bag   it, from the airship's middle of mass
 * @param thick how heavy a cubic metre of the air is
 */
record Hull(Gasbag bag, double thick) {

    /** How heavy air by the sea is, a cubic metre. */
    private static final double SEA = 1.225;
    /** How much of the air it stands in place of goes along with it, going ahead, and going any other way. */
    private static final double AHEAD = 0.06;
    private static final double ASIDE = 0.88;
    /** How much of how hard air that stuck to nothing would turn it broadside it is turned with. */
    private static final double TURNS = 0.65;
    /** How hard the air pushes on what goes through it broadside, as a share of a plate's push. */
    private static final double BROAD = 0.6;
    /** How hard it pushes one that points a little off the way it goes, for each radian, of its size. */
    private static final double SLOPE = 0.8;
    private static final int SLICES = 16;

    /**
     * What the air does to it, in its own ways.
     *
     * @param pushed how hard it is pushed, in newtons
     * @param turned and turned about the airship's middle of mass
     */
    record Does(Spot pushed, Spot turned) {
    }

    private double takes() {
        return bag.lifts() / SEA;
    }

    /** How heavy the air is that goes along with it each of its ways. */
    Spot along() {
        final double all = takes() * thick;
        return new Spot(ASIDE * all, ASIDE * all, AHEAD * all);
    }

    /** How hard it is held up, in newtons, where things are pulled so: as hard as by the sea, till gas is let out. */
    double lifts(final double pull) {
        return bag.lifts() * pull * Math.min(1, thick / SEA / bag.till());
    }

    /** What the air does to it going so. */
    Does does(final Flow flow) {
        final Spot goes = flow.goes().plus(flow.spins().cross(bag.middle()));
        final Spot air = along();
        // what of the air goes along with it would have it turn broadside
        final Spot carried = new Spot(air.across() * goes.across(), air.up() * goes.up(), air.along() * goes.along());
        Spot turned = goes.cross(carried).times(-TURNS);
        final double size = Math.pow(takes(), 2.0 / 3);
        final Spot leans = new Spot(goes.across(), goes.up(), 0).times(-0.5 * thick * SLOPE * size * Math.abs(goes
                .along()));
        Spot pushed = leans;
        turned = turned.plus(bag.middle().cross(leans));
        final double slice = bag.length() / SLICES;
        for (int k = 0; k < SLICES; k++) {
            final double along = -bag.length() / 2 + slice * (k + 0.5);
            final Spot at = bag.middle().plus(new Spot(0, 0, along));
            final Spot there = flow.goes().plus(flow.spins().cross(at));
            final Spot broad = new Spot(there.across(), there.up(), 0);
            final Spot push = broad.times(-0.5 * thick * BROAD * 2 * bag.reach(along) * slice * broad.length());
            pushed = pushed.plus(push);
            turned = turned.plus(at.cross(push));
        }
        return new Does(pushed, turned);
    }
}
