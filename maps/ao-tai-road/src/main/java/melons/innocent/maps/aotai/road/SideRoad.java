package melons.innocent.maps.aotai.road;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * A road to a lake, smaller than the ridge's: one road for both ways, a lane either way, off a road that winds up the
 * mountain's side. Who comes down that turns off to it at one fork and comes back on at another further down, by
 * slips; it begins where the slip off comes round to, and goes on by its corners to where it ends, rising and falling
 * between the heights it comes to as a winding road may. Told along its left edge going away from the winding road; in
 * metres, and over the sea.
 *
 * @param name     what it is called
 * @param junction what the junction it leaves by is called
 * @param winding  the winding road it leaves, the first from the west being one
 * @param on       how far along that road's first leg the fork where the slip comes back on begins
 * @param onTo     and ends: a stretch where that road does not change, or changes evenly
 * @param off      how far along it the fork where the slip goes off begins
 * @param offTo    and ends
 * @param round    how far round the slip off goes, along its middle
 * @param heads    which way it heads where it has come round, and where this begins
 * @param leg      how it goes on: straight so far, by its corners, and straight so far before its end
 * @param to       where it ends
 * @param heights  the heights it comes to between, so far from where it begins
 */
public record SideRoad(String name, String junction, int winding, double on, double onTo, double off, double offTo,
                       double round, double heads, Winding.Leg leg, Winding.Stand to,
                       List<Carriageway.Height> heights) {

    private static final double METRE = 100;
    private static final double PERCENT = 100;
    /** How far a bend is banked, in percent; how far round one goes that needs none, in centimetres. */
    private static final double BANKED = 2;
    private static final double WIDE = 15_000;
    /** For how much faster than it is driven its changes of slope are made, and how steep it may be. */
    private static final double GENTLY = 1.3;
    private static final double STEEPEST = 8;
    /** How far by its end it is as steep as there, in metres; and by where it begins. */
    private static final double RUN = 40;
    private static final double BEGINS = 32;

    public SideRoad {
        heights = List.copyOf(heights);
    }

    /** Its slips and forks on {@code road}, the first leg of the winding road it leaves, as that is drawn. */
    public Slips slips(final Trace road) {
        return new Slips(road, on * METRE, onTo * METRE, off * METRE, offTo * METRE, round * METRE, heads);
    }

    /** Where it begins on {@code road}, where the slip off comes round to: told going on, along its left edge. */
    public End from(final Trace road) {
        return slips(road).begins(junction + ", slip off");
    }

    /** Where it ends, told going on, along its left edge. */
    public End end() {
        return new End(new Pose(to.x() * METRE, to.z() * METRE, to.up() * METRE, to.way()), new Grade(to.rises()),
                new Crossfall(Ramp.CAMBER), new Curvature(0), new RidgeStandard().sideRoad());
    }

    /** It from {@code from}, called by its name: round its corners as a winding road goes, rising as it is said to. */
    public Trace trace(final End from) {
        final double length = drawn(from).trace(road -> List.of()).length();
        final List<Step> slopes = new Profile(GENTLY * RidgeRoad.CLIMBING.speed(), STEEPEST).through(met(from,
                length));
        return drawn(from).trace(road -> new Slice(slopes, from.slope().percent()).between(0, road.length()));
    }

    private Drawn drawn(final End from) {
        final List<Corner> corners = new ArrayList<>(List.of(on(from, leg.after())));
        leg.corners().forEach(corner -> corners.add(corner.corner()));
        corners.add(on(end(), -leg.before()));
        return new Drawn(name, from, end(), corners, 0, 0, 0, RidgeRoad.CLIMBING.speed(), Ramp.CAMBER, BANKED, WIDE);
    }

    private Corner on(final End end, final double metres) {
        final double heads = StrictMath.toRadians(end.at().heading());
        return new Corner(end.at().x() + metres * METRE * StrictMath.sin(heads), end.at().z() + metres * METRE
                * StrictMath.cos(heads));
    }

    private List<Profile.Met> met(final End from, final double length) {
        final double up = from.at().up();
        final List<Profile.Met> met = new ArrayList<>(List.of(new Profile.Met(0, up), new Profile.Met(BEGINS * METRE,
                up + BEGINS * from.slope().percent())));
        heights.forEach(height -> met.add(new Profile.Met(height.along() * METRE, height.up() * METRE)));
        met.add(new Profile.Met(length - RUN * METRE, (to.up() - RUN * to.rises() / PERCENT) * METRE));
        met.add(new Profile.Met(length, to.up() * METRE));
        return met;
    }
}
