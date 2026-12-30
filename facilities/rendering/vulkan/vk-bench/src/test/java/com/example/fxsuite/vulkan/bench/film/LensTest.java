package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A lens sees as one of its length does, and what a film is of is as large in it through any. */
class LensTest {

    private static final double SCREEN = 16.0 / 9;
    private static final double CINEMA = 2.39;

    private final Vec3 head = new Vec3(0, 300, 0);
    private final Camera played = new Camera(new Vec3(0, 300, -900), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0,
            0, 1), 48, 10);

    /** How many of its pictures' widths a metre is, seen where what the film is of is, by {@code aimed}. */
    private double metre(final Aimed aimed, final double shape) {
        final Camera camera = aimed.cuts(10).shots(4.5, shape, at -> 0).camera(1, head, 0, played);
        return 100 / (camera.eye().minus(head).length() * 2 * Math.tan(Math.toRadians(camera.fieldOfView()) / 2)
                * shape);
    }

    @Test
    void itSeesWhatOneOfItsLengthSees() {
        // a 50 mm lens before 36 mm sees 39.6 degrees across
        final double up = Math.tan(Math.toRadians(new Lens(50, 0).field(SCREEN)) / 2);
        assertEquals(39.6, 2 * Math.toDegrees(Math.atan(up * SCREEN)), 0.05);
        assertEquals(48, new Lens().field(SCREEN), 1e-9, "the usual, as the game does");
        assertEquals(85, new Lens(new Camera(head, played.right(), played.up(), played.ahead(), new Lens(85, 0).field(
                CINEMA), 10), CINEMA, 0).millimetres(), 1e-9);
    }

    @Test
    void whatAFilmIsOfIsAsLargeThroughAnyLensAndInAnyShape() {
        for (final double millimetres : new double[] {24, 50, 200}) {
            for (final double shape : new double[] {SCREEN, CINEMA}) {
                for (final double fills : new double[] {0.9, 0.15}) {
                    // as large as it was asked to be, but for being seen from a little over it
                    assertEquals(fills, 4.5 * metre(new Aimed(Angles.BESIDE, new Lens(millimetres, 2.8), fills), shape),
                            fills / 30);
                }
            }
        }
    }

    @Test
    void theLongerAndTheWiderOpenTheWiderItIs() {
        assertEquals(10, new Lens(200, 2).opening(), 1e-9);
        assertTrue(new Lens(85, 1.4).opening() > new Lens(85, 2.8).opening());
        assertEquals(0, new Lens(85, 0).opening());
    }

    @Test
    void oneOfNoLengthIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Lens(0, 2.8));
        assertThrows(IllegalArgumentException.class, () -> new Lens(50, -1));
    }
}
