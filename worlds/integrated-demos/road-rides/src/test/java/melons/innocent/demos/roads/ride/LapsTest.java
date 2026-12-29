package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.works.Course;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Laps round a course of three gates: a triangle's corners, its line across the way north at the first. */
class LapsTest {

    private static final double STEP = 0.1;

    /** Its line is from ten west to ten east of the middle; the others are gone through going east, then south. */
    private final Course course = new Course("a triangle", List.of(gate(-10, 0, 10, 0), gate(50, 110, 50, 90), gate(110,
            50, 90, 50)));
    private Laps laps = new Laps(course);
    private Spot at = new Spot(0, 0, -5);

    private Course.Gate gate(final double leftX, final double leftZ, final double rightX, final double rightZ) {
        return new Course.Gate(new Spot(leftX * 100, 0, leftZ * 100), new Spot(rightX * 100, 0, rightZ * 100));
    }

    /** Straight on to a spot, at ten metres a second. */
    private void to(final double x, final double z) {
        final Spot to = new Spot(x, 0, z);
        final int steps = (int) Math.round(to.minus(at).length() / (10 * STEP));
        final Spot from = at;
        for (int k = 1; k <= steps; k++) {
            final Spot next = from.plus(to.minus(from).times((double) k / steps));
            laps = laps.stepped(at, next, STEP);
            at = next;
        }
    }

    /** All the way round, from five metres before the line to five metres before it. */
    private void round() {
        to(0, 100);
        to(100, 100);
        to(100, -5);
        to(0, -5);
    }

    @Test
    void aLapIsFromTheLineRoundToTheLineAndItsTimeIsFinerThanAStep() {
        round();
        assertEquals(Optional.empty(), laps.last());
        // the first half of a step is before the line
        at = new Spot(0, 0, -0.35);
        to(0, 9.65);
        assertEquals(1, laps.done());
        // 5 m less to the line at first, then 105, 100, 105 and 100, and of the last step 0.35 of a metre
        assertEquals((100 + 100 + 105 + 100 + 0.35) / 10, laps.last().orElseThrow(), 1e-9);
        assertEquals(laps.last(), laps.best());
    }

    @Test
    void theBestIsTheShortestAndTheLastTheLast() {
        round();
        round();
        final double first = laps.last().orElseThrow();
        to(0, 100);
        to(0, 130);
        to(0, 100);
        to(100, 100);
        to(100, -5);
        to(0, -5);
        to(0, 5);
        assertEquals(3, laps.done());
        assertEquals(first + 6, laps.last().orElseThrow(), 1e-6);
        assertEquals(first, laps.best().orElseThrow(), 1e-6);
    }

    @Test
    void whoeverComesBackAShorterWayHasGoneRoundNoneAndBeginsAgain() {
        to(0, 20);
        to(20, 20);
        to(20, -5);
        to(0, -5);
        to(0, 10);
        assertEquals(0, laps.done());
        assertEquals(1, laps.going().orElseThrow(), 1e-6);
    }

    @Test
    void whoeverGoesTheOtherWayRoundOrBackOverTheLineHasBegunNone() {
        to(0, 5);
        to(0, -5);
        assertTrue(laps.going().isEmpty());
        to(100, -5);
        to(100, 100);
        to(0, 100);
        to(0, -5);
        assertTrue(laps.going().isEmpty());
        assertEquals(0, laps.done());
    }

    @Test
    void oneSetDownElsewhereBeginsAgainAtTheLineAndItsTimesStay() {
        round();
        round();
        to(0, 5);
        final Optional<Double> best = laps.best();
        to(0, 100);
        to(100, 100);
        to(100, 20);
        laps = laps.broken();
        at = new Spot(0, 0, -5);
        to(0, 5);
        assertEquals(2, laps.done());
        assertEquals(best, laps.best());
        assertEquals(0.5, laps.going().orElseThrow(), 1e-6);
    }

    @Test
    void aTimeIsToldInMinutesAndHundredths() {
        final Laps one = new Laps(course, Optional.of(65.254), 1, 2, Optional.of(119.999), Optional.of(9.5));
        assertEquals("Lap 3  1:05.25", one.now());
        assertEquals(List.of("Last  2:00.00", "Best  0:09.50"), one.gone());
    }
}
