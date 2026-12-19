package melons.innocent.road.sections.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonRoad.Expressway;
import melons.innocent.road.standard.common.CommonRoad.Role;
import melons.innocent.road.standard.common.CommonRoad.Street;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What there is on the made-up map: where its places are, in centimetres, and the roads between them. */
record TownPlan() implements StatelessFunctionalObject {

    static final CommonRoad MAIN = new Street(Role.ARTERIAL, Street.Speed.KMH_50);
    static final CommonRoad SIDE = new Street(Role.COLLECTOR, Street.Speed.KMH_40);
    static final CommonRoad BACK = new Street(Role.ACCESS, Street.Speed.KMH_30);
    static final CommonRoad ROUND = new Street(Role.COLLECTOR, Street.Speed.KMH_30);
    static final CommonRoad FAST = new Expressway(Expressway.Speed.KMH_80);
    static final CommonRoad FASTER = new Expressway(Expressway.Speed.KMH_100);

    static final String SQUARE = "Mill Square";
    static final String ROSE = "Rose Circle";
    static final String ROSE_GATE = "Rose Gate";
    static final String FAR_GATE = "Far Gate";
    static final String CIRCUS = "Mill Circus";
    static final String CIRCUS_N = "Mill Circus north";
    static final String CIRCUS_S = "Mill Circus south";
    static final String STATION = "Station Avenue";
    /** Where Station Avenue comes to its interchange with the first ring, on either side. */
    static final String STATION_W = "Station Interchange west";
    static final String STATION_E = "Station Interchange east";
    static final String SOUTH_WEST = "South-West Radial";
    static final String NORTH_EAST = "North-East Radial";
    static final String DIAGONAL = "Diagonal";

    private static final String CROSS = "Crossroads";
    private static final String TEE = "T Junction";
    private static final String FIVE = "Five Ways";
    private static final String SIX = "Six Ways";
    private static final String MARKET = "Market Cross";
    private static final String MILL = "Mill Corner";
    private static final String CORNER = "Station Corner";
    private static final String PARK = "Park Corner";
    private static final String TERMINUS = "Terminus Corner";
    private static final String MILL_END = "Mill End";
    private static final String EAST_GATE = "East Gate";
    private static final String SW_GATE = "South-West Gate";
    private static final String SW_END = "South-West End";
    private static final String NE_GATE = "North-East Gate";
    private static final String NE_END = "North-East End";
    private static final String NW_END = "North-West End";
    private static final String SE_END = "South-East End";

    /** Where each place is. */
    Map<String, Corner> places() {
        final Map<String, Corner> places = new LinkedHashMap<>();
        put(places, CROSS, 0, 0);
        put(places, TEE, 420, 0);
        put(places, FIVE, 0, 380);
        put(places, SIX, 420, 380);
        put(places, MARKET, 1_200, 0);
        put(places, MILL, 1_700, 0);
        put(places, CORNER, 2_200, 0);
        put(places, PARK, 1_200, 500);
        put(places, SQUARE, 1_700, 500);
        put(places, TERMINUS, 2_200, 500);
        put(places, ROSE, 1_700, 1_000);
        put(places, ROSE_GATE, 1_700, 1_300);
        put(places, FAR_GATE, 1_700, 1_500);
        put(places, CIRCUS_N, 1_700, -839);
        put(places, CIRCUS_S, 1_700, -961);
        put(places, MILL_END, 1_700, -1_080);
        put(places, STATION_W, 2_500, 0);
        put(places, STATION_E, 3_500, 0);
        put(places, EAST_GATE, 3_700, 0);
        put(places, SW_GATE, -300, -400);
        put(places, SW_END, -5_068, -5_168);
        put(places, NE_GATE, 2_500, 900);
        put(places, NE_END, 7_268, 5_668);
        put(places, NW_END, -5_601, 3_484.7);
        put(places, SE_END, 7_801, -2_984.7);
        return places;
    }

    private void put(final Map<String, Corner> places, final String name, final double x, final double z) {
        places.put(name, new Corner(x * 100, z * 100));
    }

