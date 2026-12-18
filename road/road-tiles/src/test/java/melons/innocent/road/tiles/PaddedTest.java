package melons.innocent.road.tiles;

import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonDefaults;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.defaults.ByCarrier;
import melons.innocent.road.standard.defaults.Defaults;
import melons.innocent.road.standard.defaults.TypeDefaults;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ground between the two ways of a road 1 km long is laid all of it and once, by one of them, as whoever is nearest
 * has it; and where nothing faces a road there is none to lay.
 */
class PaddedTest {

    private static final double FAR = 100_000;
    private static final Padding PLANTED = new Padding("planted", List.of(
            new Padding.Layer(Padding.Cover.FLOWERS, 100, 85, false),
            new Padding.Layer(Padding.Cover.GRASS, 100, 0, true),
            new Padding.Layer(Padding.Cover.FLOWERS, 100, 85, false)));
    private static final Padding LAWN = new Padding("lawn", List.of(
            new Padding.Layer(Padding.Cover.GRASS, 0, 0, true)));

    /** Every road of every class planted. */
    private record Planted(CommonStandard standard) implements TypeDefaults<CommonRoad, Padding> {

        @Override
        public ByCarrier<Padding> of(final CommonRoad asked) {
            return new ByCarrier<>(PLANTED);
        }
    }

    @Test
    void allOfItOnceAndByOneOfThem() {
        final List<Padded> padded = padded(roads(800, 0, new SectionValues<>()));
        assertEquals(1, padded.stream().map(Padded::right).distinct().count());
        assertEquals(800 * FAR, padded.stream().mapToDouble(Padded::area).sum(), 1e-3 * 800 * FAR);
        double s = padded.getFirst().one().s();
        assertEquals(0, s, 1);
        for (final Padded one : padded) {
            assertEquals("planted", one.padding().name());
            assertEquals(s, one.one().s(), 1e-6);
            s = one.other().s();
        }
        assertEquals(FAR, s, 1);
    }

    @Test
    void whereItHasNoRoomTheCommonStandards() {
        assertEquals(List.of("grass"), names(padded(roads(200, 0, new SectionValues<>()))));
        assertEquals(List.of("planted"), names(padded(roads(301, 0, new SectionValues<>()))));
    }

    @Test
    void noneWhereNothingFacesIt() {
        assertEquals(List.of(), padded(roads(Facing.FAR + 100, 0, new SectionValues<>())));
        // a road on its own bank, over the other by more than one bank is
        assertEquals(List.of(), padded(roads(300, 200, new SectionValues<>())));
        assertFalse(padded(roads(800, 200, new SectionValues<>())).isEmpty());
    }

    @Test
    void whatIsSaidOfASectionIsNearerWhicheverWayItIsSaidOf() {
        for (final String way : List.of("there", "back")) {
            final List<Padded> padded = padded(roads(800, 0, new SectionValues<>(List.of(new SectionValues.Said<>(
                    new RoadSection(way, 20_000, 60_000), LAWN)))));
            assertEquals(800 * FAR, padded.stream().mapToDouble(Padded::area).sum(), 1e-3 * 800 * FAR);
            assertEquals(800 * 40_000.0, padded.stream().filter(one -> one.padding().equals(LAWN))
                    .mapToDouble(Padded::area).sum(), 800 * 500 * 1.01);
        }
    }

    @Test
    void oneLayerTakesTheRest() {
        assertEquals(List.of(100.0, 600.0, 100.0), PLANTED.widths(800));
        assertThrows(IllegalArgumentException.class, () -> PLANTED.widths(299));
        assertThrows(IllegalArgumentException.class, () -> new Padding("two", List.of(PLANTED.layers().get(1),
                PLANTED.layers().get(1))));
        assertThrows(IllegalArgumentException.class, () -> new Padding("bare", List.of(PLANTED.layers().get(0))));
    }

    @Test
    void grassAndHedgesAreDrawn() {
        final Roads roads = roads(800, 0, new SectionValues<>());
        assertTrue(roads.tiles().stream().mapToInt(tile -> new Sheets(roads, tile).flowers().triangles()).sum() > 0);
    }

    private List<String> names(final List<Padded> padded) {
        return padded.stream().map(one -> one.padding().name()).distinct().toList();
    }

    private List<Padded> padded(final Roads roads) {
        return roads.tiles().stream().flatMap(tile -> roads.in(tile).stream())
                .flatMap(stretch -> roads.paddings(roads.shared(stretch)).stream())
                .sorted((a, b) -> Double.compare(a.one().s(), b.one().s())).toList();
    }

    /** Two ways beside each other, keeping left, so much ground between their barriers, the one so much higher. */
    private Roads roads(final double gap, final double higher, final SectionValues<Padding> said) {
        final CommonStandard common = new CommonStandard();
        return new Roads(new Layout(new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), List.of(
                road("there", new Pose(0, 0, 0, 0)), road("back", new Pose(gap + 2 * Barrier.WIDE, FAR, higher, 180))),
                List.of(), List.of(), List.of(), List.of()), new Standards(List.of(common))),
                new Furnishing(new Furnishing().linings(), new Defaults<>(said, Map.of(),
                        List.of(new Planted(common)), new CommonDefaults().paddings())));
    }

    private Road road(final String name, final Pose at) {
        return new Road(name, new CommonRoad.Expressway(CommonRoad.Expressway.Speed.values()[0]),
                new Given.Derived<>(), new Given.Derived<>(), new Strips(List.of(new Strip.Lane("one",
                        Strip.Way.WITH), new Strip.Lane("two", Strip.Way.WITH)), 2), new End.Placed(at),
                new End.Free(), List.of(new Section(FAR, List.of(new Laid(350), new Laid(350)))), List.of(), List.of());
    }
}
