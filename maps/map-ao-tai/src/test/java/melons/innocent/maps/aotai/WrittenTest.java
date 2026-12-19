package melons.innocent.maps.aotai;

import melons.innocent.grounds.real.Names;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Peaks' names as the map answers them: in their own letters, with their heights where said, the nameless left out. */
class WrittenTest {

    @Test
    void namesAreKeptInTheirOwnLetters() {
        final String answered = """
                {"elements": [
                {"type": "node", "id": 1, "lat": 33.94, "lon": 107.42,
                  "tags": {"ele": "3476", "name": "鳌山", "name:en": "Aoshan", "natural": "peak"}},
                {"type": "node", "id": 2, "lat": 33.95, "lon": 107.50, "tags": {"natural": "peak"}},
                {"type": "node", "id": 3, "lat": 33.91, "lon": 107.61, "tags": {"name": "塔1", "ele": "high"}}
                ]}""";
        assertEquals(List.of(new Names.Peak(33.94, 107.42, "鳌山", OptionalDouble.of(3_476)),
                new Names.Peak(33.91, 107.61, "塔1", OptionalDouble.empty())), new Written(answered).peaks());
    }
}
