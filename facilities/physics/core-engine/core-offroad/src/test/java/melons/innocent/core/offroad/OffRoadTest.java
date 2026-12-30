package melons.innocent.core.offroad;

import melons.innocent.core.free.Moves;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Scene;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** That a vehicle off the road does what one does: stands, falls, climbs, stops, tips over and is stopped. */
class OffRoadTest {

    private static final Spot NOUGHT = new Spot(0, 0, 0);
    private static final Asked BRAKED = new Asked(0, 1, 0, 0);

    private Driven level() {
        return new Driven(Driven.level(), 1, NOUGHT, new Turn());
    }

    @Test
    void itStandsWhereItIsSetDownEachWheelCarryingItsShare() {
        final Driven it = level().told(new Asked(), 3);
        assertEquals(0, it.now().nought().up(), 0.005);
        assertEquals(1, it.now().over().up(), 1e-4);
        it.now().wheels().forEach(wheel -> assertEquals(2_200 * Driven.G / 4, wheel.load(), 60));
    }

    @Test
    void withNoSpringsItStandsOnItsTyresAlone() {
        final Rough it = new Driven(Driven.level(), Driven.tractor(14), NOUGHT).told(BRAKED, 4).now();
        assertEquals(0, it.nought().up(), 0.01);
        assertTrue(it.moves().goes().length() < 0.01, () -> it.moves().toString());
        final double weight = 5_500 * Driven.G;
        assertEquals(List.of(0.2, 0.2, 0.3, 0.3), it.wheels().stream().map(wheel -> Math.round(100 * wheel.load()
                / weight) / 100.0).toList());
    }

    @Test
    void anAxleThatRocksTakesAStoneAndLeavesTheVehicleLevel() {
        // a stone as high as the axle can rock to, under its right front wheel
        final Scene scene = Driven.box(Driven.level(), "stone", new Spot(0.4, 0.1, 0.4), new Spot(0.9, 0.1, 0),
                new Turn(), false);
        final Rough it = new Driven(scene, Driven.tractor(14), new Spot(0, 0.25, 0)).told(BRAKED, 6).now();
        final double right = it.moves().turned().turned(new Spot(1, 0, 0)).up();
        assertEquals(0, right, 0.005, "it does not lean");
        assertEquals(0.1, it.wheels().get(1).up(), 0.02);
        assertEquals(-0.1, it.wheels().get(0).up(), 0.02);
        assertEquals(it.wheels().get(0).load(), it.wheels().get(1).load(), 100, "and each carries as much");
    }

    @Test
    void itGoesNoFasterThanItIsLetGo() {
        final double fast = new Driven(Driven.level(), Driven.tractor(8), NOUGHT).told(new Asked(1, 0, 0, 0), 12)
                .now().speed();
        assertTrue(fast > 7 && fast < 8.1, () -> "at " + fast);
    }

    @Test
    void offTheGroundItFallsAsAnythingDoes() {
        final Driven it = new Driven(new Scene(), 1, new Spot(0, 100, 0), new Turn());
        // its wheels drop first, and push it up a little as they do
        it.told(new Asked(), 0.4);
        final Moves from = it.now().moves();
        it.told(new Asked(), 0.6);
        final double falls = -from.goes().up() * 0.6 + Driven.G * 0.36 / 2;
        assertEquals(falls, from.at().up() - it.now().moves().at().up(), falls / 1_000);
    }

    @Test
    void onAHillWithItsBrakesOnItDoesNotCreep() {
        final double steep = 0.2;
        final Driven it = new Driven(Driven.slope(steep), 1, NOUGHT, Driven.climbing(steep)).told(BRAKED, 3);
        final Spot settled = it.now().nought();
        it.told(BRAKED, 57);
        assertEquals(0, it.now().nought().minus(settled).length(), 0.001);
    }

    @Test
    void dropped_itLandsOnItsWheelsAndIsStill() {
        final Driven it = new Driven(Driven.level(), 1, new Spot(0, 1.5, 0), new Turn()).told(BRAKED, 4);
        assertEquals(4, it.now().standing());
        assertEquals(0, it.now().nought().up(), 0.01);
        assertTrue(it.now().moves().goes().length() < 0.01, () -> it.now().moves().toString());
    }

    @Test
    void itClimbsWhatItsTyresHoldOnAndNoMore() {
        final Asked up = new Asked(1, 0, 0, 0);
        for (final double steep : new double[] {0.25, 0.4}) {
            assertTrue(new Driven(Driven.slope(steep), 0.6, NOUGHT, Driven.climbing(steep)).told(up, 6).now().speed()
                    > 1, "up " + steep);
        }
        // it holds 0.9 times 0.6 of what it weighs, and less as it slides
        assertTrue(new Driven(Driven.slope(0.65), 0.6, NOUGHT, Driven.climbing(0.65)).told(up, 6).now().speed() < 0);
    }

