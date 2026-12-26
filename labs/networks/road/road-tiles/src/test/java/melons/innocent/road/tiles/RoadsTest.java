package melons.innocent.road.tiles;

import melons.innocent.road.core.Grade;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A level road and one that climbs in a bend and passes over it: what is under a wheel is there all along each, as
 * high as its line; there is none off it; under the upper the lower is still found; no pier stands on the lower; and
 * a tile made twice is the same.
 */
class RoadsTest {

    private final Layout layout = layout(List.of(new Separation("high over low", "high", "low",
            new Given.Derived<>(), new Given.Derived<>())));
    private final Roads roads = new Roads(layout);

    /** It is not decided here which of the two is over the other. */
    @Test
    void notBuiltWhereSomethingIsLeftToDecide() {
        assertTrue(assertThrows(IllegalArgumentException.class, () -> new Roads(layout(List.of()))).getMessage()
                .contains("which of the two is over is not said"));
    }

    @Test
    void underAWheelAllAlongEachAndNotOffIt() {
        for (final Alignment line : layout.lines().values()) {
            for (double s = 10; s < line.road().length() - 10; s += 137) {
                final Row row = roads.row(line.road().road().name(), s);
                for (final double u : new double[] {row.left() + 5, -300, row.edge() - 5}) {
                    assertEquals(row.up(), top(row.x(u), row.z(u), row.up() + 50), 3, line.road().road().name() + s);
                }
                assertTrue(Double.isNaN(piece(row, row.left() - 60)), "off it at " + s);
            }
        }
    }

    @Test
    void theLowerFoundUnderTheUpperAndNoPierOnIt() {
        assertEquals(Roads.PAVED, top(-200, 300, 200), 1);
        assertTrue(top(-200, 300, 2_000) > 900);
        final Key tile = new Key(0, 0);
        for (final Key near : List.of(tile, new Key(-1, -1), new Key(0, -1), new Key(-1, 0))) {
            final Sheet concrete = new Sheets(roads, near).concrete();
            assertFalse(concrete.points().stream().anyMatch(p -> p.y() < 1 && Math.abs(p.z() + near.z() - 350) < 350
                    && Math.abs(p.x() + near.x()) < 2_000), "something stands on the lower road");
        }
    }

    @Test
    void aTileMadeTwiceTheSame() {
        final Key busy = roads.tiles().stream().max(Comparator.comparingInt(key -> roads.in(key).size()))
                .orElseThrow();
        final Sheets one = new Sheets(roads, busy);
        final Sheets other = new Sheets(new Roads(layout), busy);
        assertTrue(one.surface().triangles() > 20);
        assertEquals(one.surface().points(), other.surface().points());
        assertEquals(one.lines().points(), other.lines().points());
        assertEquals(one.concrete().corners(), other.concrete().corners());
    }

    private Layout layout(final List<Separation> over) {
        return new Layout(new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), List.of(
                road("low", new Pose(-60_000, 0, 0, 90), List.of(section(120_000, 0, new Bend.Straight()))),
                road("high", new Pose(100, -40_000, 0, 0), List.of(section(20_000, 5, new Bend.Straight()),
                        section(40_000, 0, new Bend.Straight()), section(30_000, -2,
                                new Bend.Curve(40_000, Side.RIGHT))))),
                List.of(), List.of(), over, List.of()), new Standards(List.of(new CommonStandard())));
    }

    /** The highest surface at a place no higher than {@code limit}. */
    private double top(final double x, final double z, final double limit) {
        return roads.near(x, z, 0).stream().mapToDouble(stretch -> roads.piece(stretch).top(x, z))
                .filter(top -> top <= limit).max().orElse(Double.NaN);
    }

    private double piece(final Row row, final double u) {
        return roads.near(row.x(u), row.z(u), 0).stream().mapToDouble(stretch -> roads.piece(stretch).top(row.x(u),
                row.z(u))).filter(top -> Math.abs(top - row.up()) < 50).findFirst().orElse(Double.NaN);
    }

    private Section section(final double length, final double slope, final Bend bend) {
        return new Section(length, List.of(new Laid(350), new Laid(350))).rising(new Grade(slope)).bending(bend);
    }

    private Road road(final String name, final Pose start, final List<Section> sections) {
        return new Road(name, new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), new Given.Derived<>(),
                new Given.Derived<>(), new Strips(List.of(new Strip.Lane("one", Strip.Way.WITH),
                        new Strip.Lane("two", Strip.Way.WITH)), 2), new End.Placed(start), new End.Free(), sections,
                List.of(), List.of());
    }
}
