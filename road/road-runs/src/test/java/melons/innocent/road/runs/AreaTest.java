package melons.innocent.road.runs;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An area marked on the Earth: what is within it, how much ground it takes, and where its middle is. */
class AreaTest {

    private final Area square = new Area("a platform", Optional.of("the top"), List.of(new Area.Corner(42.000, 127.000),
            new Area.Corner(42.001, 127.000), new Area.Corner(42.001, 127.001), new Area.Corner(42.000, 127.001)));

    @Test
    void whatIsWithinItAndWhatIsNot() {
        assertTrue(square.holds(42.0005, 127.0005));
        assertFalse(square.holds(42.0015, 127.0005));
        assertFalse(square.holds(42.0005, 126.9995));
    }

    @Test
    void itsGroundAndItsMiddle() {
        assertEquals(111.0 * 83.0, square.squareMetres(111_000, 83_000), 1e-3);
        assertEquals(42.0005, square.middle().north(), 1e-9);
        assertEquals(127.0005, square.middle().east(), 1e-9);
    }
}
