package melons.innocent.workspace.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A layout written and read again is the same one, and what is no layout is as nothing kept. */
class WrittenTest {

    private final Layout layout = new Layout(new Split(true, 0.62, new Pane("Launch", "The light", "Place").showing(
            "The light"), new Split(false, 0.7, new Pane("Timing"), new Pane("Keys")))).apart("Keys", new Stand(-1200,
            40, 420, 700)).split("The light", false);

    @Test
    void itIsTheSameReadAgain() {
        assertEquals(Optional.of(layout), new Written(new Written(layout).lines()).layout());
        final Layout empty = new Layout(new Pane());
        assertEquals(Optional.of(empty), new Written(new Written(empty).lines()).layout());
    }

    @Test
    void whatIsNoLayoutIsAsNothingKept() {
        final List<String> lines = new Written(layout).lines();
        for (int cut = 0; cut < lines.size(); cut++) {
            final Optional<Layout> read = new Written(lines.subList(0, cut)).layout();
            // cut just before its second window, what is left is a layout of one
            assertEquals(cut == lines.size() - 3, read.isPresent(), "cut to " + cut + " lines");
        }
        assertEquals(Optional.empty(), new Written(List.of("layout 1", "window", "pane 1 0", "Keys")).layout());
        assertEquals(Optional.empty(), new Written(List.of("spread 1", "window", "pane 0 0")).layout());
    }
}
