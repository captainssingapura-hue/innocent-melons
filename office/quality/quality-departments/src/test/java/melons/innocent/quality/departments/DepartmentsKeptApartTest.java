package melons.innocent.quality.departments;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * No module uses one its department may not, but where one did when the rule came; and of those, none that has stopped
 * is still let off. What a module uses is what its pom says it does, for its code or for its tests.
 */
class DepartmentsKeptApartTest {

    private final Modules modules = new Modules();
    private final List<String> letOff = new LetOff().lines();

    @Test
    void nothingNewUsesWhatItMayNot() {
        assertEquals(List.of(), modules.againstTheRules().stream().filter(line -> !letOff.contains(line)).toList(),
                "what is needed by both is to go down to a facility, or what needs both up to the sites or the worlds");
    }

    @Test
    void nothingIsLetOffThatHasStopped() {
        final List<String> still = modules.againstTheRules();
        assertEquals(List.of(), letOff.stream().filter(line -> !still.contains(line)).toList(),
                "take these off the list");
    }

    /** Nothing here is built on what is made in another repository of ours, nor on what is made in none any more. */
    @Test
    void whatIsUsedOfOursIsBuiltHere() {
        assertEquals(List.of(), modules.builtElsewhere());
    }

    @Test
    void everyFolderIsLookedIn() {
        assertEquals(Set.of(Folder.values()), modules.all().stream().map(one -> one.department().folder()).collect(
                Collectors.toSet()));
    }
}
