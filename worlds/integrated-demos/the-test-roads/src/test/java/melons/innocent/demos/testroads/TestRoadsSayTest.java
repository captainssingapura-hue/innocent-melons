package melons.innocent.demos.testroads;

import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Saying;
import melons.innocent.grounds.works.Undrawn;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** All on the test roads' map says what it is made of, and it is what is seen there. */
@Tag("slow")
class TestRoadsSayTest {

    private final Composed composed = new Composed(new TestRoadsBase().base());
    private final Saying saying = new Saying(composed);

    @Test
    void nothingThatIsStoodOnSaysNothingAndWhatIsSaidIsWhatIsSeen() {
        assertEquals(List.of(), saying.nothing());
        assertEquals(List.of(), saying.otherwise(1_000));
    }

    @Test
    void nothingOfItsBanksIsInTheOpenAndNotDrawn() {
        assertEquals(List.of(), new Undrawn(composed).all());
    }
}
