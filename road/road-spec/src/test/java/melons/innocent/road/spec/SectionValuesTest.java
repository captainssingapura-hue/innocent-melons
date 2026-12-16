package melons.innocent.road.spec;

import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Something said of sections of a road, and of nothing else: found where it is said, nothing where it is not, and wrong
 * of a road that is not there, past the end of one, or said twice.
 */
class SectionValuesTest {

    private final Road road = new Road("road", new Requirement() { }, new Given.Derived<>(), new Given.Derived<>(),
            new Strips(List.of(new Strip.Lane("lane", Strip.Way.WITH)), 1), new End.Placed(new Pose(0, 0, 0, 0)),
            new End.Free(), List.of(new Section(100_000, List.of(new Laid(350)))), List.of(), List.of());
    private final Network network = new Network(new Governed(new Authority("anyone", Optional.empty(), Side.LEFT),
            Year.of(2026)), List.of(road), List.of(), List.of(), List.of());

    @Test
    void saidWhereItIsAndNowhereElse() {
        final SectionValues<Elevation> said = values(said("road", 20_000, 30_000, new Elevation.Absolute(-2_000)),
                said("road", 50_000, 60_000, new Elevation.Relative(Elevation.Level.SEABED, -1_400)));
        assertEquals(Optional.empty(), said.at("road", 10_000));
        assertEquals(Optional.of(new Elevation.Absolute(-2_000)), said.at("road", 25_000));
        assertEquals(Optional.of(new Elevation.Relative(Elevation.Level.SEABED, -1_400)), said.at("road", 60_000));
        assertEquals(Optional.empty(), said.at("another", 25_000));
        assertEquals(List.of(), said.problems(network));
        assertEquals(List.of(), new SectionValues<Elevation>().problems(network));
    }

    @Test
    void wrongOfNoRoadOrPastItsEndOrTwice() {
        final Elevation up = new Elevation.Absolute(0);
        assertEquals(1, values(said("another", 0, 10, up)).problems(network).size());
        assertEquals(1, values(said("road", 90_000, 110_000, up)).problems(network).size());
        assertEquals(1, values(said("road", 0, 20_000, up), said("road", 10_000, 30_000, up)).problems(network).size());
        assertEquals(List.of(), values(said("road", 0, 20_000, up), said("road", 20_000, 30_000, up))
                .problems(network));
    }

    @Test
    void aSectionRunsOn() {
        assertThrows(IllegalArgumentException.class, () -> new RoadSection("road", 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new RoadSection("", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Elevation.Absolute(Double.NaN));
    }

    @SafeVarargs
    private SectionValues<Elevation> values(final SectionValues.Said<Elevation>... said) {
        return new SectionValues<>(List.of(said));
    }

    private SectionValues.Said<Elevation> said(final String road, final double from, final double to,
                                               final Elevation value) {
        return new SectionValues.Said<>(new RoadSection(road, from, to), value);
    }
}
