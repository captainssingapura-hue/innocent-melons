package melons.innocent.core.whole;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.ShapeImpl;
import melons.innocent.core.rest.State;
import melons.innocent.core.sheet.Round;
import melons.innocent.core.sheet.Straight;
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
 * A walker and solids laid along lines, in a world: shapes the core does not know and only asks. A ramp solid to
 * the ground is come onto from the ground before it, walked up, and walked off the top of into the air and down.
 * A parapet along its side stops whoever walks into it. A spiral in one piece is walked round for more than a
 * turn, the walker's feet on it all the way and over where they began; and standing on its first turn under its
 * second, a jump rises no further than the turn overhead allows.
 */
class LaidWalkTest {

    private static final String SOMEONE = "someone";
    private static final String RAMP = "the ramp";
    private static final String SPIRAL = "the spiral";
    /** How far out the spiral's line is, how much it climbs in a turn, and how deep its deck is. */
    private static final double OUT = 1_000;
    private static final double CLIMBS = 250;
    private static final double DEEP = 40;

    private final Facts dry = new Facts() {
        @Override
        public Node material(final String provider, final Spot spot) {
            return new Shapes.Swept();
        }

        @Override
        public Node condition(final String provider, final Spot spot) {
            return new Conditions.Dry();
        }
    };
    private final Dispatcher dispatcher = new Dispatcher(new Core<>(new Loose()), new Walks(), dry);
    private final Walker someone = new Walker(SOMEONE).reaching(0);
    private final Spot nowhere = new Spot(0, 0, 0);

    /** A thing that never moves, of {@code shape}, its frame the world's. */
    private State stood(final State things, final String name, final ShapeImpl<?> shape) {
        return things.stood(new Rigid(name, shape, 2_400, true), new Placed(nowhere));
    }

    /** A ramp from three metres ahead, ten metres long climbing 8%, four wide, solid to the ground. */
    private State ramped() {
        final Straight line = new Straight(new Spot(0, 0, 300), 0, 1_000, 0.08);
        final State things = stood(new State(new Ground(), new Ticker()), RAMP,
                new Laid(line, 0, 1_000, -200, 200, -30, 0).footed(0));
        return stood(things, "the parapet", new Laid(line, 0, 1_000, 150, 200, 0, 110));
    }

    private Whole ticked(final Whole whole, final Wish wish) {
        return dispatcher.ticked(whole, new Asking(new Asked(), Map.of(SOMEONE, wish))).whole();
    }

