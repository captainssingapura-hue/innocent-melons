package melons.innocent.ropeways.machine;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A ropeway on a made-up hillside: its towers, its loop, and its carriers' places by the rule of speed. */
class RopewayTest {

    /** A hillside climbing one in four to the north, with a knoll 18 m high half way up it. */
    private final DoubleBinaryOperator hill = (across, along) -> along * 0.25 + 1_800 * Math.exp(-Math.pow((along
            - 30_000) / 6_000, 2));

    private Ropeway on(final Lift lift) {
        return new Ropeway(lift, new Spot(0, 0, 0), new Spot(0, 0, 60_000), hill);
    }

    @Test
    void towersKeepEveryCarrierClearOfTheLandAllAlongTheLine() {
        for (final Lift lift : List.of(new Lifts().fixedChair(), new Lifts().detachableChair(), new Lifts()
                .gondola())) {
            final Line line = on(lift).line();
            final List<Line.Tower> towers = line.towers();
            assertTrue(towers.size() >= 4 && towers.size() < 40, "towers: " + towers.size());
            for (double far = towers.getFirst().far(); far <= towers.getLast().far(); far += 100) {
                assertTrue(line.rope(far) - lift.hangs() - line.ground(far).up() >= lift.clear() - 1, lift.kind()
                        + " clears the land " + far + " along");
            }
            // over the knoll a tower was added where the usual ones were not enough
            assertTrue(towers.size() > Math.round(55_000 / 7_000.0), "more than the usual towers");
        }
    }

    @Test
    void theLoopGoesUpOneSideRoundTheWheelAndDownTheOther() {
        final Lift lift = new Lifts().fixedChair();
        final Freedom.Follows course = on(lift).course();
        final double side = new Loop(on(lift).line()).sideLength();
        assertEquals(2 * side + Math.PI * lift.gauge(), course.length(), 0.01 * lift.gauge());
        // a quarter of the way up it is on the right of the line, three quarters round it is on the left
        assertEquals(lift.gauge() / 2, course.at(side / 2)[0].across(), 1);
        assertEquals(-lift.gauge() / 2, course.at(course.length() - side / 2)[0].across(), 1);
        assertTrue(course.at(side / 2)[1].along() > 0.99 && course.at(course.length() - side / 2)[1].along() < -0.99);
    }

    @Test
    void aFixedGripGoesOneSpeedAndItsCarriersAreEvenlyApart() {
        final Timetable timetable = on(new Lifts().fixedChair()).timetable();
        final Timetable.Reckoned reckoned = timetable.reckoned();
        assertEquals(timetable.whole() / 230, timetable.round(), 0.01);
        final double apart = timetable.whole() / reckoned.carriers();
        for (int carrier = 1; carrier < reckoned.carriers(); carrier++) {
            assertEquals(apart, reckoned.far(carrier, 77) - reckoned.far(carrier - 1, 77), 1);
        }
        assertEquals(230 * 6, apart, 30);
    }

    @Test
    void oneThatLetsGoCreepsThroughAStationAndNoTwoCarriersEverMeet() {
        for (final Lift lift : List.of(new Lifts().detachableChair(), new Lifts().gondola())) {
            final Timetable timetable = on(lift).timetable();
            final Timetable.Reckoned reckoned = timetable.reckoned();
            assertEquals(lift.slow(), timetable.speed(timetable.wheels()[0]), 1e-9);
            assertEquals(lift.fast(), timetable.speed(timetable.wheels()[0] + timetable.whole() / 4), 1e-9);
            double nearest = Double.MAX_VALUE;
            for (double seconds = 0; seconds < timetable.round(); seconds += 0.5) {
                for (int carrier = 0; carrier < reckoned.carriers(); carrier++) {
                    final double gap = reckoned.far((carrier + 1) % reckoned.carriers(), seconds) + (carrier + 1
                            == reckoned.carriers() ? -timetable.whole() : 0) - reckoned.far(carrier, seconds);
                    nearest = Math.min(nearest, (gap % timetable.whole() + timetable.whole()) % timetable.whole());
                }
            }
            // in a station they are as far apart as they come in time, at the station's speed
            assertEquals(lift.slow() * lift.every(), nearest, 0.1 * lift.slow() * lift.every());
            assertTrue(nearest >= 300, lift.kind() + ": carriers never nearer than 3 m: " + nearest);
            // once round is once round
            assertEquals(reckoned.far(2, 10) + timetable.whole(), reckoned.far(2, 10 + timetable.round()), 1e-6);
        }
    }

    @Test
    void toldToClearTheTreesItsTowersAreTallerAndToldToGoLessOftenItHasFewerCarriers() {
        final Lift usual = new Lifts().gondola();
        final Lift high = usual.cleared(2_500).every(30);
        final Line line = on(high).line();
        final List<Line.Tower> towers = line.towers();
        for (double far = towers.getFirst().far(); far <= towers.getLast().far(); far += 100) {
            assertTrue(line.rope(far) - high.hangs() - line.ground(far).up() >= 2_499, "25 m clear, " + far);
        }
        assertTrue(towers.stream().mapToDouble(Line.Tower::high).max().orElseThrow() > 2_900);
        // the first tower stands further out, the rope climbing to it no steeper than one in one or so
        assertTrue(towers.getFirst().far() - high.station() > 4_000, "the first tower: " + towers.getFirst().far());
        assertEquals(on(usual).timetable().carriers() * usual.every() / 30.0, on(high).timetable().carriers(), 3);
    }
}
