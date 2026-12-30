package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A film's camera stands no further off than it can see from, gets there slowly, and what it is of stays as large. */
class SightTest {

    private final Vec3 head = new Vec3(0, 1000, 0);
    private final Vec3 eye = new Vec3(0, 2000, 10_000);
    private final Camera camera = new Camera(eye, new Vec3(-1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, -1), 10, 10);

    @Test
    void overOpenLandAllTheWayIsClear() {
        assertEquals(1, new Clear(at -> 0, 0.1).share(head, eye));
    }

    @Test
    void aHillInBetweenIsStoppedShortOf() {
        final Clear clear = new Clear(at -> at.z() > 6000 && at.z() < 7000 ? 5000 : 0, 0.1);
        final double share = clear.share(head, eye);
        assertTrue(share < 0.6 && share > 0.5, "" + share);
        assertEquals(0.8, new Clear(at -> at.z() > 6000 ? 5000 : 0, 0.8).share(head, eye), "never less than the least");
    }

    @Test
    void nearerItSeesTheSameAsLarge() {
        final Camera nearer = new Sight(List.of(0.25, 0.25), 1).nearer(camera, head, 0.5);
        assertEquals(eye.minus(head).length() / 4, nearer.eye().minus(head).length(), 1e-6);
        assertEquals(eye.minus(head).length() * Math.tan(Math.toRadians(5)), nearer.eye().minus(head).length() * Math
                .tan(Math.toRadians(nearer.fieldOfView()) / 2), 1e-6);
        assertSame(camera, new Sight().nearer(camera, head, 3));
    }

    @Test
    void itGoesInBeforeItMustAndSlowly() {
        final List<Double> shares = new ArrayList<>();
        for (int at = 0; at < 200; at++) {
            shares.add(at >= 90 && at < 100 ? 0.3 : 1.0);
        }
        final List<Double> slow = new Sight(shares, 0.1).slowly().shares();
        for (int at = 0; at < 200; at++) {
            assertTrue(slow.get(at) <= shares.get(at) + 1e-9, "never further than is clear: " + at);
            assertTrue(at == 0 || Math.abs(slow.get(at) - slow.get(at - 1)) < 0.02, "no jump: " + at);
        }
        assertEquals(1, slow.getFirst(), 1e-9);
        assertEquals(1, slow.getLast(), 1e-9);
        assertTrue(new Sight().slowly().shares().isEmpty());
    }
}
