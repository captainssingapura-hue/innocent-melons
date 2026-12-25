package melons.innocent.road.standard.ski;

import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Settling;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The standard ski runs are built to: one beside the common standard for roads, found for whoever has none of their
 * own; answering for every class of run it knows; a harder run steeper, faster and narrower; and a run flat across on a
 * straight and turned into a bend.
 */
class SkiStandardTest {

    private final SkiStandard ski = new SkiStandard();
    private final Authority resort = new Authority("a resort", Optional.of(CommonStandard.ANYONE), Side.RIGHT);
    private final Standards standards = new Standards(List.of(new CommonStandard(), ski));

    @Test
    void itStandsBesideTheRoadsStandardAndEachAnswersForItsOwnClasses() {
        final Governed governed = new Governed(resort, Year.of(2026));
        final SkiRun run = new SkiRun.Piste(SkiRun.Grade.INTERMEDIATE);
        final CommonRoad lane = new CommonRoad.Lane(CommonRoad.Lane.Speed.KMH_30);
        assertEquals(ski.rules(run), standards.rules(run, governed).orElseThrow());
        assertEquals(new CommonStandard().rules(lane), standards.rules(lane, governed).orElseThrow());
    }

    @Test
    void itAnswersForEveryClassItKnows() {
        assertEquals(7, ski.every().size());
        assertEquals(7, ski.every().stream().distinct().count());
        for (final SkiRun asked : ski.every()) {
            final Rules rules = ski.rules(asked);
            assertEquals(asked.speed(), rules.motion().speed());
            assertTrue(ski.least(asked) < rules.falls().steepest(), asked + " may be skied and is not too steep");
            assertTrue(rules.limits().land().or(0.0) > ski.wide(asked), asked + " has land for its banks");
            assertEquals("packed snow", rules.built().driven().layers().getLast().of(), asked.toString());
        }
    }

    @Test
    void aHarderPisteIsSteeperFasterAndNoWider() {
        final SkiRun.Grade[] grades = SkiRun.Grade.values();
        for (int harder = 1; harder < grades.length; harder++) {
            final SkiRun easy = new SkiRun.Piste(grades[harder - 1]);
            final SkiRun hard = new SkiRun.Piste(grades[harder]);
            assertTrue(ski.rules(hard).falls().steepest() > ski.rules(easy).falls().steepest(), hard.toString());
            assertTrue(hard.speed() > easy.speed(), hard.toString());
            assertTrue(ski.wide(hard) <= ski.wide(easy), hard.toString());
            assertTrue(ski.least(hard) > ski.least(easy), hard.toString());
        }
    }

    @Test
    void aTrackIsNarrowAndGentleEnoughForAnOldRoad() {
        final SkiRun track = new SkiRun.Track();
        assertTrue(ski.wide(track) <= 1_000);
        assertTrue(ski.rules(track).falls().steepest() <= 12);
        assertEquals(1, ski.rules(track).built().driven().layers().size());
    }

    @Test
    void aRunIsFlatAcrossOnAStraightAndTurnedIntoABend() {
        final Settling settling = new Settling(ski.rules(new SkiRun.Piste(SkiRun.Grade.EASY)));
        assertEquals(0, Math.abs(settling.carriageway(true, 0)));
        assertEquals(0, Math.abs(settling.carriageway(false, 0)));
        // a bend 30 m round, to the right: all of it falls to the right, no more than the standard's banking
        final double banked = settling.carriageway(true, 1.0 / 3_000);
        assertTrue(banked > 0 && banked <= 8, "banked " + banked);
        assertEquals(banked, settling.carriageway(false, 1.0 / 3_000));
        // an easy piste at 30 km/h banked 8 % turns no tighter than some 19 m
        assertEquals(1_860, ski.rules(new SkiRun.Piste(SkiRun.Grade.EASY)).motion().tightest(8), 40);
    }
}
