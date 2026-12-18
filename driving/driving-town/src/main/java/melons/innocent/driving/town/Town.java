package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.survey.Gathering;
import melons.innocent.road.survey.Redrawing;

import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A few made-up streets, for junctions to be tried on, where traffic keeps right: a crossroads, a T, a junction of five
 * ways and one of six, each street coming to a junction at both its ends, so that they may be driven for ever. Of no
 * place, and flat.
 */
public record Town() implements StatelessFunctionalObject {

    /** Nobody's in particular, but keeping right. */
    private static final Governed ANYONE = new Governed(new Authority("a made-up town", Optional.of(
            CommonStandard.ANYONE), Side.RIGHT), Year.of(2026));
    private static final double METRE = 100;
    private static final double CORNER = 10 * METRE;
    /** How near its middle a junction's mouths are, at least. */
    private static final double LEAST = 12 * METRE;

    private static final CommonRoad.Street MAIN = new CommonRoad.Street(CommonRoad.Role.ARTERIAL,
            CommonRoad.Street.Speed.KMH_50);
    private static final CommonRoad.Street SIDE = new CommonRoad.Street(CommonRoad.Role.COLLECTOR,
            CommonRoad.Street.Speed.KMH_40);
    private static final CommonRoad.Street BACK = new CommonRoad.Street(CommonRoad.Role.ACCESS,
            CommonRoad.Street.Speed.KMH_30);

    private static final String CROSS = "Crossroads";
    private static final String TEE = "T Junction";
    private static final String FIVE = "Five Ways";
    private static final String SIX = "Six Ways";

    /** Where each junction's middle is, in metres. */
    private static final Map<String, Sweep.Spot> PLACES = Map.of(CROSS, new Sweep.Spot(0, 0), TEE,
            new Sweep.Spot(420, 0), FIVE, new Sweep.Spot(0, 380), SIX, new Sweep.Spot(420, 380));

    /** Its streets. */
    private static final List<Link> LINKS = List.of(
            new Link(new Street("Long Avenue", MAIN, 3, 400), CROSS, TEE),
            new Link(new Street("Middle Street", SIDE, 2, 300), CROSS, FIVE),
            new Link(new Street("North Street", SIDE, 2, 300), FIVE, SIX),
            new Link(new Street("East Street", SIDE, 2, 300), TEE, SIX),
            new Link(new Street("South Road", BACK, 2, 600), CROSS, TEE, List.of(new Sweep.Spot(0, -140),
                    new Sweep.Spot(570, -140), new Sweep.Spot(570, 0)), 60),
            new Link(new Street("West Road", BACK, 2, 600), CROSS, FIVE, List.of(new Sweep.Spot(-160, 0),
                    new Sweep.Spot(-160, 380)), 60),
            new Link(new Street("Top Loop", BACK, 1, 600), FIVE, FIVE, List.of(new Sweep.Spot(-103, 503),
                    new Sweep.Spot(103, 503)), 35),
            new Link(new Street("Hill Loop", BACK, 1, 600), SIX, SIX, List.of(new Sweep.Spot(345, 510),
                    new Sweep.Spot(495, 510)), 35),
            new Link(new Street("East Loop", BACK, 1, 600), SIX, SIX, List.of(new Sweep.Spot(569, 420),
                    new Sweep.Spot(547, 291)), 35));

    /** What its streets are built to. */
    public Standards standards() {
        return new Standards(List.of(new CommonStandard()));
    }

    /** Them and their junctions, each street brought exactly to its mouths. */
    public Network network() {
        final Map<String, Junction> junctions = new LinkedHashMap<>();
        List.of(CROSS, TEE, FIVE, SIX).forEach(name -> junctions.put(name, junction(name)));
        final List<Road> roads = new ArrayList<>();
        LINKS.forEach(link -> roads.addAll(link.roads(junctions.get(link.from()), junctions.get(link.to()))));
        return new Redrawing(new Layout(new Network(ANYONE, roads, List.copyOf(junctions.values()), List.of(),
                List.of()), standards()), (road, s) -> 0).network();
    }

    private Junction junction(final String name) {
        final List<Gathering.Street> streets = new ArrayList<>();
        for (final Link link : LINKS) {
            final Sweep.Spot from = PLACES.get(link.from());
            final Sweep.Spot to = PLACES.get(link.to());
            if (link.from().equals(name)) {
                streets.add(link.street().at(link.street().name(), link.bearing(true, from, to), true, CORNER));
            }
            if (link.to().equals(name)) {
                streets.add(link.street().at(link.street().name() + " back", link.bearing(false, from, to), false,
                        CORNER));
            }
        }
        final Sweep.Spot at = PLACES.get(name);
        return new Gathering(name, at.x() * METRE, at.z() * METRE, 0, streets, LEAST).junction();
    }
}
