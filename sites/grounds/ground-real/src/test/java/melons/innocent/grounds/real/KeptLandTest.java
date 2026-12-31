package melons.innocent.grounds.real;

import melons.innocent.grounds.kept.KeptLeaves;
import melons.innocent.grounds.leaves.LandLeaves;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A land is opened from the leaves kept of it, or it is said why not and what is to be done. */
class KeptLandTest {

    private static final String CACHE = "leaves.cache";
    private static final String FILLED_BY = "the-leaves exec:java";

    private final LandLeaves leaves = new MadeUp().leaves();
    private final Place place = new Place(leaves);

    @TempDir
    private Path folder;
    private String before;

    @BeforeEach
    void keptApart() {
        before = System.getProperty(CACHE);
        System.setProperty(CACHE, folder.toString());
    }

    @AfterEach
    void asItWas() {
        if (before == null) {
            System.clearProperty(CACHE);
        } else {
            System.setProperty(CACHE, before);
        }
    }

    @Test
    void whatIsKeptOfItIsWhatItIsOpenedFrom() {
        new KeptLeaves().keep(leaves);
        assertTrue(new KeptLand(place).had());
        assertEquals(leaves, new KeptLand(place).leaves());
    }

    @Test
    void whereNoneAreKeptItIsSaidHowTheyAreFilled() {
        assertFalse(new KeptLand(place).had());
        assertTrue(refused(place).contains(FILLED_BY));
    }

    @Test
    void thoseOfThePlaceAsItWasSaidBeforeAreRefused() {
        new KeptLeaves().keep(leaves);
        final Place moved = new Place(place.name(), place.north() + 0.01, place.east(), place.wide(), place.deep(),
                place.covering());
        assertTrue(refused(moved).contains(FILLED_BY));
    }

    @Test
    void thoseThatAreNotToBeReadAreRefused() throws IOException {
        new KeptLeaves().keep(leaves);
        Files.writeString(new KeptLeaves().of(place.name()).resolve("land.txt"), "something else\n");
        assertTrue(refused(place).contains(FILLED_BY));
    }

    private String refused(final Place asked) {
        return assertThrows(IllegalStateException.class, () -> new KeptLand(asked).leaves()).getMessage();
    }
}
