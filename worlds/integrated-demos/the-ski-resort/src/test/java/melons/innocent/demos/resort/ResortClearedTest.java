package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Open;
import melons.innocent.road.runs.Followed;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** No tree is left on a known run or on open ground, and the woods beside them stand. */
class ResortClearedTest {

    /** A hundred metres square of woods, all but the tile in its south-west corner. */
    private Open woods() {
        final boolean[] open = new boolean[50 * 50];
        open[0] = true;
        return new Open(0, 0, 2, 50, 50, open);
    }

    private Open cleared(final Followed.At... along) {
        return new ResortCleared(woods(), List.of(new Followed("a run", List.of(along)))).ground();
    }

    @Test
    void aRunIsClearOverItsWholeWidthAndTheWoodsBesideItStand() {
        final Open ground = cleared(new Followed.At(50, 80, 20, true), new Followed.At(50, 20, 20, true));
        assertTrue(ground.at(50, 50) && ground.at(42, 50) && ground.at(58, 50), "from edge to edge");
        assertFalse(ground.at(37, 50) || ground.at(63, 50), "and no further");
        assertFalse(ground.at(50, 95), "nor past its top");
        assertTrue(ground.at(1, 1), "what was open is open still");
    }

    @Test
    void aRunThatWidensIsClearedAsItWidens() {
        final Open ground = cleared(new Followed.At(50, 80, 10, true), new Followed.At(50, 20, 40, true));
        assertFalse(ground.at(61, 77), "narrow at its top");
        assertTrue(ground.at(61, 25), "wide at its foot");
    }

    @Test
    void aRunThatGoesPastTheViewsIsClearedAsFarAsTheyReach() {
        final Open ground = cleared(new Followed.At(90, 50, 20, true), new Followed.At(140, 50, 20, true));
        assertTrue(ground.at(99, 50));
        assertFalse(ground.at(101, 50));
    }
}
