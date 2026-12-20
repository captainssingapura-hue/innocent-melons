package melons.innocent.maps.aotai.road;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Pose;

/**
 * A ring a carriageway goes round to the left, eased into from a straight and out of on to one.
 *
 * @param x     where its middle is, east of the map's, in metres
 * @param z     and north
 * @param round how far round the middle of the carriageway goes
 * @param lanes what lies across it
 */
record Ring(double x, double z, double round, Lanes lanes) {

    private static final double METRE = 100;
    private static final double EASY = 1.02;

    /** One carriageway round it. */
    Ring(final double x, final double z, final double round) {
        this(x, z, round, new RidgeStandard().lanes());
    }

    /** How far round the carriageway's left edge goes, the one toward the middle, in centimetres. */
    double edge() {
        return round * METRE - lanes.width() / 2;
    }

    /** How long it is eased into the ring, and out of it. */
    double eased() {
        return EASY * new Spiral(new Curvature(0), new Curvature(1 / edge())).length(new Design(RidgeRoad.WINDING
                .speed(), lanes.width()));
    }

    /**
     * Where the straight and the ring go over into each other, for whoever heads {@code heading} on that: {@code on}
     * being less one, so far before the middle of it, where it goes in, or one, as far past it, where it comes out.
     */
    End end(final double heading, final int on, final double up, final double slope) {
        final double edge = edge();
        // gone into the ring from nought, heading along the map: where its middle is from there
        final End in = new PlainSection("into a ring", new End(new Pose(0, 0, 0, 0), new Grade(0), new Crossfall(0),
                new Curvature(0), lanes), new Run(eased(), new Curvature(-1 / edge), new Grade(0), new Crossfall(
                        0)), lanes).works().out(Way.MAIN);
        final double turned = StrictMath.toRadians(in.at().heading());
        final double aside = edge * StrictMath.cos(turned) - in.at().x();
        final double along = on * (in.at().z() + edge * StrictMath.sin(turned));
        final double to = StrictMath.toRadians(heading);
        return new End(new Pose(x * METRE + aside * StrictMath.cos(to) + along * StrictMath.sin(to), z * METRE - aside
                * StrictMath.sin(to) + along * StrictMath.cos(to), up * METRE, heading), new Grade(slope),
                new Crossfall(Ramp.CAMBER), new Curvature(0), lanes);
    }
}
