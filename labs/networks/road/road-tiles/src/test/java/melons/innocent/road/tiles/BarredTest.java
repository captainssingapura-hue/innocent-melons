package melons.innocent.road.tiles;

import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonDefaults;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.defaults.ByCarrier;
import melons.innocent.road.standard.defaults.Defaults;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What stands along a road is what is said of it, and not what its builder would have: on two roads 1 km long, one on
 * the ground and one under it in a tunnel.
 */
class BarredTest {

    private static final double FAR = 100_000;
    private static final double UNDER = -1_000;

    private final Layout layout = new Layout(new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)),
            List.of(road("over", 0, 0, List.of()), road("under", FAR, UNDER, List.of(new Stretch(0, FAR,
                    new Carrier.Tunnel())))), List.of(), List.of(), List.of(), List.of()),
            new Standards(List.of(new CommonStandard())));

    @Test
    void asTheCommonStandardHasItWhereNobodySaysAnything() {
        final List<Barrier> barriers = barriers(new Roads(layout));
        assertTrue(barriers.stream().anyMatch(one -> one.on() == CarrierType.EARTH));
        assertTrue(barriers.stream().anyMatch(one -> one.on() == CarrierType.TUNNEL));
        for (final Barrier one : barriers) {
            assertEquals(one.on() == CarrierType.EARTH ? BarrierType.RAIL : BarrierType.CONCRETE, one.type());
        }
    }

    @Test
    void noneWhereNoneIsSaidAndTheRestAsBefore() {
        final List<Barrier> plain = barriers(new Roads(layout));
        final List<Barrier> some = barriers(said(new SectionValues<>(List.of(new SectionValues.Said<>(
                new RoadSection("over", 20_000, 60_000), BarrierType.NONE))), Map.of()));
        assertEquals(plain.stream().filter(one -> one.on() != CarrierType.EARTH || one.other().s() <= 20_000
                || one.one().s() >= 60_000).toList(), some);
        assertTrue(some.size() < plain.size());
    }

    @Test
    void concreteOnEarthWhereTheWholeRoadIsSaidToHaveIt() {
        final Roads roads = said(new SectionValues<>(), Map.of("over", new ByCarrier<>(BarrierType.CONCRETE)));
        assertTrue(barriers(roads).stream().allMatch(one -> one.type() == BarrierType.CONCRETE));
        assertTrue(roads.tiles().stream().allMatch(tile -> new Sheets(roads, tile).metal().triangles() == 0));
    }

    @Test
    void aTunnelHasItsWallsThoughItHaveNoBarrier() {
        final Roads roads = said(new SectionValues<>(), Map.of("under", new ByCarrier<>(BarrierType.NONE)));
        final List<Barrier> plain = barriers(new Roads(layout));
        final List<Barrier> bare = barriers(roads);
        assertEquals(plain.stream().map(Barrier::top).toList(), bare.stream().map(Barrier::top).toList());
        assertTrue(concrete(roads) > 0 && concrete(roads) < concrete(new Roads(layout)));
    }

    private Roads said(final SectionValues<BarrierType> sections, final Map<String, ByCarrier<BarrierType>> roads) {
        return new Roads(layout, new Furnishing(new Defaults<>(sections, roads, List.of(),
                new CommonDefaults().barriers()), new Furnishing().linings(), new Furnishing().paddings()));
    }

    private List<Barrier> barriers(final Roads roads) {
        return roads.tiles().stream().sorted((a, b) -> Long.compare(a.hashCode(), b.hashCode()))
                .flatMap(tile -> roads.in(tile).stream())
                .flatMap(stretch -> roads.barriers(roads.shared(stretch)).stream()).toList();
    }

    private int concrete(final Roads roads) {
        return roads.tiles().stream().mapToInt(tile -> new Sheets(roads, tile).concrete().triangles()).sum();
    }

    private Road road(final String name, final double x, final double up, final List<Stretch> carried) {
        return new Road(name, new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), new Given.Derived<>(),
                new Given.Derived<>(), new Strips(List.of(new Strip.Lane("one", Strip.Way.WITH)), 1),
                new End.Placed(new Pose(x, 0, up, 0)), new End.Free(), List.of(new Section(FAR,
                        List.of(new Laid(350)))), List.of(), carried);
    }
}
