package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.works.Course;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A map with two courses, each of one gate across the way north: the first at nought, the second at a hundred. */
class TimedTest {

    private Timed timed = new Timed(List.of(course("one", 0), course("other", 100)));

    private Course course(final String name, final double along) {
        return new Course(name, List.of(new Course.Gate(new Spot(-1_000, 0, along * 100), new Spot(1_000, 0, along
                * 100))));
    }

    private void step(final double from, final double to) {
        timed = timed.stepped(new Spot(0, 0, from), new Spot(0, 0, to), 1);
    }

    private String shown() {
        return timed.shown().orElseThrow().course().name();
    }

    @Test
    void theOneShownIsTheOneWhoseLineWasGoneOverLast() {
        step(-20, -10);
        assertTrue(timed.shown().isEmpty());
        step(-10, 10);
        assertEquals("one", shown());
        step(10, 90);
        assertEquals("one", shown());
        step(90, 110);
        assertEquals("other", shown());
        step(110, 120);
        assertEquals("other", shown());
    }

    @Test
    void theOthersGoOnBeingTimed() {
        step(-10, 10);
        step(90, 110);
        assertEquals(1.5, timed.all().getFirst().going().orElseThrow(), 1e-9);
        assertEquals(0.5, timed.all().getLast().going().orElseThrow(), 1e-9);
    }

    @Test
    void oneSetDownElsewhereIsOnNoLapOfAnyAndIsToldOfEach() {
        step(-10, 10);
        step(90, 110);
        timed = timed.broken();
        assertTrue(timed.shown().isEmpty());
        assertEquals(List.of("Round one: Lap begins at the line", "Round other: Lap begins at the line"), timed
                .said());
    }
}
