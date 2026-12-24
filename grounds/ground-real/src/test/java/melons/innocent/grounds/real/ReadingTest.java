package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a map answered is read piece by piece, however it is spaced, and what is not as it should be gives nothing. */
class ReadingTest {

    @Test
    void piecesAndNumbersArePassedWhateverRoomIsBetweenThem() {
        final Reading here = new Reading("{\"lat\" :\n\t-33.95 , \"lon\":107.7}", 1);
        assertTrue(here.passes("\"lat\"", ":"));
        assertEquals(Optional.of("-33.95"), here.number());
        assertTrue(here.passes(",", "\"lon\"", ":"));
        assertEquals(Optional.of("107.7"), here.number());
        assertEquals(Optional.empty(), here.number(), "a bracket is no number");
        assertTrue(here.passes("}"));
        assertFalse(here.passes("}"), "it is at its end");
    }

    @Test
    void whatIsQuotedGoesToTheQuoteThatIsNotEscaped() {
        final Reading here = new Reading(" \"a \\\"lake\\\" \\\\\" more", 0);
        assertEquals(Optional.of("a \\\"lake\\\" \\\\"), here.quoted(), "as it is written, escapes and all");
        assertTrue(here.passes("more"));
        assertEquals(Optional.empty(), new Reading("\"never closed\\\"", 0).quoted());
        assertEquals(Optional.empty(), new Reading("lake", 0).quoted());
    }
}
