package melons.innocent.road.runs;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A run specified as it follows the land. */
class FollowedTest {

    @Test
    void aRunGoingNorthHasItsLeftToTheWestAndIsAsLongAsItsPlacesAreApart() {
        final List<Followed.At> along = new ArrayList<>();
        for (int at = 0; at <= 10; at++) {
            along.add(new Followed.At(at % 2 == 0 ? 0 : 4, at * 10, 30 + (at % 2) * 10, true));
        }
        final Followed run = new Followed("a run", along);
        assertEquals(-1, new Followed("straight", List.of(new Followed.At(0, 0, 30, true), new Followed.At(0, 50, 30,
                true))).left(0)[0], 1e-9);
        final Followed evened = run.evened(2, 3);
        assertEquals(11, evened.along().size());
        assertTrue(evened.length() < run.length(), "evened, it wanders less");
        assertEquals(35, evened.along().get(5).wide(), 2.5);
    }
}
