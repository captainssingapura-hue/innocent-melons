package melons.innocent.grounds.stated;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is worked out later: of what was said last, one at a time, and where it is dear only once that has stood. */
class LaterTest {

    /** What waits to be done on another thread, done here when the test says. */
    private final Deque<Runnable> waiting = new ArrayDeque<>();
    private final List<Integer> worked = new ArrayList<>();

    private Later<Integer, String> later(final double still) {
        return new Later<>(waiting::add, said -> {
            worked.add(said);
            return "of " + said;
        }, still);
    }

    @Test
    void whatWasSaidMeanwhileAndIsNotAnyMoreIsNeverWorkedOut() {
        final Later<Integer, String> later = later(0);

        later.asked(1, 0);
        later.asked(2, 0);
        later.asked(3, 0);
        waiting.remove().run();

        assertEquals(Optional.of("of 1"), later.asked(3, 0));
        waiting.remove().run();
        assertEquals(Optional.of("of 3"), later.asked(3, 0));
        assertEquals(List.of(1, 3), worked);
        assertFalse(later.busy());
    }

    @Test
    void whatIsWorkedOutIsHandedOverOnce() {
        final Later<Integer, String> later = later(0);

        later.asked(1, 0);
        waiting.remove().run();

        assertEquals(Optional.of("of 1"), later.asked(1, 0));
        assertEquals(Optional.empty(), later.asked(1, 0));
        assertTrue(waiting.isEmpty(), "and is not worked out again");
    }

    @Test
    void whatIsDearWaitsTillTheSameHasStoodAWhile() {
        final Later<Integer, String> later = later(1);

        later.asked(1, 0);
        later.asked(2, 0.9);
        later.asked(2, 1.5);
        assertTrue(waiting.isEmpty(), "it was still being changed");
        assertTrue(later.busy());

        later.asked(2, 2);
        assertEquals(1, waiting.size());
    }
}
