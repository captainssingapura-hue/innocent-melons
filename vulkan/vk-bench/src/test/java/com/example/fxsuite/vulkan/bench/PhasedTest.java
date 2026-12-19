package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The sun and the moon are made up of half discs as their phase says, stand the way they are seen and look half a
 * degree across from wherever the eye is.
 */
class PhasedTest {

    private final Phased phased = new Phased(1);
    private final Vec3 sky = new Vec3(0.5, 0.6, 0.9);
    private final Vec3 east = new Vec3(1, 0, 0);
    private final Vec3 up = new Vec3(0, 1, 0);

    @Test
    void theSunIsAWholeDiscAndTheMoonIsDrawnInByHowMuchOfItIsLitOnTheSideTowardTheSun() {
        final List<Phased.Half> sun = phased.halves(new Orb(up, new Vec3(1, 1, 1), 1, up), sky);
        assertEquals(2, sun.size());
        assertEquals(1, sun.get(1).reach(), 1e-9, "the far half as wide as the near: a whole disc");
        assertEquals(-1, sun.get(0).round().dot(sun.get(1).round()), 1e-9);
        // the moon overhead, the sun in the east: its lit half lies toward the east
        final List<Phased.Half> gibbous = phased.halves(new Orb(up, new Vec3(1, 1, 1), 0.75, east), sky);
        assertEquals(1, gibbous.get(0).round().x(), 1e-9);
        assertEquals(0.5, gibbous.get(1).reach(), 1e-9);
        assertEquals(-1, gibbous.get(1).round().x(), 1e-9, "and half as much again beyond the middle");
        final List<Phased.Half> crescent = phased.halves(new Orb(up, new Vec3(1, 1, 1), 0.25, east), sky);
        assertEquals(1, crescent.get(1).round().x(), 1e-9, "the sky's colour laid over the lit half");
        assertEquals(sky, crescent.get(1).colour());
        assertTrue(crescent.get(1).nearer() > 0, "nearer the eye than the lit half it is laid over");
        assertEquals(1, phased.halves(new Orb(up, new Vec3(1, 1, 1), 0.5, east), sky).size(), "a half moon");
    }

    @Test
    void aDiscStandsTheWayItIsSeenFromTheEyeAndLooksHalfADegreeAcross() {
        final Vec3 eye = new Vec3(120_000, 5_000, -70_000);
        final Vec3 toward = new Vec3(0.6, 0.8, 0);
        final Phased.Half half = phased.halves(new Orb(toward, new Vec3(1, 1, 1), 1, toward), sky).getFirst();
        final var placed = phased.placed(eye, toward, half);
        final Vec3 middle = new Vec3(placed.at(0, 3), placed.at(1, 3), placed.at(2, 3)).minus(eye);
        assertEquals(1, middle.unit().dot(toward), 1e-12);
        final Vec3 rim = new Vec3(placed.at(0, 0), placed.at(1, 0), placed.at(2, 0));
        assertEquals(0, rim.dot(toward), 1e-3, "its face square to the way it is seen");
        assertEquals(0.533, 2 * Math.toDegrees(Math.atan(rim.length() / middle.length())), 0.001);
    }
}
