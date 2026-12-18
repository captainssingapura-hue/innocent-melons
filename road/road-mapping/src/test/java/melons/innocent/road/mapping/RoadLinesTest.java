package melons.innocent.road.mapping;

import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A spec written out and read back is the same: a slope stated, level where a line says none, or left to be derived;
 * and how high a section begins or ends, where that is said.
 */
class RoadLinesTest {

    private final RoadLines lines = new RoadLines("a test", new Governed(new Authority("anyone", Optional.of(
            CommonStandard.ANYONE), Side.RIGHT), Year.of(2026)));

    @Test
    void slopesAndHeightsAsSaid() {
        final Network read = lines.raised(List.of(
                "road\tover\texpressway KMH_80\t3\tat 0 0 90\tfree",
                "section\t10000\t0\t3",
                "section\t10000\t0\t3\t~\t~\t600",
                "section\t10000\t0\t3\t1.5",
                "section\t10000\t0\t3\t~\t650\t~",
                "end"));
        final List<Section> sections = read.road("over").orElseThrow().sections();
        assertEquals(new Given.Stated<>(new Grade(0)), sections.get(0).slope());
        assertEquals(new Given.Derived<>(), sections.get(1).slope());
        assertEquals(new Given.Stated<>(new Elevation(600)), sections.get(1).end());
        assertEquals(new Given.Derived<>(), sections.get(1).start());
        assertEquals(new Given.Stated<>(new Grade(1.5)), sections.get(2).slope());
        assertEquals(new Given.Stated<>(new Elevation(650)), sections.get(3).start());
        assertEquals(read.roads(), lines.raised(lines.written(read)).roads());
    }
}