    @Test
    void aRampSolidToTheGroundIsComeOntoWalkedUpAndWalkedOffTheTopOf() {
        Whole whole = new Whole(ramped()).walked(someone, new Standing(nowhere, 0));
        boolean top = false;
        for (int tick = 0; tick < 600 && !top; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, false, false));
            final Standing now = whole.standings().get(SOMEONE);
            if (now.on().equals(Optional.of(RAMP))) {
                assertEquals(0.08 * (now.feet().along() - 300), now.feet().up(), 1e-6, "its feet on the ramp's top");
            }
            top = now.feet().along() > 1_250;
        }
        assertTrue(top, "it walked up it: " + whole.standings().get(SOMEONE).feet());
        assertEquals(Optional.of(RAMP), whole.standings().get(SOMEONE).on());
        double fastest = 0;
        for (int tick = 0; tick < 360; tick++) {
            whole = ticked(whole, new Wish(tick < 120 ? 1 : 0, 0, 0, false, false));
            fastest = Math.min(fastest, whole.standings().get(SOMEONE).going().up());
        }
        final Standing down = whole.standings().get(SOMEONE);
        assertEquals(Optional.of("the ground"), down.on(), "off its top and down: " + down.feet());
        assertEquals(0, down.feet().up(), 1e-9);
        assertTrue(down.feet().along() > 1_300 && fastest < -200, "having fallen from eighty centimetres");
    }

    @Test
    void aParapetAlongItsSideStopsWhoeverWalksIntoIt() {
        // on the ramp, half way up, facing its right side
        Whole whole = new Whole(ramped()).walked(someone, new Standing(new Spot(0, 40, 800), 90, nowhere,
                Optional.of(RAMP), 0));
        for (int tick = 0; tick < 360; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, false, false));
            final Standing now = whole.standings().get(SOMEONE);
            assertTrue(now.feet().across() < 150, "never into the parapet: " + now.feet());
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertTrue(now.feet().across() > 100, "but up against it: " + now.feet());
        assertEquals(Optional.of(RAMP), now.on());
    }

    @Test
    void walkingOnTheGroundUnderARampTowardItsLowEndItIsStoppedWhereTheDeckComesDownToItsHead() {
        // a ramp that is a slab, forty metres long from three metres ahead, its underside thirty under its top
        final Straight line = new Straight(new Spot(0, 0, 300), 0, 4_000, 0.08);
        final State things = stood(new State(new Ground(), new Ticker()), RAMP,
                new Laid(line, 0, 4_000, -200, 200, -30, 0));
        // under its high end, facing back toward its foot
        Whole whole = new Whole(things).walked(someone, new Standing(new Spot(0, 0, 3_600), 180));
        for (int tick = 0; tick < 900; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, false, false));
            final Standing now = whole.standings().get(SOMEONE);
            final double underside = 0.08 * (now.feet().along() - 300) - 30;
            assertTrue(now.feet().up() + someone.tall() <= underside + 0.5, "its head never in the deck: " + now.feet());
        }
        final Standing now = whole.standings().get(SOMEONE);
        // its head's leading edge, half its width before its middle, is what meets the underside
        final double stopped = 300 + (someone.tall() + 30) / 0.08 + someone.wide() / 2;
        assertEquals(stopped, now.feet().along(), 3, "stopped where the deck comes down to its head");
        assertEquals(Optional.of("the ground"), now.on());
    }

    /** A spiral turning right from straight ahead of the middle, two and a half turns, six metres wide. */
    private State spiralled() {
        final Round line = new Round(nowhere, OUT, 0, 2.5, CLIMBS);
        return stood(new State(new Ground(), new Ticker()), SPIRAL,
                new Laid(line, 0, line.length(), -300, 300, -DEEP, 0));
    }

    @Test
    void aSpiralInOnePieceIsWalkedRoundForMoreThanATurnItsFeetOnItAllTheWay() {
        // a little way onto it, heading as it does there: to the right, across
        final double began = 100;
        final double round = began / OUT;
        Whole whole = new Whole(spiralled()).walked(someone, new Standing(new Spot(OUT * Math.sin(round),
                CLIMBS * round / (2 * Math.PI), OUT * Math.cos(round)), Math.toDegrees(round) + 90, nowhere,
                Optional.of(SPIRAL), 0));
        // turning as the spiral turns: its pace over the spiral's radius, each tick
        final double turn = Math.toDegrees(someone.walks() / OUT) / 120;
        double far = began;
        for (int tick = 0; tick < 3_000; tick++) {
            whole = ticked(whole, new Wish(1, 0, turn, false, false));
            final Standing now = whole.standings().get(SOMEONE);
            assertEquals(Optional.of(SPIRAL), now.on(), "on it at tick " + tick + ": " + now.feet());
            final double out = Math.hypot(now.feet().across(), now.feet().along());
            far += now.going().length() / 120 * OUT / out;
            assertEquals(CLIMBS * far / (2 * Math.PI * OUT), now.feet().up(), 3, "on its top, so far round");
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertTrue(far > 1.2 * 2 * Math.PI * OUT, "more than a turn round: " + far);
        assertTrue(now.feet().up() > CLIMBS + 40, "over where it began: " + now.feet());
    }

    @Test
    void underItsNextTurnAJumpRisesNoFurtherThanTheTurnOverheadAllows() {
        // a quarter of the way round its first turn; the second passes two metres ten over it
        final double high = CLIMBS / 4;
        Whole whole = new Whole(spiralled()).walked(someone, new Standing(new Spot(OUT, high, 0), 180, nowhere,
                Optional.of(SPIRAL), 0));
        double highest = high;
        for (int tick = 0; tick < 300; tick++) {
            whole = ticked(whole, new Wish(0, 0, 0, false, tick < 90));
            highest = Math.max(highest, whole.standings().get(SOMEONE).feet().up());
        }
        // the underside climbs with the spiral, so the lower side of its head meets it first
        final double lower = someone.wide() / 2 * CLIMBS / (2 * Math.PI * OUT);
        assertEquals(high + CLIMBS - DEEP - someone.tall() - lower, highest, 0.5, "to the turn overhead");
        final Standing now = whole.standings().get(SOMEONE);
        assertEquals(Optional.of(SPIRAL), now.on(), "and down again on the turn it left");
        assertEquals(high, now.feet().up(), 1e-6);
    }
}
