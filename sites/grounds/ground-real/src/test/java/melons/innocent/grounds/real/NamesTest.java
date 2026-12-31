package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Summits;
import melons.innocent.grounds.leaves.NamedPeak;
import melons.innocent.grounds.walk.Naming;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the map answers is read peak by peak, a name taken only where it can be written in Latin capitals; and a
 * summit found on the land is named by the peak of the map that fits it best, each peak naming one summit.
 */
class NamesTest {

    private final Place place = new Place("everest");
    private final String answered = "{\"elements\":[{\"type\":\"node\",\"id\":1,\"lat\":27.9881,\"lon\":86.9250,"
            + "\"tags\":{\"ele\":\"8848.86\",\"name\":\"\\u0938\\u0917\\u0930\",\"name:en\":\"Mount Everest\","
            + "\"natural\":\"peak\"}},{\"type\": \"node\", \"id\": 2, \"lat\": 27.9617, \"lon\": 86.9330, \"tags\": {"
            + "\"ele\": \"8516 m\", \"name\": \"Lhotse\"}},{\"type\":\"node\",\"id\":3,\"lat\":28.0,\"lon\":86.8,"
            + "\"tags\":{\"name\":\"\\u592a\\u767d\\u6881\"}},{\"type\":\"node\",\"id\":4,\"lat\":28.01,\"lon\":86.81,"
            + "\"tags\":{\"name\":\"Pic d'\\u00c9t\\u00e9\"}}]}";

    @Test
    void eachNodeIsAPeakWithItsHeightAndANameOnlyWhereOneCanBeWrittenInLatinCapitals() {
        final List<NamedPeak> peaks = new Names(place).read(answered);
        assertEquals(4, peaks.size());
        assertEquals("MOUNT EVEREST", peaks.get(0).latin());
        assertEquals(8848.86, peaks.get(0).metres().orElseThrow(), 1e-9);
        assertEquals("LHOTSE", peaks.get(1).latin());
        assertEquals(8516, peaks.get(1).metres().orElseThrow(), 1e-9);
        assertEquals("", peaks.get(2).latin(), "a name in another script is no name here");
        assertTrue(peaks.get(2).metres().isEmpty());
        assertEquals("PIC D ETE", peaks.get(3).latin(), "accents dropped");
        assertEquals(List.of("\u0938\u0917\u0930", "Lhotse", "\u592a\u767d\u6881", "Pic d'\u00c9t\u00e9"), peaks
                .stream().map(NamedPeak::written).toList(), "as it is written there");
    }

    @Test
    void aSummitIsNamedByThePeakThatFitsItBestAndAPeakNamesOneSummitOnly() {
        final Matched matched = new Matched(place, new Names(place).read(answered), 3_000);
        // the land's own summit, a little off where the map has Everest and a hundred metres lower
        final Optional<Naming.Name> everest = matched.of(new Summits.Summit(8_000, 5_000, 573_600));
        assertEquals("MOUNT EVEREST", everest.orElseThrow().name());
        assertEquals(8848.86, everest.orElseThrow().metres().orElseThrow(), 1e-9);
        assertTrue(matched.of(new Summits.Summit(-8_000, 2_000, 560_000)).isEmpty(), "Everest is taken already");
        assertTrue(matched.of(new Summits.Summit(1_000_000, 1_000_000, 300_000)).isEmpty(), "nothing is near");
    }
}