    /** Its streets in town, and its lanes. */
    List<Link> streets() {
        return List.of(new Link("Long Avenue", MAIN, 3, 400, CROSS, TEE),
                new Link("Middle Street", SIDE, 2, 300, CROSS, FIVE),
                new Link("North Street", SIDE, 2, 300, FIVE, SIX), new Link("East Street", SIDE, 2, 300, TEE, SIX),
                new Link("South Road", BACK, 2, 600, CROSS, MARKET).by(60, 0, -140, 1_200, -140),
                new Link("West Road", BACK, 2, 600, CROSS, FIVE).by(60, -160, 0, -160, 380),
                new Link("Top Loop", BACK, 1, 600, FIVE, FIVE).by(35, -103, 503, 103, 503),
                new Link("Hill Loop", BACK, 1, 600, SIX, SIX).by(35, 335, 525, 505, 525),
                new Link("East Loop", BACK, 1, 600, SIX, SIX).by(35, 605, 440, 570, 255),
                new Link("Market Avenue", MAIN, 3, 400, TEE, MARKET),
                new Link("Grand Avenue", MAIN, 3, 800, MARKET, MILL),
                new Link("Grand Avenue East", MAIN, 3, 800, MILL, CORNER),
                new Link("Park Street", SIDE, 2, 300, MARKET, PARK),
                new Link("Mill Street", SIDE, 2, 300, MILL, SQUARE),
                new Link("Station Road", SIDE, 2, 300, CORNER, TERMINUS),
                new Link("High Street", SIDE, 2, 300, PARK, SQUARE),
                new Link("High Street East", SIDE, 2, 300, SQUARE, TERMINUS),
                new Link("Rose Street", SIDE, 2, 300, SQUARE, ROSE),
                new Link("Park Lane", SIDE, 2, 300, PARK, ROSE).by(60, 1_200, 1_000),
                new Link("Terminus Road", SIDE, 2, 300, TERMINUS, ROSE).by(60, 2_200, 1_000),
                new Link("Rose Road", SIDE, 2, 300, ROSE, ROSE_GATE),
                new Link("Rose Bridge", SIDE, 2, 300, ROSE_GATE, FAR_GATE),
                new Link("Far Road", SIDE, 2, 300, FAR_GATE, NE_GATE).by(60, 1_700, 1_650, 2_500, 1_650),
                new Link("Terminus Way", SIDE, 2, 300, NE_GATE, TERMINUS).by(60, 2_500, 500),
                new Link("Mill Road", SIDE, 2, 300, MILL, CIRCUS_N),
                new Link(CIRCUS, SIDE, 2, 5_000, CIRCUS_N, CIRCUS_S),
                new Link("Mill Lane", BACK, 1, 600, CIRCUS_S, MILL_END),
                new Link("Mill Loop", BACK, 1, 600, MILL_END, MILL_END).by(35, 1_610, -1_260, 1_790, -1_260),
                new Link("Station Avenue West", SIDE, 2, 300, CORNER, STATION_W).of(STATION),
                new Link("Station Avenue East", SIDE, 2, 300, STATION_E, EAST_GATE).of(STATION),
                new Link("East Lane", BACK, 1, 600, EAST_GATE, EAST_GATE).by(35, 3_840, 95, 3_840, -95),
                new Link("Gate Road", MAIN, 2, 400, CROSS, SW_GATE),
                new Link("South-West Lane", BACK, 1, 600, SW_END, SW_END).by(35, -5_118, -5_358, -5_258, -5_218),
                new Link("North-East Lane", BACK, 1, 600, NE_END, NE_END).by(35, 7_318, 5_858, 7_458, 5_718),
                new Link("North-West Lane", BACK, 1, 600, NW_END, NW_END).by(35, -5_791, 3_530, -5_656, 3_675),
                new Link("South-East Lane", BACK, 1, 600, SE_END, SE_END).by(35, 7_991, -3_030, 7_856, -3_175));
    }

    /** The expressways that go out over both rings, and the one over all of it from corner to corner. */
    List<Link> expressways() {
        return List.of(new Link(SOUTH_WEST, FASTER, 3, 600, SW_GATE, SW_END),
                new Link(NORTH_EAST, FASTER, 3, 600, NE_GATE, NE_END),
                new Link(DIAGONAL, FASTER, 3, 600, NW_END, SE_END));
    }

    /** Where ramps leave the first ring and join it. */
    List<Ramp> ramps() {
        return List.of(new Ramp(ROSE_GATE, true, 270, true), new Ramp(ROSE_GATE, true, 90, false),
                new Ramp(FAR_GATE, false, 90, true), new Ramp(FAR_GATE, false, 270, false),
                new Ramp(CIRCUS_S, false, 270, true), new Ramp(CIRCUS_S, false, 90, false),
                new Ramp(CIRCUS_N, true, 90, true), new Ramp(CIRCUS_N, true, 270, false));
    }
}
