package melons.innocent.worlds.catalogue;

import com.example.fxsuite.catalogue.Catalogue;
import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.existence.Existence;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.util.List;
import java.util.stream.Stream;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.working.Operated;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Everything there is, catalogued: nothing wrong with it, and each thing giving whatever it says it gives. */
class TheCatalogueTest {

    private final Catalogue catalogue = new TheCatalogue().catalogue();

    @Test
    void nothingWrongWithIt() {
        assertEquals(List.of(), catalogue.problems(new Existence().trees()));
    }

    /** Slow: every one of them made. */
    @Tag("slow")
    @TestFactory
    Stream<DynamicTest> whateverAThingSaysItGivesIsHad() {
        return catalogue.entries().stream().map(entry -> DynamicTest.dynamicTest(entry.name(), () -> had(entry)));
    }

    private void had(final Entry entry) {
        entry.gives().forEach((what, given) -> assertNotNull(given.had(), entry.name() + ", " + what.said()));
        entry.given(Gives.SOLID, Umbrella.class).ifPresent(solid -> assertEquals(entry.gives()
                .containsKey(Gives.STATES), worked(solid), "it has states where some part of it is worked, and only there"));
    }

    /** Whether {@code umbrella} or any part of it is worked, as a door is, or a pane that may be crushed. */
    private boolean worked(final Umbrella umbrella) {
        return umbrella instanceof Operated || umbrella.parts(umbrella.bounds()).stream()
                .anyMatch(name -> worked(umbrella.part(name).umbrella()));
    }
}
