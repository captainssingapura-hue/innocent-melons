package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.survey.RoundOver;

import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * A made-up map for roads of every kind to be tried on, where traffic keeps right: the old town's junctions of three
 * ways to six, a market district of a divided avenue and side streets, a roundabout north of it, slip roads past the
 * corners of one of its squares, an expressway round all of it, and the 2nd Ring round that. One street crosses the
 * first ring at a diamond of ramps on and off, another passes over it with no way on, a third goes round over it, and
 * a fourth is come on to from it by loops and slips. Each road comes to a junction at both its ends, or goes round, so
 * that it may be driven for ever, by the loops it names. Of no place: drawn in plan, how high its roads are said where
 * they cross, and built up batch by batch.
 */
public record TestMap() implements StatelessFunctionalObject {

    private static final Governed ANYONE = new Governed(new Authority("a made-up map", Optional.of(
            CommonStandard.ANYONE), Side.RIGHT), Year.of(2026));

    private static final CommonRoad.Street MAIN = new CommonRoad.Street(CommonRoad.Role.ARTERIAL,
            CommonRoad.Street.Speed.KMH_50);
    private static final CommonRoad.Street SIDE = new CommonRoad.Street(CommonRoad.Role.COLLECTOR,
            CommonRoad.Street.Speed.KMH_40);
    private static final CommonRoad.Street BACK = new CommonRoad.Street(CommonRoad.Role.ACCESS,
            CommonRoad.Street.Speed.KMH_30);
    private static final CommonRoad.Expressway FAST = new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80);
    private static final CommonRoad.Expressway FASTER = new CommonRoad.Expressway(
            CommonRoad.Expressway.Speed.KMH_100);
    private static final CommonRoad.Street ROUND = new CommonRoad.Street(CommonRoad.Role.COLLECTOR,
            CommonRoad.Street.Speed.KMH_30);

    // the old town
    private static final String CROSS = "Crossroads";
    private static final String TEE = "T Junction";
    private static final String FIVE = "Five Ways";
    private static final String SIX = "Six Ways";
    // the market district
    private static final String MARKET = "Market Cross";
    private static final String MILL = "Mill Corner";
    private static final String STATION = "Station Corner";
    private static final String PARK = "Park Corner";
    private static final String SQUARE = "Mill Square";
    private static final String TERMINUS = "Terminus Corner";
    // the roundabout north of the market, and its junctions
    private static final String ROSE = "Rose Circle";
    private static final String ROSE_N = ROSE + " north";
    private static final String ROSE_E = ROSE + " east";
    private static final String ROSE_S = ROSE + " south";
    private static final String ROSE_W = ROSE + " west";
    // the diamond where the street north crosses the expressway, inside it and outside
    private static final String ROSE_GATE = "Rose Gate";
    private static final String FAR_GATE = "Far Gate";
    // the roundabout over the expressway south of the market
    private static final String CIRCUS = "Mill Circus";
    // where Station Avenue comes over the expressway, the loops and slips off it below
    private static final String EAST_GATE = "East Gate";
    // where the radial expressways begin in town, on the diagonal through both rings' corners, and where they end
    private static final String SW_GATE = "South-West Gate";
    private static final String SW_END = "South-West End";
    private static final String NE_GATE = "North-East Gate";
    private static final String NE_END = "North-East End";
    // where the diagonal viaduct ends, past the 2nd Ring at either end: on the line through the first ring's north-west
    // and south-east corners' middles
    private static final String NW_END = "North-West End";
    private static final String SE_END = "South-East End";

    /** Where each junction's middle is, in metres, east and north. */
    private static final List<Map.Entry<String, Sweep.Spot>> PLACES = List.of(
            Map.entry(CROSS, new Sweep.Spot(0, 0)), Map.entry(TEE, new Sweep.Spot(420, 0)),
            Map.entry(FIVE, new Sweep.Spot(0, 380)), Map.entry(SIX, new Sweep.Spot(420, 380)),
            Map.entry(MARKET, new Sweep.Spot(1_200, 0)), Map.entry(MILL, new Sweep.Spot(1_700, 0)),
            Map.entry(STATION, new Sweep.Spot(2_200, 0)), Map.entry(PARK, new Sweep.Spot(1_200, 500)),
            Map.entry(SQUARE, new Sweep.Spot(1_700, 500)), Map.entry(TERMINUS, new Sweep.Spot(2_200, 500)),
            Map.entry(ROSE_GATE, new Sweep.Spot(1_700, 1_300)), Map.entry(FAR_GATE, new Sweep.Spot(1_700, 1_500)),
            Map.entry(EAST_GATE, new Sweep.Spot(3_700, 0)), Map.entry(SW_GATE, new Sweep.Spot(-300, -400)),
            Map.entry(SW_END, new Sweep.Spot(-4_068, -4_168)), Map.entry(NE_GATE, new Sweep.Spot(2_500, 900)),
            Map.entry(NE_END, new Sweep.Spot(6_268, 4_668)), Map.entry(NW_END, new Sweep.Spot(-4_601, 3_002)),
            Map.entry(SE_END, new Sweep.Spot(6_801, -2_502)));

    /** Its streets. */
    private static final List<Link> LINKS = List.of(
            // the old town, as the made-up town has it, but that South Road goes on to the market
            new Link(new Street("Long Avenue", MAIN, 3, 400), CROSS, TEE),
            new Link(new Street("Middle Street", SIDE, 2, 300), CROSS, FIVE),
            new Link(new Street("North Street", SIDE, 2, 300), FIVE, SIX),
            new Link(new Street("East Street", SIDE, 2, 300), TEE, SIX),
            new Link(new Street("South Road", BACK, 2, 600), CROSS, MARKET, List.of(new Sweep.Spot(0, -140),
                    new Sweep.Spot(1_200, -140)), 60),
            new Link(new Street("West Road", BACK, 2, 600), CROSS, FIVE, List.of(new Sweep.Spot(-160, 0),
                    new Sweep.Spot(-160, 380)), 60),
            new Link(new Street("Top Loop", BACK, 1, 600), FIVE, FIVE, List.of(new Sweep.Spot(-103, 503),
                    new Sweep.Spot(103, 503)), 35),
            new Link(new Street("Hill Loop", BACK, 1, 600), SIX, SIX, List.of(new Sweep.Spot(345, 510),
                    new Sweep.Spot(495, 510)), 35),
            new Link(new Street("East Loop", BACK, 1, 600), SIX, SIX, List.of(new Sweep.Spot(569, 420),
                    new Sweep.Spot(547, 291)), 35),
            // the market district
            new Link(new Street("Market Avenue", MAIN, 3, 400), TEE, MARKET),
            new Link(new Street("Grand Avenue", MAIN, 3, 800), MARKET, MILL),
            new Link(new Street("Grand Avenue East", MAIN, 3, 800), MILL, STATION),
            new Link(new Street("Park Street", SIDE, 2, 300), MARKET, PARK),
            new Link(new Street("Mill Street", SIDE, 2, 300), MILL, SQUARE),
            new Link(new Street("Station Road", SIDE, 2, 300), STATION, TERMINUS),
            new Link(new Street("High Street", SIDE, 2, 300), PARK, SQUARE),
            new Link(new Street("High Street East", SIDE, 2, 300), SQUARE, TERMINUS),
            // north to the roundabout, and on north from it
            new Link(new Street("Rose Street", SIDE, 2, 300), SQUARE, ROSE_S),
            new Link(new Street("Park Lane", SIDE, 2, 300), PARK, ROSE_W, List.of(new Sweep.Spot(1_200, 1_000)), 60),
            new Link(new Street("Terminus Road", SIDE, 2, 300), TERMINUS, ROSE_E, List.of(new Sweep.Spot(2_200,
                    1_000)), 60),
            new Link(new Street("Rose Road", SIDE, 2, 300), ROSE_N, ROSE_GATE),
            // over the expressway, and back over it with no way on or off
            new Link(new Street("Rose Bridge", SIDE, 2, 300), ROSE_GATE, FAR_GATE),
            new Link(new Street("Far Road", SIDE, 2, 300), FAR_GATE, NE_GATE, List.of(new Sweep.Spot(1_700, 1_600),
                    new Sweep.Spot(2_500, 1_600)), 60),
            new Link(new Street("Terminus Way", SIDE, 2, 300), NE_GATE, TERMINUS, List.of(new Sweep.Spot(2_500, 500)),
                    60),
            // south to the roundabout over the expressway, and a lane round outside it
            new Link(new Street("Mill Road", SIDE, 2, 300), MILL, CIRCUS + " left"),
            new Link(new Street("Mill Lane", BACK, 1, 600), CIRCUS + " right", CIRCUS + " right", List.of(
                    new Sweep.Spot(1_650, -1_120), new Sweep.Spot(1_750, -1_120)), 35),
            // east over the expressway, and a lane round beyond it
            new Link(new Street("Station Avenue", SIDE, 2, 300), STATION, EAST_GATE),
            new Link(new Street("East Lane", BACK, 1, 600), EAST_GATE, EAST_GATE, List.of(new Sweep.Spot(3_820, 70),
                    new Sweep.Spot(3_820, -70)), 35),
            // the radial expressways, diagonally out through both rings, and a lane round at the end of each
            new Link(new Street("Gate Road", MAIN, 2, 400), CROSS, SW_GATE),
            new Link(new Street("South-West Radial", FASTER, 3, 600), SW_GATE, SW_END),
            new Link(new Street("South-West Lane", BACK, 1, 600), SW_END, SW_END, List.of(new Sweep.Spot(-4_118,
                    -4_348), new Sweep.Spot(-4_248, -4_218)), 35),
            new Link(new Street("North-East Radial", FASTER, 3, 600), NE_GATE, NE_END),
            new Link(new Street("North-East Lane", BACK, 1, 600), NE_END, NE_END, List.of(new Sweep.Spot(6_318,
                    4_848), new Sweep.Spot(6_448, 4_718)), 35),
            // the diagonal from corner to corner, over all it crosses, and a lane round at either end
            new Link(new Street("Diagonal", FASTER, 3, 600), NW_END, SE_END),
            new Link(new Street("North-West Lane", BACK, 1, 600), NW_END, NW_END, List.of(new Sweep.Spot(-4_781,
                    3_052), new Sweep.Spot(-4_651, 3_182)), 35),
            new Link(new Street("South-East Lane", BACK, 1, 600), SE_END, SE_END, List.of(new Sweep.Spot(6_981,
                    -2_552), new Sweep.Spot(6_851, -2_682)), 35));

    /** Where traffic goes round over the expressway, south of the market: its junctions north and south of it. */
    private static final Interchange MILL_CIRCUS = new Interchange(new RoundOver(CIRCUS, new Pose(170_000, -90_000, 0,
            90), 4_000, 5_000, 1_200, 600, new RoundOver.Deck(SIDE, new Street(CIRCUS, SIDE, 2, 0).strips(),
                    new Street(CIRCUS, SIDE, 2, 0).laid()), Side.RIGHT, 3_300, Set.of(Side.LEFT, Side.RIGHT)), 4_000);

    /** Where traffic goes round, north of the market. */
    private static final Roundabout CIRCLE = new Roundabout(ROSE, new Sweep.Spot(1_700, 1_000), 60, 25,
            new Street(ROSE, ROUND, 1, 0), List.of(new Roundabout.Arm("north", 0), new Roundabout.Arm("east", 90),
                    new Roundabout.Arm("south", 180), new Roundabout.Arm("west", 270)));

    /** The expressway round it all. */
    private static final Ring RING = new Ring(new Street("Ring Road", FAST, 3, 400), List.of(
            new Sweep.Spot(-800, -900), new Sweep.Spot(3_000, -900), new Sweep.Spot(3_000, 1_400),
            new Sweep.Spot(-800, 1_400)), 450);

    /** The 2nd Ring, round the first some 2 km out, its corners 500 m round: room for a stack each side of them. */
    private static final Ring SECOND = new Ring(new Street("2nd Ring", FASTER, 3, 400), List.of(
            new Sweep.Spot(-2_800, -2_900), new Sweep.Spot(5_000, -2_900), new Sweep.Spot(5_000, 3_400),
            new Sweep.Spot(-2_800, 3_400)), 500);

    /** Where the diagonal crosses the 2nd Ring on its west side and its east, and the radials at its corners. */
    private static final List<Stack> STACKS = List.of(
            new Stack("West Stack", "2nd Ring", "Diagonal", new Sweep.Spot(-2_800, 2_133), 90_000, 1_800, 14_000),
            new Stack("East Stack", "2nd Ring", "Diagonal", new Sweep.Spot(5_000, -1_633), 90_000, 1_800, 15_000),
            new Stack("South-West Stack", "2nd Ring", "South-West Radial", new Sweep.Spot(-2_654, -2_754), 120_000,
                    1_800, 14_000),
            new Stack("North-East Stack", "2nd Ring", "North-East Radial", new Sweep.Spot(4_854, 3_254), 120_000,
                    1_800, 14_000));

    /** The ways round that it is to be driven by. */
    public List<Loop> loops() {
        return new TestLoops().all();
    }

    /** What its roads are built to. */
    public Standards standards() {
        return new Standards(List.of(new CommonStandard()));
    }

    /**
     * Its roads and junctions, each street brought exactly to its mouths; the stack's ways off and on where they are
     * to go once the rest is laid out, and which of its roads passes over which; the diagonal said to pass over all
     * else it crosses; and how high its roads are where one passes over another said, but where a road leaving or
     * joining another runs as one with it.
     */
    public Network network() {
        final OffAndOn offAndOn = new OffAndOn();
        final Stacks.Built built = new Stacks(STACKS, standards()).built(more -> plan(offAndOn, more).network(
                standards()));
        final Network over = new Overpass(standards(), "Diagonal").over(built.network());
        return new Noses(standards()).cleared(new Flyovers(standards(), built.levels()).raised(new Levels(standards(),
                offAndOn.dips(), built.levels().keySet()).levelled(over)));
    }

    /** Its plan, with the ways off and on of {@code offAndOn} and {@code more}. */
    private Plan plan(final OffAndOn offAndOn, final List<Slip> more) {
        final Map<String, Sweep.Spot> places = new LinkedHashMap<>();
        PLACES.forEach(place -> places.put(place.getKey(), place.getValue()));
        return new Plan(ANYONE, places, LINKS, List.of(RING, SECOND), List.of(CIRCLE), List.of(MILL_CIRCUS),
                Stream.concat(offAndOn.slips().stream(), more.stream()).toList(), offAndOn.ramps(), offAndOn.weaves(),
                offAndOn.over());
    }
}
