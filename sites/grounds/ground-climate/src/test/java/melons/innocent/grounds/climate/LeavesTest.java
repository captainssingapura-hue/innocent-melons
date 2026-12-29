package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** What is said over a land holds a value and does nothing. */
class LeavesTest {

    private final Here here = new Here();

    @Test
    void whatIsSaidReadsNothing() {
        final Map<Attribute, Slot> leaves = new HashMap<>(new Season().all());
        leaves.putAll(new Weather().all());
        leaves.putAll(new Shift().all());
        assertEquals(4, leaves.size());
        leaves.put(here.location(), here.all().get(here.location()));
        leaves.put(here.said(), here.all().get(here.said()));
        leaves.forEach((leaf, slot) -> assertFalse(slot.source() instanceof Source.Derived, leaf.toString()));
    }

    /** With nothing to draw, build or play by, none of it can come to do any of that. */
    @Test
    void theGraphIsAllThatIsKnownHere() throws IOException {
        final List<String> used = Files.readAllLines(Path.of("pom.xml")).stream().map(String::strip).dropWhile(line ->
                !line.equals("<dependencies>")).filter(line -> line.startsWith("<artifactId>")).toList();
        assertEquals(Set.of("<artifactId>core</artifactId>", "<artifactId>core-attributes</artifactId>",
                "<artifactId>junit-jupiter</artifactId>"), used.stream().collect(Collectors.toSet()));
    }

    @Test
    void thePlanIsSound() {
        assertEquals(List.of(), new Working(here).plan().problems());
    }
}
