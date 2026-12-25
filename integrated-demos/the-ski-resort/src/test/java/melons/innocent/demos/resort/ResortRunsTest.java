package melons.innocent.demos.resort;

import melons.innocent.road.runs.SkiArea;
import melons.innocent.road.standard.ski.SkiRun;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The resort's ski area as designed: nothing wrong with it by itself, every joint put somewhere on the sheet, and the
 * stretches runs share built to the easier of them.
 */
class ResortRunsTest {

    private final SkiArea area = new ResortRuns().area();

    @Test
    void nothingIsWrongWithItAndEveryJointIsOnTheSheet() {
        assertEquals(List.of(), area.problems());
        assertEquals(List.of(), new ResortRuns().sketch().missing(area));
        assertEquals(27, area.runs().size());
        assertEquals(9, area.lifts().size());
    }

    @Test
    void theStretchUnderThePeakThatAnIntermediateRunSharesIsBuiltAsIntermediate() {
        assertEquals(new SkiRun.Piste(SkiRun.Grade.INTERMEDIATE), area.asked("大将军顶").orElseThrow());
        assertEquals(new SkiRun.Piste(SkiRun.Grade.ADVANCED), area.asked("大将军上").orElseThrow());
        assertEquals(new SkiRun.Park(), area.asked("三将军公园段").orElseThrow());
    }

    @Test
    void theMarshalsStationIsAFootAndTheLadysRunComesDownToIt() {
        assertEquals(melons.innocent.road.runs.Joint.Kind.FOOT, area.joint("帅索站").orElseThrow().kind());
        assertEquals("帅索站", area.stretch("淑女下").orElseThrow().to());
        assertEquals("白虎索顶", area.stretch("隧道上").orElseThrow().from());
        assertEquals("淑女索顶", area.lifts().stream().filter(lift -> lift.name().equals("淑女索")).findFirst()
                .orElseThrow().to());
    }
}
