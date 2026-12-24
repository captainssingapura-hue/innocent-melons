package melons.innocent.grounds.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A name is read back as the words it was put together from, and one put together otherwise as other words. */
class WordsTest {

    @Test
    void aNameIsItsWordsInOrder() {
        assertEquals(List.of("tree", "-500", "12"), new Words("tree -500 12").all());
        assertEquals(List.of("house"), new Words("house").all());
    }

    @Test
    void anEmptyWordCountsButAtTheEnd() {
        assertEquals(List.of("tree", "", "12"), new Words("tree  12").all());
        assertEquals(List.of("", "tree"), new Words(" tree").all());
        assertEquals(List.of("tree", "12"), new Words("tree 12  ").all());
        assertEquals(List.of(), new Words("").all());
    }
}
