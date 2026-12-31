package melons.innocent.maps.silverstone;

import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.MapChecks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.SectionId;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.race.RaceStandard;
import melons.innocent.road.standard.race.RaceTrack;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The circuit as it is written down against what is published of it, and against what any road round has to be. */
class SilverstoneCircuitTest {

    /** What a lap is, and how far apart its lowest and its highest are, as published, in metres. */
    private static final double LAP = 5_891;
    private static final double RISE = 11.3;
    /** What a road is eased into its bends over for whoever sits in it, which no racing circuit is. */
    private static final String EASED = "comes to its bend in";

    private final SilverstoneCircuit circuit = new SilverstoneCircuit();
    private final RoadMap map = circuit.map();
    private final MapWorks works = new MapWorks(map);

    private List<Pose> middle() {
        return works.works().values().stream().flatMap(one -> one.path(one.ways().getFirst(), 100).stream()).toList();
    }

    @Test
    void aLapIsAsLongAsItIsPublished() {
        final List<Pose> middle = middle();
        double length = 0;
        for (int k = 1; k < middle.size(); k++) {
            length += Math.hypot(middle.get(k).x() - middle.get(k - 1).x(), middle.get(k).z() - middle.get(k - 1).z());
        }
        assertEquals(LAP, length / 100, 15);
    }

    @Test
    void itRisesAndFallsAsMuchAsItIsPublished() {
        final double lowest = middle().stream().mapToDouble(Pose::up).min().orElseThrow();
        final double highest = middle().stream().mapToDouble(Pose::up).max().orElseThrow();
        assertEquals(RISE, (highest - lowest) / 100, 1);
        assertEquals(151, (highest + lowest) / 200, 7);
    }

    @Test
    void itComesRoundToWhereItBegan() {
        final MapWorks.Course lap = circuit.lap(works);
        assertEquals(map.sections().size(), lap.steps().size());
        final Works last = works.works().get(lap.steps().getLast().section());
        final End begins = works.works().get(lap.steps().getFirst().section()).in(Way.MAIN);
        final End ends = last.out(Way.MAIN);
        assertEquals(begins.at().x(), ends.at().x(), 0.02);
        assertEquals(begins.at().z(), ends.at().z(), 0.02);
        assertEquals(begins.at().up(), ends.at().up(), 0.02);
        assertEquals(0, Math.IEEEremainder(begins.at().heading() - ends.at().heading(), 360), 1e-3);
    }

    @Test
    void nothingIsWrongWithItButThatItsBendsAreNotEasedAsARoadsAre() {
        final RaceStandard standard = new RaceStandard();
        final List<String> found = new MapChecks(works, asked -> standard.rules((RaceTrack) asked)).found();
        assertEquals(List.of(), found.stream().filter(one -> !one.contains(EASED)).toList());
    }

    @Test
    void thereIsOneGroundworkUnderEachSectionAndNothingIsWithoutOne() {
        final List<String> sections = map.sections().stream().map(Owned::section).map(one -> new SectionId(one.name())
                .under()).toList();
        assertEquals(sections, circuit.works().stream().map(Supporting::name).toList());
        assertEquals(List.of(), circuit.laid(0).problems());
    }

    @Test
    void itIsNowhereMuchSteeperThanAsItIsRaced() {
        final List<Pose> middle = middle();
        double steepest = 0;
        for (int k = 20; k < middle.size(); k += 20) {
            final Pose from = middle.get(k - 20);
            final Pose to = middle.get(k);
            steepest = Math.max(steepest, Math.abs(to.up() - from.up()) / Math.hypot(to.x() - from.x(), to.z() - from
                    .z()));
        }
        assertTrue(steepest < 0.05, "as steep as " + steepest);
    }
}
