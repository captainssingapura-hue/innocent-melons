package melons.innocent.road.tiles;

import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Lining;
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
import melons.innocent.road.standard.defaults.Defaults;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A road 10 m under the ground, 1 km long and in a tunnel but for its ends: lined on both walls where that is said and
 * it is in the tunnel, between the heights that are said; and otherwise as it was built, the rest of it being the same
 * lined or not.
 */
class LinedTest {

    private static final double UP = -1_000;
    private static final double FROM = 20_000;
    private static final double TO = 80_000;
    private static final Lining.Course LOW = new Lining.Course(200, 300, "#e8e8e2", 0.5);
    private static final Lining.Course BAND = new Lining.Course(20, 150, "#2266aa", 0.5);
    /** Higher than the tunnel is: no more of it is there than there is wall. */
    private static final Lining.Course HIGH = new Lining.Course(600, 300, "#ffffff", 0);

    private final Layout layout = new Layout(new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)),
            List.of(new Road("under", new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), new Given.Derived<>(),
                    new Given.Derived<>(), new Strips(List.of(new Strip.Lane("one", Strip.Way.WITH),
                            new Strip.Lane("two", Strip.Way.WITH)), 2), new End.Placed(new Pose(0, 0, UP, 0)),
                    new End.Free(), List.of(new Section(100_000, List.of(new Laid(350), new Laid(350)))), List.of(),
                    List.of(new Stretch(FROM, TO, new Carrier.Tunnel())))), List.of(), List.of(), List.of(), List.of()),
            new Standards(List.of(new CommonStandard())));

    @Test
    void onBothWallsWhereItIsSaidAndInTheTunnel() {
        // said from before the tunnel to half way through it
        final Roads roads = lined("under", 10_000, 50_000, LOW, BAND);
        assertEquals(List.of(LOW, BAND), roads.furnished().courses());
        double area = 0;
        for (final Key tile : roads.tiles()) {
            final Sheet low = new Sheets(roads, tile).lined().getFirst();
            assertEquals(low.points().size(), low.laid().size());
            for (final Sheet.Point point : low.points()) {
                final double s = point.z() + tile.z();
                assertTrue(s > FROM - 5 && s < 50_000 + 500, "lined at " + s);
                final double over = point.y() - UP - Roads.PAVED;
                assertTrue(over > 94 && over < 296, "lined so high: " + over);
            }
            area += area(low);
        }
        assertEquals(2 * 30_000.0 * LOW.high(), area, 2 * 600 * LOW.high());
    }

    @Test
    void noHigherThanTheWallAndNowhereElse() {
        final Roads high = lined("under", 0, 100_000, HIGH);
        final Roads plain = new Roads(layout);
        for (final Key tile : plain.tiles()) {
            final Sheets lined = new Sheets(high, tile);
            assertTrue(lined.lined().getFirst().points().stream().allMatch(point -> point.y() <= UP + Roads.PAVED
                    + Shared.INSIDE + 1e-6));
            final Sheets bare = new Sheets(plain, tile);
            assertEquals(List.of(), bare.lined());
            assertEquals(bare.concrete().points(), lined.concrete().points());
        }
        assertThrows(IllegalArgumentException.class, () -> lined("another", 0, 100_000, LOW));
    }

    private Roads lined(final String road, final double from, final double to, final Lining.Course... courses) {
        return new Roads(layout, new Furnishing(new Defaults<>(new SectionValues<>(List.of(new SectionValues.Said<>(
                new RoadSection(road, from, to), Optional.of(new Lining("lining", 95, List.of(courses)))))), Map.of(),
                List.of(), new CommonDefaults().linings())));
    }

    private double area(final Sheet sheet) {
        double area = 0;
        for (int k = 0; k < sheet.corners().size(); k += 3) {
            final Sheet.Point a = sheet.points().get(sheet.corners().get(k));
            final Sheet.Point cross = sheet.points().get(sheet.corners().get(k + 1)).minus(a).cross(
                    sheet.points().get(sheet.corners().get(k + 2)).minus(a));
            area += Math.sqrt(cross.dot(cross)) / 2;
        }
        return area;
    }
}
