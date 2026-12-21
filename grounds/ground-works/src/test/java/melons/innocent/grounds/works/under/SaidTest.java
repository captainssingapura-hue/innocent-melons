package melons.innocent.grounds.works.under;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Whether a line that is written is read as it says, however it is spaced, and refused in words where it is wrong. */
class SaidTest {

    @Test
    void aLineIsReadFromItsBeginningToItsEnd() {
        final Said line = new Said("supports  0.5\t120   The road, where  it forks ");
        assertEquals("supports", line.word());
        assertEquals(new Part("The road, where  it forks", 0.5, 120), line.part());
        assertFalse(line.more());
        line.ended();
        assertEquals(List.of(54.0, 68.0, 82.0), new Said(" 54.00  68.00 82").numbers());
        assertTrue(new Said("right").right());
        assertFalse(new Said("left").right());
    }

    @Test
    void whatIsWrongIsSaidWithTheLineItIsOn() {
        assertEquals("a number, and not x: 1 x", refused(() -> new Said("1 x").numbers()));
        assertEquals("something more is to be said: 1", refused(() -> new Said("1").side()));
        assertEquals("left or right, and not up: up", refused(() -> new Said("up").right()));
        assertEquals("no more is to be said than that, and there is 2 3: 1 2 3", refused(() -> {
            final Said line = new Said("1 2 3");
            line.number();
            line.ended();
        }));
        assertEquals("nothing is said of an earthwork: how deep it is", refused(() -> new EarthworkText().read(
                "# one\n\nearthwork a bank\nsupports 0 10 a road\nleft 0  1 1  1 1\nright 0  1 1  1 1\n")));
        assertEquals("said twice of a bridge: slab 0.4", refused(() -> new BridgeText().read("slab 0.3\nslab 0.4")));
        assertEquals("not said of a bridge: deck 3", refused(() -> new BridgeText().read("bridge a bridge\ndeck 3")));
    }

    private String refused(final Runnable read) {
        return assertThrows(IllegalArgumentException.class, read::run).getMessage();
    }
}
