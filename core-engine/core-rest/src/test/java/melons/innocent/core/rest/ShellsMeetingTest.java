package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.sheet.Banked;
import melons.innocent.core.sheet.Straight;
import melons.innocent.core.sheet.Swept;
import melons.innocent.core.tick.Ticker;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A shell as the thing with room that it is: a level deck four metres across and ten long, a metre up and thirty
 * centimetres thick. A box standing upright that comes in over its edge is pushed back square from the edge; one
 * whose foot dips into its top is pushed up; one whose head comes up into its underside is pushed down; one clear
 * of it, over it, under it or beside it, meets nothing; and one that leans meets nothing yet. Whoever looks from
 * one spot to another is told where the deck stands between.
 */
class ShellsMeetingTest {

    private final Touching touching = new Touching();
    private final Shell deck = new Shell(new Swept(new Straight(new Spot(0, 100, 0), 0, 1_000), new Banked(200)),
            30);
    private final Placed stands = new Placed(new Spot(0, 0, 0));
    /** Someone's bulk: as wide as a walker and as tall as one is over a step. */
    private final Box box = new Box(64, 168, 64);

    private List<Touch> met(final Spot middle) {
        return touching.met(box, new Placed(middle), "the deck", deck, stands);
    }

    @Test
    void comeInOverItsEdgeABoxIsPushedBackSquareFromTheEdge() {
        // seven centimetres in over its left edge, the deck at its chest
        final Touch touch = met(new Spot(-225, 104, 500)).getFirst();
        assertEquals(0, touch.pushes().minus(new Spot(-1, 0, 0)).length(), 1e-9);
        assertEquals(7, touch.deep(), 1e-9);
        assertEquals("the deck", touch.on());
        // and over its near end, turned as it came
        final Touch end = touching.met(box, new Placed(new Spot(0, 104, -27), new Turn(new Spot(0, 1, 0), 0.6)),
                "the deck", deck, stands).getFirst();
        assertEquals(0, end.pushes().minus(new Spot(0, 0, -1)).length(), 1e-9, "square from the edge it crossed");
    }

    @Test
    void aBoxWhoseFootDipsIntoItsTopIsPushedUpAndOneWhoseHeadComesIntoItsUndersideDown() {
        final Touch up = met(new Spot(0, 97 + 84, 500)).getFirst();
        assertEquals(0, up.pushes().minus(new Spot(0, 1, 0)).length(), 1e-9);
        assertEquals(3, up.deep(), 1e-9);
        final Touch down = met(new Spot(0, 72 - 84, 500)).getFirst();
        assertEquals(0, down.pushes().minus(new Spot(0, -1, 0)).length(), 1e-9);
        assertEquals(2, down.deep(), 1e-9);
    }

    @Test
    void aBoxClearOfItMeetsNothingAndNeitherDoesOneThatLeans() {
        assertTrue(met(new Spot(0, 100.01 + 84, 500)).isEmpty(), "standing on its top");
        assertTrue(met(new Spot(0, 69.99 - 84, 500)).isEmpty(), "its head just under the underside");
        assertTrue(met(new Spot(-232.5, 104, 500)).isEmpty(), "beside it");
        assertTrue(touching.met(box, new Placed(new Spot(0, 104, 500), new Turn(new Spot(1, 0, 0), 0.5)),
                "the deck", deck, stands).isEmpty(), "leaning, it is not looked for yet");
    }

    @Test
    void whoeverLooksFromOneSpotToAnotherIsToldWhereTheDeckStandsBetween() {
        final Sight sight = new Sight(new State(new Ground(), new Ticker())
                .stood(new Rigid("the deck", deck, 2_400), stands));
        // from twenty centimetres up to two metres twenty: the underside is a quarter of the way
        assertEquals(0.25, sight.clear(new Spot(0, 20, 500), new Spot(0, 220, 500)), 0.03);
        assertEquals(1, sight.clear(new Spot(0, 20, 500), new Spot(150, 60, 900)), 0, "under it all the way");
        assertEquals(1, sight.clear(new Spot(-300, 20, 500), new Spot(-300, 220, 500)), 0, "beside it");
        assertEquals(0, sight.clear(new Spot(0, 85, 500), new Spot(0, 220, 500)), 0, "from inside it");
    }
}
