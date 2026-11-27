package melons.innocent.core.whole;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.State;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.tick.Ticker;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Shapes;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A walker in the air, in a world: it asks no surface, and all that comes of what is round it comes of what the
 * core finds it met. Hopping at a box too high to step up and too low to clear, its feet never pass into the
 * box's side further under its top than a step, from however far and however it hops. Jumping high enough it
 * comes down on the box's top. Walking off a table it falls and comes down on the ground. And under a beam it
 * rises no further than its head allows.
 */
class AloftTest {

    private static final String SOMEONE = "someone";
    private static final String BOX = "the box";
    /** How far under a top a walker in the air may clip it and still be let onto it: its step. */
    private static final double STEP = 20;

    private final Facts dry = new Facts() {
        @Override
        public Node material(final String provider, final Spot spot) {
            return new Shapes.Box();
        }

        @Override
        public Node condition(final String provider, final Spot spot) {
            return new Conditions.Dry();
        }
    };
    private final Dispatcher dispatcher = new Dispatcher(new Core<>(new Loose()), new Walks(), dry);
    private final Turn unturned = new Turn(new Spot(0, 1, 0), 0);

    /** A world with one thing in it, its middle there, and the walker at {@code feet} facing ahead. */
    private Whole world(final Walker walker, final Box box, final Spot middle, final Spot feet) {
        final State things = new State(new Ground(), new Ticker()).stood(new Rigid(BOX, box, 600, true),
                new Placed(middle, unturned));
        return new Whole(things).walked(walker, new Standing(feet, 0));
    }

    private Whole ticked(final Whole whole, final Wish wish) {
        return dispatcher.ticked(whole, new Asking(new Asked(), Map.of(SOMEONE, wish))).whole();
    }

    @Test
    void hoppingAtABoxTooLowToClearItItsFeetNeverPassIntoItsSide() {
        int tried = 0;
        for (final boolean run : new boolean[] {false, true}) {
            for (int from = 60; from <= 400; from += 20) {
                for (final int held : new int[] {1, 20, 45, 90}) {
                    Whole whole = world(new Walker(SOMEONE), new Box(30, 30, 30), new Spot(0, 15, 300),
                            new Spot(0, 0, 300 - from));
                    for (int tick = 0; tick < 360; tick++) {
                        whole = ticked(whole, new Wish(tick < held + 90 ? 1 : 0, 0, 0, run, tick < held));
                        final Spot feet = whole.standings().get(SOMEONE).feet();
                        assertTrue(Math.abs(feet.along() - 300) >= 14.9 || feet.up() >= 30 - STEP, "from " + from
                                + ", held " + held + (run ? ", at a run" : "") + ": its feet inside it, at " + feet);
                    }
                    tried++;
                }
            }
        }
        assertEquals(144, tried);
    }

    @Test
    void jumpingHighEnoughItComesDownOnTheBoxesTop() {
        Whole whole = world(new Walker(SOMEONE).jumping(450), new Box(60, 30, 60), new Spot(0, 15, 300),
                new Spot(0, 0, 150));
        boolean stood = false;
        for (int tick = 0; tick < 240 && !stood; tick++) {
            whole = ticked(whole, new Wish(tick < 150 ? 1 : 0, 0, 0, false, tick < 84));
            stood = whole.standings().get(SOMEONE).on().equals(Optional.of(BOX));
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertTrue(stood, "it came down on the box: " + now.feet());
        assertEquals(30, now.feet().up(), 0.05, "its feet on the top, to what counts as touching");
    }

    @Test
    void walkingOffATableItFallsAndComesDownOnTheGround() {
        Whole whole = world(new Walker(SOMEONE), new Box(200, 100, 200), new Spot(0, 50, 0), new Spot(0, 100, 0));
        double fastest = 0;
        for (int tick = 0; tick < 300; tick++) {
            whole = ticked(whole, new Wish(tick < 200 ? 1 : 0, 0, 0, false, false));
            fastest = Math.min(fastest, whole.standings().get(SOMEONE).going().up());
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertEquals(Optional.of("the ground"), now.on());
        assertEquals(0, now.feet().up(), 1e-9, "down on the ground");
        assertTrue(now.feet().along() > 100, "beyond the table: " + now.feet());
        assertTrue(fastest < -300, "having fallen a metre: " + fastest);
    }

    @Test
    void underABeamItRisesNoFurtherThanItsHeadAllows() {
        final Walker walker = new Walker(SOMEONE);
        // the beam's underside twenty centimetres over its head
        Whole whole = world(walker, new Box(400, 20, 400), new Spot(0, walker.tall() + 30, 0), new Spot(0, 0, 0));
        double highest = 0;
        for (int tick = 0; tick < 300; tick++) {
            whole = ticked(whole, new Wish(0, 0, 0, false, tick < 90));
            highest = Math.max(highest, whole.standings().get(SOMEONE).feet().up());
        }
        assertEquals(20, highest, 0.5, "to the beam and no further");
        assertEquals(Optional.of("the ground"), whole.standings().get(SOMEONE).on(), "and down again");
    }
}
