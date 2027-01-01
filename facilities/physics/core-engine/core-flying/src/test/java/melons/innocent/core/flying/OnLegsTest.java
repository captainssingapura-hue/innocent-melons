package melons.innocent.core.flying;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Folds;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Turbine;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aeroplane on its three wheels, the third one before it, on level ground. */
class OnLegsTest {

    private static final int RATE = 120;
    private final Flying engine = new Flying();
    private boolean folding;
    private boolean countering;

    private Sheet sheet() {
        final Section plain = new Section(5.7, 0, 0.28, 0.009, 0);
        return new Sheet(new Weight(1_000, 1, 1_200, 1), new Carried.OnWings(List.of(new Wing(new Spot(0, 1.5, 0), new
                Spot(5, 1.5, 0), 1.5, 1.5, 0, plain, true, false, List.of()), new Wing(new Spot(0, 1.2, -5), new Spot(
                        1.6, 1.2, -5), 1, 1, 0, plain, true, true, List.of())), List.of(new Feathered(new Fan(new
                                Spot(0, 1.2, 2), new Spot(0, 0, 1), 0.95, 3, 0.4, 0, -1, 20, 2, 1_000), 0.7, 260)), new
                                        Airspeeds(25, 22, 32, 50, 70), new Flown(70, 1, 1, 5, 5, 0.3, 0.26, 0.49), new
                                                Turbine(1, 150_000, 150_000, 100), List.of(leg(-1.2, -0.5, false), leg(
                                                        1.2, -0.5, false), leg(0, 1.8, true))), Optional.of(new Power(
                                                                150_000, 0, 0.8, 0)), List.of(new
                                                                        Block(Block.Sort.CABIN, "cabin", 1.1, 0.6, 1.7,
                                                                                -4, 2)));
    }

    private Leg leg(final double across, final double along, final boolean steers) {
        final Leg leg = new Leg(new Spot(across, 0.2, along), 0.2, 0.08, 0.15, steers, !steers);
        if (countering && !steers) {
            return leg.countering(0.4);
        }
        return folding ? leg.folding(new Folds(new Spot(across, 0.9, along), new Spot(1, 0, 0), 1.5, 0.1)) : leg;
    }

    private Flight stands() {
        final Craft craft = new FromSheet(sheet()).craft();
        final Scene level = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e5, -1e3, -1e5), new
                Spot(1e5, 0, 1e5))), new Frame()).scene();
        final Round round = new Solids(level, new Spot(0, 0, 0), 500, "land"::equals, of -> new Hold(1, 0.1, 0.8, 0.1,
                0.012, 0));
        final Craft.Standing standing = craft.standing();
        return new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(0, standing.high()
                + 0.05, 0), standing.turned()), new Supply.Full(((Carried.OnWings) sheet().carried()).fed()).supply(),
                        9.81, round);
    }

    private Flight held(final Flight from, final Controls controls, final double seconds) {
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            now = engine.simulated(now, new Tick(k, RATE), List.of(controls)).state();
        }
        return now;
    }

    /** How far to the right it points, of where it stood. */
    private double turned(final Flight now) {
        return Math.atan2(now.ahead().across(), now.ahead().along());
    }

    private double pressed(final Flight now) {
        return now.rolls().stream().mapToDouble(Rolls::in).average().orElseThrow();
    }

    @Test
    void setDownItStandsStillOnAllItsWheels() {
        final Flight after = held(stands(), new Controls(), 4);
        assertEquals(1, after.over().up(), 1e-3);
        assertEquals(0, after.moves().goes().length(), 0.01);
        assertEquals(0, after.nought().up(), 0.02);
        assertEquals(0.08, pressed(after), 0.01);
    }

    @Test
    void withPowerItRollsAndBrakedItStopsStraightAhead() {
        final Flight rolls = held(stands(), new Controls(0, 0, 0, 0.6, 0, 0), 5);
        assertTrue(rolls.moves().goes().along() > 8 && rolls.rolls().getFirst().turns() > 40, () -> "going " + rolls
                .moves().goes());
        final Flight stops = held(rolls, new Controls(), 6);
        assertEquals(0, stops.moves().goes().length(), 0.05);
        assertTrue(Math.abs(stops.nought().across()) < 1.5, () -> "at " + stops.nought());
    }

    /** What is behind turned the other way in a sharp bend, it comes round sooner; going fast, it is left straight. */
    @Test
    void whatIsTurnedAgainstItsFrontWheelBringsItRoundSooner() {
        final Controls round = new Controls(0, 0, 0.9, 0.3, 0, 0);
        final double without = turned(held(stands(), round, 3));
        countering = true;
        final Flight turns = held(stands(), round, 3);
        assertTrue(turned(turns) > 1.1 * without, () -> turned(turns) + " to " + without);
        assertTrue(turns.rolls().getFirst().steered() < -0.05 && turns.rolls().getLast().steered() > 0.05);
        final Flight fast = held(held(stands(), new Controls(0, 0, 0, 0.8, 0, 0), 7), new Controls(0, 0, 0.5, 0.8, 0,
                0), 0.05);
        assertTrue(fast.moves().goes().along() > 9, () -> "going " + fast.moves().goes());
        assertEquals(0, fast.rolls().getFirst().steered(), 1e-9);
    }

    @Test
    void itsPedalsSteerItOnTheGround() {
        final Flight turns = held(held(stands(), new Controls(0, 0, 0, 0.5, 0, 0), 2), new Controls(0, 0, 0.3, 0.2, 0,
                0), 3);
        assertTrue(turns.ahead().across() > 0.4, () -> "to the right: " + turns.ahead());
        assertEquals(1, turns.over().up(), 0.01);
    }

    @Test
    void comeDownHardItsLegsGiveAndItStaysUpright() {
        final Flight set = stands();
        final Flight after = held(set.set(new Moves(set.moves().at().plus(new Spot(0, 0.4, 0)), set.moves().turned(),
                new Spot(0, -1.5, 20), new Spot(0, 0, 0)), set.supply(), 9.81, set.round()), new Controls(), 7);
        assertEquals(1, after.over().up(), 0.01);
        assertEquals(0, after.moves().goes().length(), 0.05);
    }

    @Test
    void itsLegsFoldedUnderItWhileItStandsItSettlesOnItsBelly() {
        folding = true;
        final Flight stands = held(stands(), new Controls(), 2);
        assertTrue(pressed(stands) > 0);
        final Flight down = held(stands, new Controls().legged(0), 3);
        assertEquals(0, pressed(down));
        assertTrue(down.nought().up() < stands.nought().up() - 0.2, "at " + down.nought().up());
    }
}
