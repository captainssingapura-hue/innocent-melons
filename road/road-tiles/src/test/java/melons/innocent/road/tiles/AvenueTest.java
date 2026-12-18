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
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Separation;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Trees between the two ways of a road 1 km long: so far apart, in the middle, and clear of a road over them. */
class AvenueTest {

    private static final double FAR = 100_000;
    private static final double EVERY = 1_800;
    private static final double CROWN = 1_500;
    private static final double HIGH = 700;
    private static final Padding LINED = new Padding("lined", List.of(new Padding.Layer(Padding.Cover.GRASS, 0, 0,
            true, Optional.of(new Padding.Trees("rain tree", EVERY, 200, CROWN)))));

    @Test
    void soFarApartInTheMiddleAndTheSameEveryTime() {
        final List<Stood> stood = stood(roads(800, false));
        assertEquals((int) Math.ceil(FAR / EVERY), stood.size(), 1);
        for (int k = 1; k < stood.size(); k++) {
            assertEquals(EVERY, stood.get(k).z() - stood.get(k - 1).z(), 1);
            assertEquals(stood.get(0).x(), stood.get(k).x(), 1);
        }
        final double middle = stood.getFirst().x();
        assertEquals(Barrier.WIDE + 400 + 0, middle, 1);
        assertTrue(stood.stream().map(Stood::number).distinct().count() > stood.size() / 2, "not all alike");
        assertEquals(stood, stood(roads(800, false)));
    }

    @Test
    void noneWithoutRoomOrUnderARoadThatPassesOver() {
        assertEquals(List.of(), stood(roads(150, false)));
        final List<Stood> all = stood(roads(800, false));
        final List<Stood> open = stood(roads(800, true));
        assertTrue(open.size() < all.size());
        assertTrue(open.stream().allMatch(tree -> Math.abs(tree.z() - FAR / 2) > CROWN));
        assertTrue(open.containsAll(all.stream().filter(tree -> Math.abs(tree.z() - FAR / 2) > 2 * CROWN).toList()));
    }

    private List<Stood> stood(final Roads roads) {
        return roads.tiles().stream().flatMap(tile -> new Sheets(roads, tile).trees().stream())
                .sorted((a, b) -> Double.compare(a.z(), b.z())).toList();
    }

    /** Two ways, so much ground between their barriers; and over the middle of them, if there is, a bridge. */
    private Roads roads(final double gap, final boolean bridge) {
        final List<Road> roads = new ArrayList<>(List.of(road("there", new Pose(0, 0, 0, 0)),
                road("back", new Pose(gap + 2 * Barrier.WIDE, FAR, 0, 180))));
        final List<Separation> over = new ArrayList<>();
        if (bridge) {
            roads.add(road("over", new Pose(-FAR / 2, FAR / 2, HIGH, 90)));
            over.add(new Separation("one", "over", "there", new Given.Derived<>(), new Given.Derived<>()));
            over.add(new Separation("two", "over", "back", new Given.Derived<>(), new Given.Derived<>()));
        }
        return new Roads(new Layout(new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), roads, List.of(),
                List.of(), over, List.of()), new Standards(List.of(new CommonStandard()))),
                new Furnishing(new Furnishing().linings(), new Defaults<>(new SectionValues<>(),
                        Map.of("there", new ByCarrier<>(LINED)), List.of(), new CommonDefaults().paddings())));
    }

    private Road road(final String name, final Pose at) {
        return new Road(name, new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), new Given.Derived<>(),
                new Given.Derived<>(), new Strips(List.of(new Strip.Lane("one", Strip.Way.WITH)), 1),
                new End.Placed(at), new End.Free(), List.of(new Section(FAR, List.of(new Laid(350)))), List.of(),
                List.of());
    }
}
