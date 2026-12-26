package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The made-up map's ways off one road and on to another, and where one passes over another: the slip roads past the
 * corners of Mill Square, the ramps at Rose Gate and Far Gate and at Mill Circus, the loops and slips off the
 * expressway on to Station Avenue, and the bridges.
 */
record OffAndOn() implements StatelessFunctionalObject {

    private static final CommonRoad.Slip TURN = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30);
    private static final CommonRoad.Slip RAMP = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40);
    private static final String SQUARE = "Mill Square";
    private static final String CIRCUS = "Mill Circus";
    /** How far from where Station Avenue crosses the expressway the slips round its loops leave and join, in metres. */
    private static final double FAR = 350;

    /**
     * A turn to the right past each corner of Mill Square, each leaving its street and joining the next about 90 m
     * from the square's middle; and off the expressway on to Station Avenue, where it passes over: a slip before it
     * passes under, and a loop of three quarters round after, on either side; and on to it, the same: a full
     * cloverleaf, the slips round the outside of its loops.
     */
    List<Slip> slips() {
        return List.of(slip(SQUARE + " south-west", "High Street 1", 1_610, 497, "Mill Street 2", 1_697, 410, 6_000),
                slip(SQUARE + " north-west", "Rose Street 2", 1_697, 590, "High Street 2", 1_610, 503, 6_000),
                slip(SQUARE + " north-east", "High Street East 2", 1_790, 503, "Rose Street 1", 1_703, 590, 6_000),
                slip(SQUARE + " south-east", "Mill Street 1", 1_703, 410, "High Street East 1", 1_790, 497, 6_000),
                slip("Station slip north-west", "Ring Road 2", 2_990, FAR, "Station Avenue 2", 3_000 - FAR, 5, 0),
                slip("Station slip south-east", "Ring Road 1", 3_010, -FAR, "Station Avenue 1", 3_000 + FAR, -5, 0),
                slip("Station slip south-west", "Station Avenue 1", 3_000 - FAR, -5, "Ring Road 2", 2_990, -FAR, 0),
                slip("Station slip north-east", "Station Avenue 2", 3_000 + FAR, 5, "Ring Road 1", 3_010, FAR, 0),
                slip("Station loop south-west", "Ring Road 2", 2_990, -45, "Station Avenue 1", 2_960, -5, 5_000),
                slip("Station loop north-east", "Ring Road 1", 3_010, 45, "Station Avenue 2", 3_040, 5, 5_000),
                slip("Station loop south-east", "Station Avenue 1", 3_045, -5, "Ring Road 1", 3_010, -40, 5_000),
                slip("Station loop north-west", "Station Avenue 2", 2_955, 5, "Ring Road 2", 2_990, 40, 5_000));
    }

    /**
     * Where the carriageways at Station Avenue weave, a loop joining each and the next leaving it: a lane more from the
     * one to the other.
     */
    List<Weave> weaves() {
        return List.of(weave("Ring Road 1", "south-east", "north-east"),
                weave("Ring Road 2", "north-west", "south-west"),
                weave("Station Avenue 1", "south-west", "south-east"),
                weave("Station Avenue 2", "north-east", "north-west"));
    }

    /** The ways off the expressway and on to it, at either end of Rose Bridge, and at either side of Mill Circus. */
    List<Ramp> ramps() {
        return List.of(ramp("Rose Gate off", "Ring Road 2", 1_400, 1_390, "Rose Gate", 270, true, 30),
                ramp("Rose Gate on", "Ring Road 2", 2_000, 1_390, "Rose Gate", 90, false, 30),
                ramp("Far Gate off", "Ring Road 1", 2_000, 1_410, "Far Gate", 90, true, 30),
                ramp("Far Gate on", "Ring Road 1", 1_400, 1_410, "Far Gate", 270, false, 30),
                ramp(CIRCUS + " west off", "Ring Road 1", 1_400, -910, CIRCUS + " right", 270, true, 15),
                ramp(CIRCUS + " east on", "Ring Road 1", 2_000, -910, CIRCUS + " right", 90, false, 15),
                ramp(CIRCUS + " east off", "Ring Road 2", 2_000, -890, CIRCUS + " left", 90, true, 15),
                ramp(CIRCUS + " west on", "Ring Road 2", 1_400, -890, CIRCUS + " left", 270, false, 15));
    }

    /**
     * Where the streets pass over the first ring, each of their ways over each of its; and the radial expressways over
     * both rings.
     */
    List<Separation> over() {
        final List<Separation> over = new ArrayList<>();
        over(over, List.of("Rose Bridge", "Far Road", CIRCUS, "Station Avenue", "South-West Radial",
                "North-East Radial"), "Ring Road");
        over(over, List.of("South-West Radial", "North-East Radial"), "2nd Ring");
        return over;
    }

    private void over(final List<Separation> over, final List<String> uppers, final String lower) {
        for (final String upper : uppers) {
            for (final String way : List.of(" 1", " 2")) {
                for (final String under : List.of(lower + " 1", lower + " 2")) {
                    over.add(new Separation(upper + way + " over " + under, upper + way, under,
                            new Given.Derived<>(), new Given.Derived<>()));
                }
            }
        }
    }

    /**
     * How far below the ground the expressway lies where a road passes over it, by the two roads' names, the one under
     * first: under Rose Bridge, so that the bridge need not rise too steeply from its junctions, so near either side of
     * it; and under Mill Circus, whose junctions are on the ground.
     */
    Map<List<String>, Double> dips() {
        final Map<List<String>, Double> dips = new LinkedHashMap<>();
        for (final String ring : List.of("Ring Road 1", "Ring Road 2")) {
            for (final String way : List.of(" 1", " 2")) {
                dips.put(List.of(ring, "Rose Bridge" + way), -250.0);
                dips.put(List.of(ring, CIRCUS + way), -700.0);
            }
        }
        return dips;
    }

    private Slip slip(final String name, final String from, final double offX, final double offZ, final String to,
                      final double onX, final double onZ, final double radius) {
        return new Slip(new Street(name, TURN, 1, 0), from, to, new Sweep.Spot(offX, offZ), new Sweep.Spot(onX, onZ),
                radius);
    }

    private Weave weave(final String road, final String joining, final String leaving) {
        return new Weave(road, "Station loop " + joining + " on", "Station loop " + leaving + " off");
    }

    private Ramp ramp(final String name, final String road, final double x, final double z, final String junction,
                      final double bearing, final boolean leaves, final double angle) {
        return new Ramp(new Street(name, RAMP, 1, 0), road, new Sweep.Spot(x, z), junction, bearing, leaves, 15_000,
                angle);
    }
}
