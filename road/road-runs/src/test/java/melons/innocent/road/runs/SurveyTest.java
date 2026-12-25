package melons.innocent.road.runs;

import melons.innocent.road.standard.ski.SkiRun;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A line surveyed on a made-up land: a hillside falling one in five to the east, with a short cliff in it and a hump.
 * Its length, its heights and its falls are as the land has them, and a run held to its class is told when it is too
 * steep, too flat or climbs.
 */
class SurveyTest {

    private double land(final double east, final double north) {
        return 1_000 - 0.2 * east - (east > 500 && east < 520 ? (east - 500) * 2 : east >= 520 ? 40 : 0);
    }

    @Test
    void aLineDownAnEvenSlopeIsMeasuredAsItLies() {
        final Survey survey = new Survey(new double[] {0, 300, 400}, new double[] {0, 0, 0}, this::land);
        assertEquals(400, survey.length(), 1e-9);
        assertEquals(1_000, survey.top(), 1e-9);
        assertEquals(920, survey.foot(), 1e-9);
        assertEquals(20, survey.falls(), 1e-9);
        assertEquals(20, survey.steepest(60), 1e-6);
        assertEquals(0, survey.climbs(), 1e-9);
    }

    @Test
    void aRunIsHeldToItsClass() {
        final Survey even = new Survey(new double[] {0, 400}, new double[] {0, 0}, this::land);
        assertEquals(List.of(), new Held(new SkiRun.Piste(SkiRun.Grade.INTERMEDIATE)).problems(even));
        final List<String> novice = new Held(new SkiRun.Piste(SkiRun.Grade.NOVICE)).problems(even);
        assertEquals(1, novice.size());
        assertTrue(novice.getFirst().startsWith("falls 20% over its steepest 60 m"), novice.toString());
        final Survey cliffed = new Survey(new double[] {300, 700}, new double[] {0, 0}, this::land);
        assertTrue(cliffed.steepest(60) > 80, "the cliff: " + cliffed.steepest(60));
        final Survey level = new Survey(new double[] {0, 0}, new double[] {0, 400}, this::land);
        assertTrue(new Held(new SkiRun.Track()).problems(level).getFirst().startsWith("falls 0.0% from top to foot"));
        final Survey uphill = new Survey(new double[] {400, 0}, new double[] {0, 0}, this::land);
        assertTrue(new Held(new SkiRun.Track()).problems(uphill).contains("climbs 80 m on its way down"),
                new Held(new SkiRun.Track()).problems(uphill).toString());
    }
}
