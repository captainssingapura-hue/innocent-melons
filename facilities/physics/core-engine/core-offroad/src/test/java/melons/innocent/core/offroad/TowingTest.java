package melons.innocent.core.offroad;

import melons.innocent.core.free.Moves;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Scene;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A vehicle and the trailer it draws: joined at one spot, and otherwise each on its own wheels. */
class TowingTest {

    private Driven coupled(final Scene scene, final double swung) {
        return new Driven(scene, Driven.hauler(), new Spot(0, 0.05, 0)).drawing(Driven.hauler(), Driven.trailer(),
                swung);
    }

    private Rough trailer(final Driven driven) {
        return driven.now().behind().orElseThrow().it();
    }

    private double swung(final Driven driven) {
        return Math.toDegrees(driven.now().behind().orElseThrow().swung(driven.now()));
    }

    /** How far what joins them has come apart. */
    private double apart(final Driven driven) {
        final Behind behind = driven.now().behind().orElseThrow();
        final Moves one = driven.now().moves();
        final Moves other = behind.it().moves();
        return one.at().plus(one.turned().turned(behind.by().ahead())).minus(other.at()).minus(other.turned()
                .turned(behind.by().behind())).length();
    }

    private double carries(final Rough one, final int from) {
        return one.wheels().stream().skip(from).mapToDouble(Wheel::load).sum();
    }

    @Test
    void standingTheOneAheadBearsSomeOfTheOther() {
        final Driven both = coupled(Driven.level(), 0).told(new Asked(), 4);
        final double borne = 0.28 * 12_000 * Driven.G;
        assertEquals(8_000 * Driven.G + borne, carries(both.now(), 0), 0.02 * 8_000 * Driven.G);
        assertEquals(12_000 * Driven.G - borne, carries(trailer(both), 0), 0.02 * 12_000 * Driven.G);
        assertTrue(carries(both.now(), 2) > 0.34 * 8_000 * Driven.G + 0.8 * borne, "nearly all of it on its back axle");
        assertEquals(1, both.now().over().up(), 1e-3);
        assertEquals(1, trailer(both).over().up(), 1e-3);
        assertEquals(0, both.now().moves().goes().length(), 0.01);
    }

    @Test
    void itFollowsAtOneSpotHoweverItIsPulled() {
        final Driven both = coupled(Driven.level(), 0).told(new Asked(), 1);
        for (final Asked asked : new Asked[] {new Asked(1, 0, 0, 0), new Asked(0.5, 0, 0.3, 0), new Asked(0, 1, 0, 0)})
                {
            both.told(asked, 4);
            assertTrue(apart(both) < 0.01, "apart " + apart(both));
        }
        assertEquals(0, trailer(both).moves().goes().length(), 0.05, "and stops with it");
        assertTrue(trailer(both).nought().along() > 20);
    }

    /** Its back wheels go round inside those ahead, which is why a corner is taken wide. */
    @Test
    void itCutsTheCornerThatItsTractorGoesRound() {
        final Driven both = coupled(Driven.level(), 0).told(new Asked(0.25, 0, 0, 0), 3).told(new Asked(0.3, 0, 0.3,
                0), 14);
        assertTrue(swung(both) < -15, "it trails behind to the left of a turn to the right: " + swung(both));
        // about where they turn, which is square to the way the back axle ahead goes
        final Spot spins = both.now().moves().spins();
        final double round = both.now().moves().goes().length() / spins.length();
        final double its = trailer(both).moves().goes().length() / trailer(both).moves().spins().length();
        assertTrue(its < round - 1 && round > 10, "round " + its + " m, and the one ahead " + round);
        assertTrue(both.now().over().up() > 0.99 && trailer(both).over().up() > 0.98);
    }

    @Test
    void pushedBackItFoldsUpAsFarAsItGoesAndNoFurther() {
        final Driven both = coupled(Driven.level(), 0.12).told(new Asked(), 1).told(new Asked(-0.4, 0, 0, 0), 14);
        final double most = Math.toDegrees(both.now().behind().orElseThrow().by().swings());
        assertTrue(most > 60 && most < 160, "it comes to the cab at " + most);
        assertTrue(Math.abs(swung(both)) > 40 && Math.abs(swung(both)) < most + 3, swung(both) + " of " + most);
        assertTrue(apart(both) < 0.03);
    }

    /** What lies on the plate leans as that does: the tractor cannot roll over from under it. */
    @Test
    void acrossASlopeTheyLeanTogether() {
        final Turn aside = new Turn(new Spot(0, 0, 1), Math.toRadians(12));
        final Scene slope = Driven.box(new Scene(), "ground", new Spot(100, 10, 100), new Spot(0, 0, 0), aside, true);
        final Driven both = new Driven(slope, 1, new Spot(0, 0.05, 0), aside).drawing(Driven.hauler(),
                Driven.trailer(), 0).told(new Asked(0, 1, 0, 1), 4);
        final double leans = both.now().over().dot(trailer(both).over());
        assertTrue(leans > Math.cos(Math.toRadians(1.5)), "apart by " + Math.toDegrees(Math.acos(leans)));
        assertTrue(both.now().over().up() < 0.99 && both.now().over().up() > 0.95);
    }

    /** Its engine could spin its wheels ten times over: held back, they push as hard as they hold. */
    @Test
    void whatIsSteadiedDoesNotSpinItsWheels() {
        final Asked open = new Asked(1, 0, 0, 0);
        final Driven now = new Driven(Driven.level(), Driven.hauler(), new Spot(0, 0.05, 0)).told(new Asked(), 1).told(
                open, 3);
        assertTrue(now.now().wheels().stream().allMatch(wheel -> wheel.slides() < 1.3), "it holds");
        assertTrue(now.now().speed() > 5, "and gets away: " + now.now().speed());
    }

    @Test
    void whatHasNothingToDrawByDrawsNothing() {
        assertThrows(IllegalArgumentException.class, () -> new Drawing(Driven.sheet(), Driven.trailer()));
        assertThrows(IllegalArgumentException.class, () -> new Drawing(Driven.hauler(), Driven.hauler()));
    }
}