    @Test
    void itStopsInTheRoadItsTyresTakeAndStraight() {
        final Driven it = level().told(new Asked(), 0.5).going(new Spot(0, 0, 20));
        final double from = it.now().moves().at().along();
        it.told(BRAKED, 4);
        final double road = it.now().moves().at().along() - from;
        // 0.9 of its weight at the most, and no less than two thirds of that
        assertTrue(road > 400 / (2 * 0.9 * Driven.G) && road < 400 / (2 * 0.6 * Driven.G), () -> "in " + road);
        assertEquals(0, it.now().speed(), 0.02);
        assertEquals(0, it.now().moves().at().across(), 0.1);
    }

    @Test
    void steeredRightItGoesRound() {
        final Driven it = level().told(new Asked(0.3, 0, 0, 0), 2).told(new Asked(0.1, 0, 0.5, 0), 2);
        assertTrue(it.now().ahead().across() > 0.3, () -> it.now().ahead().toString());
        assertTrue(it.now().nought().across() > 0.3);
        assertTrue(it.now().over().up() > 0.98);
    }

    @Test
    void askedBackItGoesBack() {
        assertTrue(level().told(new Asked(-0.5, 0, 0, 0), 2).now().speed() < -1);
    }

    @Test
    void itTipsOverWhereItsMiddleIsPastItsWheelsAndNotBefore() {
        // on ground that leans a degree more each half second, and holds so well that it cannot slide
        final Driven it = new Driven(Driven.level(), 4, NOUGHT, new Turn());
        double leans = 0;
        double upright = 1;
        while (upright > 0.8 && leans < 60) {
            leans += 2.0 / Driven.RATE;
            final Turn across = new Turn(new Spot(0, 0, 1), -Math.toRadians(leans));
            it.on(Driven.box(new Scene(), "ground", new Spot(100, 10, 100), NOUGHT, across, true)).told(BRAKED, 1.0
                    / Driven.RATE);
            upright = across.turned(new Spot(0, 1, 0)).dot(it.now().over());
        }
        // stiff as a box it would at the slope of half its track over how high its middle is; its springs let that out
        // over its lower wheels, and so it goes some degrees sooner
        final double box = Math.toDegrees(Math.atan(0.81 / 0.75));
        final double tips = leans;
        assertTrue(tips < box && tips > box - 9, () -> "at " + tips + " of " + box);
    }

    @Test
    void onItsRoofItStays() {
        final Turn over = new Turn(new Spot(0, 0, 1), Math.PI);
        final Driven it = new Driven(Driven.level(), 1, new Spot(0, 2.2, 0), over).told(new Asked(1, 0, 0, 0), 5);
        assertTrue(it.now().over().up() < -0.95, () -> it.now().over().toString());
        assertEquals(0, it.now().standing());
        assertTrue(it.now().moves().goes().length() < 0.05);
        assertTrue(it.now().moves().at().up() > 0.9);
    }

    @Test
    void nothingIsGoneThroughHoweverFast() {
        // a wall no thicker than a hand
        final Scene scene = Driven.box(Driven.level(), "wall", new Spot(20, 2, 0.05), new Spot(0, 2, 30), new Turn(),
                false);
        for (final double fast : new double[] {5, 20, 45}) {
            final Driven it = new Driven(scene, 1, NOUGHT, new Turn()).told(new Asked(), 0.1).going(new Spot(0, 0,
                    fast));
            double furthest = 0;
            for (int k = 0; k < 600; k++) {
                it.told(new Asked(1, 0, 0, 0), 1.0 / Driven.RATE);
                furthest = Math.max(furthest, it.now().nought().along());
            }
            // its nose is 0.72 before its front axle
            assertEquals(29.95 - 0.72, furthest, 0.06, "at " + fast);
        }
    }

    @Test
    void aPostNoCornerOfItComesToStopsIt() {
        final Scene scene = Driven.box(Driven.level(), "post", new Spot(0.03, 2, 0.03), new Spot(0.3, 2, 30),
                new Turn(), false);
        final Driven it = new Driven(scene, 1, NOUGHT, new Turn()).told(new Asked(), 0.1).going(new Spot(0, 0, 25));
        for (int k = 0; k < 240; k++) {
            it.told(new Asked(), 1.0 / Driven.RATE);
            final Spot own = it.now().moves().turned().back().turned(new Spot(0.3, 0.8, 30).minus(it.now().nought()));
            assertFalse(Math.abs(own.across()) < 0.9 && own.along() < 0.65 && own.along() > -3.6,
                    () -> "in it at " + own);
        }
        assertTrue(it.now().speed() < 5, () -> "at " + it.now().speed());
    }

