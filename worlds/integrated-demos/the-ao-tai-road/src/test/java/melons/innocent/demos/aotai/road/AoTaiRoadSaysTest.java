package melons.innocent.demos.aotai.road;

import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Saying;
import melons.innocent.grounds.works.Undrawn;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * All on the ridge with its road says what it is made of, and it is what is seen there. Passed over where the elevation
 * files have not been fetched.
 */
@Tag("slow")
class AoTaiRoadSaysTest {

    @Test
    void nothingThatIsStoodOnSaysNothingWhatIsSaidIsWhatIsSeenAndNoBankIsInTheOpenAndNotDrawn() {
        Assumptions.assumeTrue(new KeptLand(new Place("aotai")).had(), "the ridge's leaves have not been filled");
        final Composed composed = new Composed(new AoTaiRoadBase().base());
        final Saying saying = new Saying(composed);
        assertEquals(List.of(), saying.nothing());
        assertEquals(List.of(), saying.otherwise(2_000));
        assertEquals(List.of(), new Undrawn(composed).all());
    }
}
