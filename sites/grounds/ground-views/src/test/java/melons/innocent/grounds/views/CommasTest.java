package melons.innocent.grounds.views;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Words cut at their commas: one missing between two is an empty part, and those missing at the end are none. */
class CommasTest {

    @Test
    void cutAtEachComma() {
        assertEquals(List.of("34.05", "107.5", "17z"), new Commas("34.05,107.5,17z").parts());
        assertEquals(List.of("all"), new Commas("all").parts());
    }

    @Test
    void oneMissingBetweenIsEmptyAndAtTheEndIsNone() {
        assertEquals(List.of("a", "", "b"), new Commas("a,,b").parts());
        assertEquals(List.of("a", "b"), new Commas("a,b,,").parts());
    }
}
