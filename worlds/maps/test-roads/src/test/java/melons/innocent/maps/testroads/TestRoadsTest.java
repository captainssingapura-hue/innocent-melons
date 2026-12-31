package melons.innocent.maps.testroads;

import melons.innocent.grounds.roads.finding.ByGroundwork;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.MapChecks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The roads and the groundworks that are written down for level land: one to one, and what is found there still. */
@Tag("slow")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TestRoadsTest {

    /** How far off the town's roads these may be, in centimetres: so finely are they written. */
    private static final double OFF = 0.1;

    private final TestRoads roads = new TestRoads();
    private final ByGroundwork.Cut cut = new Finding().cut();

    @Test
    void thereIsOneGroundworkUnderEachSection() {
        final RoadMap map = roads.map();
        assertEquals(map.sections().stream().map(one -> List.of(one.section().name())).toList(), roads.works().stream()
                .map(work -> work.supports().stream().map(part -> part.of()).toList()).toList());
        assertEquals(List.of(), roads.laid().problems());
    }

    @Test
    void whatIsWrittenIsWhatIsFound() throws IOException {
        final Map<String, List<String>> written = new LinkedHashMap<>();
        final Map<String, List<String>> found = new LinkedHashMap<>();
        for (final Map.Entry<String, String> one : new Finding().texts(cut).entrySet()) {
            found.put(one.getKey(), one.getValue().lines().toList());
            try (InputStream in = TestRoads.class.getResourceAsStream(one.getKey())) {
                written.put(one.getKey(), new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList());
            }
        }
        assertEquals(found, written);
    }

    @Test
    void theyLieWhereTheTownsRoadsDo() {
        final Map<String, Lengthwise> found = new LinkedHashMap<>();
        cut.map().sections().stream().map(Owned::section).forEach(one -> {
            if (one.works() instanceof Lengthwise works) {
                found.put(one.name(), works);
            }
        });
        for (final Owned one : roads.map().sections()) {
            if (one.section().works() instanceof Lengthwise read) {
                final Lengthwise was = found.get(one.section().name());
                final double far = Math.min(read.length(), was.length()) - 1;
                final List<List<Pose>> here = read.lines(1_000, 0, far);
                final List<List<Pose>> there = was.lines(1_000, 0, far);
                for (int line = 0; line < here.size(); line++) {
                    for (int k = 0; k < here.get(line).size(); k++) {
                        final Pose at = here.get(line).get(k);
                        final Pose is = there.get(line).get(k);
                        assertTrue(Math.hypot(at.x() - is.x(), at.z() - is.z()) < OFF && Math.abs(at.up() - is.up())
                                < OFF, () -> one.section().name() + " is at " + at + " and not at " + is);
                    }
                }
            }
        }
    }

    @Test
    void theyKeepToTheirStandardAndCanBeDriven() {
        final CommonStandard standard = new CommonStandard();
        final MapChecks checks = new MapChecks(new MapWorks(roads.map()), asked -> standard.rules((CommonRoad) asked));
        assertEquals(List.of(), checks.found());
        assertEquals(List.of(), checks.driven());
    }
}
