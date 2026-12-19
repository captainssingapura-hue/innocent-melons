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

import java.util.List;

/**
 * A tower the road winds round, up or down, both its carriageways turning left round one middle on the crest, each on a
 * ring of its own. So each comes and goes on its own side of the crest and neither crosses the other. Whole turns: a
 * carriageway goes on along the very line it came by. Heights and places are in metres, as the map has them.
 *
 * @param x      where its middle is, east of the map's
 * @param z      and north
 * @param way    which way the crest goes there, eastward, in degrees from north
 * @param west   how high the road is where it comes to it from the west, over the sea
 * @param east   and from the east
 * @param turns  how many times round it goes
 * @param inner  how far round the middle of the eastbound carriageway goes
 * @param outer  and of the westbound
 */
public record Ramp(double x, double z, double way, double west, double east, int turns, double inner, double outer) {

    /** What lies across either carriageway: one lane, its wide shoulder on the right. */
    public static final Lanes LANES = new Lanes(75, List.of(350.0), 250);
    static final double CAMBER = 2.5;
    private static final double METRE = 100;
    private static final double PERCENT = 100;
    private static final double BACK = 180;
    private static final double EASY = 1.02;

    /** The first, at the crest's km 9.9, down eastward. */
    public Ramp() {
        this(-3_488.9, -3_306.7, 120, 3_350, 3_230, 7, 60, 76);
    }

    /** How far round a carriageway's left edge goes, the one toward the middle, in centimetres. */
    private double edge(final boolean westbound) {
        return (westbound ? outer : inner) * METRE - LANES.width() / 2;
    }

    /** How long a carriageway is eased into its ring, and out of it. */
    private double eased(final boolean westbound) {
        return EASY * new Spiral(new Curvature(0), new Curvature(1 / edge(westbound))).length(new Design(
                RidgeRoad.WINDING.speed(), LANES.width()));
    }

    /** How steeply a carriageway rises on it the way it goes, along its left edge, in percent. */
    public double slope(final boolean westbound) {
        final double length = 2 * StrictMath.PI * edge(westbound) * turns + eased(westbound);
        return (westbound ? west - east : east - west) * METRE / length * PERCENT;
    }

    /** Where a carriageway comes to it from the west, or leaves it westward: the road's end there, the way it goes. */
    public End westward(final boolean westbound) {
        final double edge = edge(westbound);
        // gone into the ring from nought, heading along the map: where its middle is from there
        final End in = new PlainSection("into a ring", new End(new Pose(0, 0, 0, 0), new Grade(0), new Crossfall(0),
                new Curvature(0), LANES), new Run(eased(westbound), new Curvature(-1 / edge), new Grade(0),
                        new Crossfall(0)), LANES).works().out(Way.MAIN);
        final double turned = StrictMath.toRadians(in.at().heading());
        final double aside = edge * StrictMath.cos(turned) - in.at().x();
        final double before = in.at().z() + edge * StrictMath.sin(turned);
        final double heading = westbound ? way + BACK : way;
        final double on = StrictMath.toRadians(heading);
        final double along = westbound ? before : -before;
        return new End(new Pose(x * METRE + aside * StrictMath.cos(on) + along * StrictMath.sin(on), z * METRE - aside
                * StrictMath.sin(on) + along * StrictMath.cos(on), west * METRE, heading), new Grade(slope(westbound)),
                new Crossfall(CAMBER), new Curvature(0), LANES);
    }
}
