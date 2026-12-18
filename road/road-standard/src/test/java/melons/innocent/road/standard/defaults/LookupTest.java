package melons.innocent.road.standard.defaults;

import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.Amended;
import melons.innocent.road.standard.RoadType;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * What stands along a road's edge, asked of everybody who may say: of a section, of its road, of the road's class in
 * the standard it is built to, and of the common standard, which has a rail on earth and concrete on anything else.
 */
class LookupTest {

    private static final double FAR = 100_000;

    /** What stands along an edge; nothing at all is one of the things that may. */
    private enum Edge {
        NONE, RAIL, CONCRETE, HEDGE
    }

    /** An island's expressways have a hedge on earth; it says nothing of them elsewhere, nor of any other road. */
    private record Hedged(Standard<CommonRoad> standard) implements TypeDefaults<CommonRoad, Edge> {

        @Override
        public ByCarrier<Edge> of(final CommonRoad asked) {
            return switch (asked) {
                case CommonRoad.Expressway _ -> new ByCarrier<>(Map.of(CarrierType.EARTH, Edge.HEDGE));
                case CommonRoad.Highway _, CommonRoad.Street _, CommonRoad.Slip _, CommonRoad.Lane _,
                     CommonRoad.Path _ -> new ByCarrier<>();
            };
        }
    }

    private final Authority island = new Authority("the island", Optional.of(CommonStandard.ANYONE), Side.LEFT);
    private final CommonStandard everywhere = new CommonStandard();
    private final Standard<CommonRoad> islands = new Amended<>("the island's", island, Year.of(2000), everywhere,
            (asked, rules) -> rules);
    private final CommonRoad fast = new CommonRoad.Expressway(CommonRoad.Expressway.Speed.values()[0]);
    private final Network network = new Network(new Governed(island, Year.of(2026)), List.of(road("east", fast),
            road("west", fast), road("lane", new CommonRoad.Lane(CommonRoad.Lane.Speed.KMH_30)),
            new Road("abroad", fast, new Given.Stated<>(new Governed(CommonStandard.ANYONE, Year.of(2026))),
                    new Given.Derived<>(), strips(), start(), new End.Free(), sections(), List.of(), List.of())),
            List.of(), List.of(), List.of());
    private final Lookup lookup = new Lookup(network, new Standards(List.of(everywhere, islands)));
    private final RoadSection pots = new RoadSection("east", 20_000, 30_000);
    private final Defaults<Edge> edges = new Defaults<>(
            new SectionValues<>(List.of(new SectionValues.Said<>(pots, Edge.NONE))),
            Map.of("west", new ByCarrier<>(Map.of(CarrierType.DECK, Edge.RAIL))), List.of(new Hedged(islands)),
            new Common<>(Edge.RAIL, Edge.CONCRETE, Edge.CONCRETE, Edge.CONCRETE));

    @Test
    void theNearestThatSaysAnything() {
        // the section says there is none, which is an answer, whatever carries it
        for (final CarrierType on : CarrierType.values()) {
            assertEquals(new Answer<>(Edge.NONE, new Origin.OfSection(pots)), at("east", 25_000, on));
        }
        assertEquals(new Answer<>(Edge.RAIL, new Origin.OfRoad("west")), at("west", 25_000, CarrierType.DECK));
        assertEquals(new Answer<>(Edge.HEDGE, new Origin.OfType(new RoadType<>(islands, fast))),
                at("east", 50_000, CarrierType.EARTH));
        assertEquals(new Answer<>(Edge.CONCRETE, new Origin.OfCommon()), at("east", 50_000, CarrierType.DECK));
    }

    @Test
    void whoeverSaysNothingOfThatCarrierIsPassedOver() {
        assertEquals(Edge.HEDGE, at("west", 25_000, CarrierType.EARTH).value());
        assertEquals(Edge.CONCRETE, at("west", 25_000, CarrierType.TUNNEL).value());
        assertEquals(Edge.RAIL, at("lane", 25_000, CarrierType.EARTH).value());
    }

    @Test
    void aTypeIsAClassInItsStandardAndNeitherAlone() {
        // the same class, by another standard: no hedge
        assertEquals(new Answer<>(Edge.RAIL, new Origin.OfCommon()), at("abroad", 50_000, CarrierType.EARTH));
    }

    @Test
    void everyPlaceHasAnAnswerThoughNobodySaysAnything() {
        final Defaults<Edge> silent = new Defaults<>(new SectionValues<>(), Map.of(), List.of(), edges.common());
        for (final Road road : network.roads()) {
            for (final CarrierType on : CarrierType.values()) {
                assertEquals(new Answer<>(on == CarrierType.EARTH ? Edge.RAIL : Edge.CONCRETE, new Origin.OfCommon()),
                        lookup.at(silent, new Place(road.name(), 0, on)));
            }
        }
        assertThrows(IllegalArgumentException.class, () -> at("nowhere", 0, CarrierType.EARTH));
    }

    @Test
    void wrongOfNoRoadOrPastItsEndOrTwice() {
        assertEquals(List.of(), lookup.problems(edges));
        final SectionValues.Said<Edge> past = new SectionValues.Said<>(new RoadSection("east", 0, FAR + 1), Edge.RAIL);
        final SectionValues.Said<Edge> again = new SectionValues.Said<>(pots, Edge.RAIL);
        assertEquals(3, lookup.problems(new Defaults<>(new SectionValues<>(List.of(past, again)),
                Map.of("nowhere", new ByCarrier<>(Edge.RAIL)), List.of(), edges.common())).size());
        assertEquals(List.of("the same is said twice by the island's"), lookup.problems(new Defaults<>(
                new SectionValues<>(), Map.of(), List.of(new Hedged(islands), new Hedged(islands)), edges.common())));
        assertEquals(1, new Lookup(network, new Standards(List.of(everywhere))).problems(edges).size());
    }

    private Answer<Edge> at(final String road, final double s, final CarrierType on) {
        return lookup.at(edges, new Place(road, s, on));
    }

    private Road road(final String name, final Requirement asked) {
        return new Road(name, asked, new Given.Derived<>(), new Given.Derived<>(), strips(), start(), new End.Free(),
                sections(), List.of(), List.of());
    }

    private Strips strips() {
        return new Strips(List.of(new Strip.Lane("lane", Strip.Way.WITH)), 1);
    }

    private End start() {
        return new End.Placed(new Pose(0, 0, 0, 0));
    }

    private List<Section> sections() {
        return List.of(new Section(FAR, List.of(new Laid(350))));
    }
}
