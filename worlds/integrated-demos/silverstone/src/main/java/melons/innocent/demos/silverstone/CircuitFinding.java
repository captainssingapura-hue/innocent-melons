package melons.innocent.demos.silverstone;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.real.MappedWays;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.WaysByNumber;
import melons.innocent.grounds.roads.finding.ByGroundwork;
import melons.innocent.grounds.roads.finding.RoadGroundworks;
import melons.innocent.grounds.roads.finding.RoundRoad;
import melons.innocent.grounds.roads.listed.ListedGroundworks;
import melons.innocent.maps.silverstone.SilverstoneCircuit;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.listed.ListedRoads;
import melons.innocent.road.standard.race.RaceStandard;
import melons.innocent.road.standard.race.RaceTrack;
import melons.innocent.road.tracing.LoopRise;
import melons.innocent.road.tracing.LoopTracer;
import melons.innocent.road.tracing.Trace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds Silverstone's circuit on its land, along the ways the map has of it, and what is to be under it: what is
 * written down was found so, and is asked for here only to be written again.
 */
public record CircuitFinding() {

    private static final double METRE = 100;
    private static final RaceTrack CIRCUIT = new RaceTrack(RaceTrack.Shape.CIRCUIT);
    /**
     * The ways one lap is of, from the straight before the first bend on: Abbey, Farm, Village, The Loop, Aintree, the
     * Wellington Straight, Brooklands, Luffield, Woodcote, Copse, Maggotts, Becketts, Chapel, the Hangar Straight,
     * Stowe, Vale, Club and back.
     */
    private static final List<Long> WAYS = List.of(55_224_167L, 169_854_842L, 169_800_226L, 169_800_223L, 169_800_225L,
            169_848_882L, 1_588_401_720L, 169_800_224L, 169_800_222L, 169_618_242L, 169_618_240L, 169_618_241L,
            169_618_245L, 169_609_611L, 169_730_588L, 3_571_477L, 169_730_585L, 169_730_587L, 169_733_768L,
            169_730_586L, 430_075_118L, 169_733_766L, 227_332_428L, 1_588_401_721L, 169_733_770L, 169_848_880L,
            169_848_884L, 169_848_881L, 55_224_168L);
    /** How far off the map's line it may be, and how little it is to twitch: that was drawn by hand. */
    private static final double WITHIN = 200;
    private static final double EVENLY = 2e7;
    /** How far off the evened land, and how far apart its slope is told at the most often. */
    private static final double HIGH = 50;
    private static final double SLOPES = 10_000;
    /** Over how much of its length it is turned over from falling to the one side to the other. */
    private static final double OVER = 4_000;
    private static final String CREDITS = "\n= credits\nwhat\twhose\nthe line it was found along\t(c) OpenStreetMap"
            + " contributors, ODbL\nthe land it was found on\tproduced using Copernicus WorldDEM-30 (c) DLR e.V."
            + " 2010-2014 and (c) Airbus Defence and Space GmbH 2014-2018 provided under COPERNICUS by the European"
            + " Union and ESA; all rights reserved\n";

    private WaysByNumber ways() {
        final Place place = new SilverstoneLand().place();
        return new WaysByNumber(place, new MappedWays(place).file());
    }

    /** Whether the map's file is there to find it by. */
    public boolean had() {
        return ways().had();
    }

    /** The circuit's middle as the map has it, all the way round; its last place goes on to its first. */
    public Trace mapped() {
        final List<Spot> places = ways().along(WAYS);
        return new Trace(places.subList(0, places.size() - 1).stream().map(one -> new Trace.Place(one.across(), one
                .along())).toList());
    }

    /** The circuit on {@code land}, all of it as one section. */
    public PlainSection road(final RealLand land) {
        final RaceStandard standard = new RaceStandard();
        final double datum = land.heights().base() * METRE;
        return new RoundRoad(new LoopTracer(WITHIN, EVENLY), new LoopRise(HIGH, SLOPES), new Lanes(1, standard.wide(),
                0), standard.rules(CIRCUIT).falls().camber(), OVER).road(SilverstoneCircuit.NAME, mapped(),
                        (x, z) -> datum + land.shape().high(x, z));
    }

    /** It divided by what is to be under it, and that. */
    public ByGroundwork.Cut cut() {
        final RealLand land = new SilverstoneLand().measured();
        final RoadMap map = new RoadMap(List.of(new Road(SilverstoneCircuit.NAME, CIRCUIT)), List.of(),
                List.of(new Owned(road(land), new Owned.Owner.OfRoad(SilverstoneCircuit.NAME))));
        return new ByGroundwork(map, new RoadGroundworks(map, new SilverstoneCircuit().dressing(), land.relief(), land
                .heights().base() * METRE).found()).cut();
    }

    /** All that is written of {@code cut}, by where. */
    public Map<String, String> texts(final ByGroundwork.Cut cut) {
        final ListedRoads roads = new ListedRoads(cut.map(), new SilverstoneCircuit().classes());
        final Map<String, String> texts = new LinkedHashMap<>();
        texts.put(SilverstoneCircuit.PAGE, roads.page() + CREDITS);
        texts.put(SilverstoneCircuit.SECTIONS, roads.sections());
        texts.put(SilverstoneCircuit.WORKS, new ListedGroundworks(cut.works()).text());
        return texts;
    }

    /** All of it written, into the folder that is told. */
    public static void main(final String[] args) throws IOException {
        final CircuitFinding finding = new CircuitFinding();
        for (final Map.Entry<String, String> one : finding.texts(finding.cut()).entrySet()) {
            Files.writeString(Path.of(args[0], one.getKey()), one.getValue());
        }
    }
}
