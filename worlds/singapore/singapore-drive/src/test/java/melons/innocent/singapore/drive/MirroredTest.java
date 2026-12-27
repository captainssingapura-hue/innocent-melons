package melons.innocent.singapore.drive;

import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Mirrored;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonDefaults;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.defaults.ByCarrier;
import melons.innocent.road.standard.defaults.Defaults;
import melons.innocent.road.standard.defaults.TypeDefaults;
import melons.innocent.road.tiles.Furnishing;
import melons.innocent.road.tiles.Key;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Sheet;
import melons.innocent.road.tiles.Sheets;
import melons.innocent.singapore.roads.RoadText;
import melons.innocent.singapore.roads.SingaporeDefaults;
import melons.innocent.singapore.roads.StatedText;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Nothing that builds roads takes for granted which side traffic keeps to: every expressway in a mirror, where it keeps
 * right, is built as the mirror shows it, each point of every sheet of every tile, and each tree.
 */
@Tag("slow")
class MirroredTest {

    /** How far a point may be from its image, in centimetres. */
    private static final double NEAR = 0.01;

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Network network = new RoadText().raised();
    private final Network mirrored = new Mirrored(network).network();

    /** What Singapore has between two ways, said of whoever keeps the common standard: both, so. */
    private record Like(CommonStandard standard, TypeDefaults<?, Padding> of)
            implements TypeDefaults<CommonRoad, Padding> {

        @Override
        public ByCarrier<Padding> of(final CommonRoad asked) {
            return said(of, asked);
        }

        private <A extends Requirement> ByCarrier<Padding> said(final TypeDefaults<A, Padding> by,
                                                                final Requirement asked) {
            return by.of(by.standard().knows().cast(asked));
        }
    }

    /** The places there are, found by which small cube each is in, and each taken once. */
    private record Places(Map<List<Long>, List<Sheet.Point>> cubes) {

        void add(final Sheet.Point point) {
            cubes.computeIfAbsent(cube(point, 0, 0, 0), cube -> new ArrayList<>()).add(point);
        }

        private List<Long> cube(final Sheet.Point point, final int x, final int y, final int z) {
            return List.of((long) Math.floor(point.x() + x * NEAR), (long) Math.floor(point.y() + y * NEAR),
                    (long) Math.floor(point.z() + z * NEAR));
        }

        boolean taken(final Sheet.Point point) {
            for (int k = 0; k < 27; k++) {
                final List<Sheet.Point> there = cubes.get(cube(point, k % 3 - 1, k / 3 % 3 - 1, k / 9 - 1));
                if (there != null && there.removeIf(new Once(point)::is)) {
                    return true;
                }
            }
            return false;
        }
    }

    /** Whether a place is as good as {@code point}: said of one of them, and of no more. */
    private static final class Once {

        private final Sheet.Point point;
        private boolean found;

        Once(final Sheet.Point point) {
            this.point = point;
        }

        boolean is(final Sheet.Point other) {
            final boolean same = !found && Math.abs(other.x() - point.x()) <= NEAR
                    && Math.abs(other.y() - point.y()) <= NEAR && Math.abs(other.z() - point.z()) <= NEAR;
            found |= same;
            return same;
        }
    }

    // known to fail: a sheet of the mirrored network is not the mirror of its own
    @Tag("failing")
    @Test
    void builtAsTheMirrorShowsIt() {
        assertEquals(List.of(), new Soundness(standards).faults(mirrored));
        final Roads roads = roads(network);
        final Roads others = roads(mirrored);
        long points = 0;
        long trees = 0;
        for (final Key tile : roads.tiles()) {
            final Key across = new Key(-tile.across() - 1, tile.along());
            final Sheets one = new Sheets(roads, tile);
            final Sheets other = new Sheets(others, across);
            final List<Sheet> sheets = sheets(one);
            for (int k = 0; k < sheets.size(); k++) {
                final String said = "sheet " + k + " of " + tile;
                final Places places = new Places(new HashMap<>());
                // a tile's own frame begins at its near left corner, and so at the mirrored one's right
                sheets(other).get(k).points().forEach(point -> places.add(new Sheet.Point(Key.SIDE - point.x(),
                        point.y(), point.z())));
                assertEquals(sheets.get(k).points().size(), sheets(other).get(k).points().size(), said);
                assertTrue(sheets.get(k).points().stream().allMatch(places::taken), said);
                points += sheets.get(k).points().size();
            }
            assertEquals(one.trees().stream().map(tree -> Math.round(tree.z())).sorted().toList(), other.trees()
                    .stream().map(tree -> Math.round(tree.z())).sorted().toList());
            trees += one.trees().size();
        }
        assertTrue(points > 9_000_000 && trees > 6_000, points + " points and " + trees + " trees");
    }

    private List<Sheet> sheets(final Sheets sheets) {
        return Stream.concat(Stream.of(sheets.surface(), sheets.lines(), sheets.concrete(), sheets.metal(),
                sheets.earth(), sheets.lamps(), sheets.flowers()), sheets.lined().stream()).toList();
    }

    private Roads roads(final Network of) {
        final SingaporeDefaults defaults = new SingaporeDefaults();
        return new Roads(new Layout(of, standards), new Furnishing(new StatedText().linings(), new Defaults<>(
                new SectionValues<>(), Map.of(), List.of(new Like(new CommonStandard(), defaults.paddings().types()
                        .getFirst())), new CommonDefaults().paddings())));
    }
}