    @Test
    void spunBesideAWallItsTailStrikesThatAndIsNotInIt() {
        final Scene scene = Driven.box(Driven.level(), "wall", new Spot(0.2, 2, 50), new Spot(-1.4, 2, 0), new Turn(),
                false);
        final Driven it = new Driven(scene, 0.2, NOUGHT, new Turn()).told(new Asked(), 0.1).going(NOUGHT, new Spot(0,
                3, 0));
        double hardest = 0;
        double furthest = 0;
        for (int k = 0; k < 240; k++) {
            it.told(new Asked(), 1.0 / Driven.RATE);
            hardest = Math.max(hardest, it.why().struck());
            for (final double along : new double[] {0.72, -3.65}) {
                furthest = Math.min(furthest, it.now().nought().plus(it.now().moves().turned().turned(new Spot(-0.95,
                        0.8, along))).across());
            }
        }
        assertTrue(hardest > 1_000 && furthest > -1.22, "struck at " + hardest + ", as far as " + furthest);
    }

    @Test
    void comeAtAWallAslantItGlancesOffAndGoesOnAlongItPastAllItsJoins() {
        Scene scene = Driven.level();
        for (int length = 0; length < 60; length++) {
            scene = Driven.box(scene, "wall " + length, new Spot(0.2, 0.6, 0.9), new Spot(3, 0.6, length * 1.8),
                    new Turn(), false);
        }
        final Turn aslant = new Turn(new Spot(0, 1, 0), Math.toRadians(8));
        final Driven it = new Driven(scene, 1, NOUGHT, aslant).told(new Asked(), 0.1).going(new Spot(0, 0, 22));
        double slowest = 22;
        for (int k = 0; k < 300; k++) {
            it.told(new Asked(0.2, 0, 0, 0), 1.0 / Driven.RATE);
            slowest = Math.min(slowest, it.now().moves().goes().along());
        }
        final double went = slowest;
        // what it had into the wall is gone, and what the two rub on that: a tenth and half as much again
        assertTrue(went > 14, () -> "slowed to " + went);
        assertTrue(it.now().nought().across() < 2);
    }

    @Test
    void rolledOverOnLandItComesToLieOnThatAndNotInIt() {
        final Driven it = new Driven(Driven.waved(0.3, 14), 1, new Spot(0, 1, 0), new Turn()).going(new Spot(6, 0, 0),
                new Spot(0, 0, -6)).told(BRAKED, 8);
        assertTrue(it.now().moves().goes().length() < 0.1, () -> it.now().moves().toString());
        final Spot at = it.now().moves().at();
        final double land = 0.3 * Math.sin(2 * Math.PI * at.along() / 14);
        assertTrue(at.up() - land > 0.5 && at.up() - land < 1.3, () -> at + " over " + land);
    }

    @Test
    void itFeelsNoJoinBetweenTwoLengthsOfOneRoad() {
        Scene scene = new Scene();
        for (int length = 0; length < 20; length++) {
            scene = Driven.box(scene, "length " + length, new Spot(5, 0.5, 2), new Spot(0, 0, length * 4), new Turn(),
                    true);
        }
        final Driven it = new Driven(scene, 1, new Spot(0, 0, 4), new Turn()).told(new Asked(), 1).going(new Spot(0,
                0, 15));
        for (int k = 0; k < 300; k++) {
            it.told(new Asked(), 1.0 / Driven.RATE);
            it.now().wheels().forEach(wheel -> assertEquals(2_200 * Driven.G / 4, wheel.load(), 540));
        }
    }

    @Test
    void aKerbIsGoneOver() {
        final Scene scene = Driven.box(Driven.level(), "kerb", new Spot(10, 0.075, 10), new Spot(0, 0.075, 15),
                new Turn(), false);
        final Driven it = new Driven(scene, 1, NOUGHT, new Turn()).told(new Asked(), 0.1).going(new Spot(0, 0, 4)).told(
                new Asked(0.2, 0, 0, 0), 2);
        assertEquals(0.15, it.now().nought().up(), 0.04);
        assertTrue(it.now().nought().along() > 9);
    }

    @Test
    void toldTheSameItDoesTheSame() {
        final Asked asked = new Asked(1, 0, 0.7, 0);
        assertEquals(level().told(asked, 5).now().moves(), level().told(asked, 5).now().moves());
    }
}
