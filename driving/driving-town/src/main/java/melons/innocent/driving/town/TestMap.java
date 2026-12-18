package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;

import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A made-up map for roads of every kind to be tried on, where traffic keeps right: the old town's junctions of three
 * ways to six, a market district of a divided avenue and side streets, a roundabout north of it, slip roads past the
 * corners of one of its squares, and an expressway round all of it, which one street crosses at a diamond of ramps on
 * and off and another passes over with no way on. Each road comes to a junction at both its ends, or goes round, so
 * that it may be driven for ever, by the loops it names. Of no place, and flat: drawn in plan alone, and built up batch
 * by batch.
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
    private static final CommonRoad.Street ROUND = new CommonRoad.Street(CommonRoad.Role.COLLECTOR,
            CommonRoad.Street.Speed.KMH_30);
    private static final CommonRoad.Slip TURN = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30);
    private static final CommonRoad.Slip RAMP = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40);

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

    /** Where each junction's middle is, in metres, east and north. */
    private static final List<Map.Entry<String, Sweep.Spot>> PLACES = List.of(
            Map.entry(CROSS, new Sweep.Spot(0, 0)), Map.entry(TEE, new Sweep.Spot(420, 0)),
            Map.entry(FIVE, new Sweep.Spot(0, 380)), Map.entry(SIX, new Sweep.Spot(420, 380)),
            Map.entry(MARKET, new Sweep.Spot(1_200, 0)), Map.entry(MILL, new Sweep.Spot(1_700, 0)),
            Map.entry(STATION, new Sweep.Spot(2_200, 0)), Map.entry(PARK, new Sweep.Spot(1_200, 500)),
            Map.entry(SQUARE, new Sweep.Spot(1_700, 500)), Map.entry(TERMINUS, new Sweep.Spot(2_200, 500)),
            Map.entry(ROSE_GATE, new Sweep.Spot(1_700, 1_300)), Map.entry(FAR_GATE, new Sweep.Spot(1_700, 1_500)));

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
            new Link(new Street("Far Road", SIDE, 2, 300), FAR_GATE, TERMINUS, List.of(new Sweep.Spot(1_700, 1_600),
                    new Sweep.Spot(2_500, 1_600), new Sweep.Spot(2_500, 500)), 60));

    /** Where traffic goes round, north of the market. */
    private static final Roundabout CIRCLE = new Roundabout(ROSE, new Sweep.Spot(1_700, 1_000), 60, 25,
            new Street(ROSE, ROUND, 1, 0), List.of(new Roundabout.Arm("north", 0), new Roundabout.Arm("east", 90),
                    new Roundabout.Arm("south", 180), new Roundabout.Arm("west", 270)));

    /** The expressway round it all. */
    private static final Ring RING = new Ring(new Street("Ring Road", FAST, 3, 400), List.of(
            new Sweep.Spot(-800, -900), new Sweep.Spot(3_000, -900), new Sweep.Spot(3_000, 1_400),
            new Sweep.Spot(-800, 1_400)), 450);

    /** The ways round that it is to be driven by. */
    public List<Loop> loops() {
        return List.of(
                new Loop("the ring, as drawn", List.of("Ring Road 1")),
                new Loop("the ring, the other way", List.of("Ring Road 2")),
                new Loop("old town to market", List.of("Long Avenue 1", "Market Avenue 1", "South Road 2")),
                new Loop("round the market", List.of("Grand Avenue 1", "Mill Street 1", "High Street 2",
                        "Park Street 2")),
                new Loop("old town", List.of("Middle Street 1", "North Street 1", "East Street 2", "Long Avenue 2")),
                new Loop("round the rose", List.of("Park Lane 1", "Rose Circle, west to south",
                        "Rose Circle, south to east", "Terminus Road 2", "High Street East 2", "High Street 2")),
                new Loop("out over the ring", List.of("Rose Road 1", "Rose Bridge 1", "Far Road 1", "Terminus Road 1",
                        "Rose Circle, east to north")),
                new Loop("on and off at Rose Gate", List.of("Rose Road 1", "Rose Gate on", "Ring Road 2",
                        "Rose Gate off", "Rose Road 2", "Rose Circle, north to west", "Rose Circle, west to south",
                        "Rose Circle, south to east", "Rose Circle, east to north")),
                new Loop("on and off at Far Gate", List.of("Far Road 2", "Far Gate on", "Ring Road 1", "Far Gate off",
                        "Rose Bridge 2", "Rose Road 2", "Rose Circle, north to west", "Rose Circle, west to south",
                        "Rose Circle, south to east", "Terminus Road 2")),
                new Loop("the slip south-west", List.of("High Street 1", "Mill Square south-west", "Mill Street 2",
                        "Grand Avenue 2", "Park Street 1")),
                new Loop("the slip north-west", List.of("Rose Street 2", "Mill Square north-west", "High Street 2",
                        "Park Lane 1", "Rose Circle, west to south")),
                new Loop("the slip north-east", List.of("High Street East 2", "Mill Square north-east",
                        "Rose Street 1", "Rose Circle, south to east", "Terminus Road 2")),
                new Loop("the slip south-east", List.of("Mill Street 1", "Mill Square south-east",
                        "High Street East 1", "Station Road 2", "Grand Avenue East 2")));
    }

    /** What its roads are built to. */
    public Standards standards() {
        return new Standards(List.of(new CommonStandard()));
    }

    /** Its roads and junctions, each street brought exactly to its mouths. */
    public Network network() {
        final Map<String, Sweep.Spot> places = new LinkedHashMap<>();
        PLACES.forEach(place -> places.put(place.getKey(), place.getValue()));
        return new Plan(ANYONE, places, LINKS, List.of(RING), List.of(CIRCLE), slips(), ramps(), over())
                .network(standards());
    }

    /** The ways off the expressway and on to it, at either end of Rose Bridge. */
    private List<Ramp> ramps() {
        return List.of(ramp("Rose Gate off", "Ring Road 2", 1_400, 1_390, ROSE_GATE, 270, true),
                ramp("Rose Gate on", "Ring Road 2", 2_000, 1_390, ROSE_GATE, 90, false),
                ramp("Far Gate off", "Ring Road 1", 2_000, 1_410, FAR_GATE, 90, true),
                ramp("Far Gate on", "Ring Road 1", 1_400, 1_410, FAR_GATE, 270, false));
    }

    private Ramp ramp(final String name, final String road, final double x, final double z, final String junction,
                      final double bearing, final boolean leaves) {
        return new Ramp(new Street(name, RAMP, 1, 0), road, new Sweep.Spot(x, z), junction, bearing, leaves, 15_000,
                30);
    }

    /** Where the streets north pass over the expressway, each of their ways over each of its. */
    private List<Separation> over() {
        final List<Separation> over = new ArrayList<>();
        for (final String upper : List.of("Rose Bridge 1", "Rose Bridge 2", "Far Road 1", "Far Road 2")) {
            for (final String lower : List.of("Ring Road 1", "Ring Road 2")) {
                over.add(new Separation(upper + " over " + lower, upper, lower, new Given.Derived<>(),
                        new Given.Derived<>()));
            }
        }
        return over;
    }

    /** A turn to the right past each corner of Mill Square. */
    private List<Slip> slips() {
        return List.of(slip("south-west", "High Street 1", "Mill Street 2"),
                slip("north-west", "Rose Street 2", "High Street 2"),
                slip("north-east", "High Street East 2", "Rose Street 1"),
                slip("south-east", "Mill Street 1", "High Street East 1"));
    }

    /** The road past a corner of Mill Square, from one of its streets to the next. */
    private Slip slip(final String corner, final String from, final String to) {
        return new Slip(new Street(SQUARE + " " + corner, TURN, 1, 0), from, to, 7_000, 7_000, 6_000);
    }
}
