package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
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
        final Camera nearer = new Sight(List.of(0.25, 0.25), List.of(0, 0), 0, 1).nearer(camera, head, 0.5, 0);
        assertEquals(eye.minus(head).length() / 4, nearer.eye().minus(head).length(), 1e-6);
        assertEquals(eye.minus(head).length() * Math.tan(Math.toRadians(5)), nearer.eye().minus(head).length() * Math
                .tan(Math.toRadians(nearer.fieldOfView()) / 2), 1e-6);
        assertSame(camera, new Sight().nearer(camera, head, 3, 0));
    }

    @Test
    void itGoesInBeforeItMustAndSlowly() {
        final List<Double> shares = new ArrayList<>();
        for (int at = 0; at < 200; at++) {
            shares.add(at >= 90 && at < 100 ? 0.3 : 1.0);
        }
        final List<Double> slow = new Sight(shares, Collections.nCopies(200, 0), 0, 0.1).slowly().shares();
        for (int at = 0; at < 200; at++) {
            assertTrue(slow.get(at) <= shares.get(at) + 1e-9, "never further than is clear: " + at);
            assertTrue(at == 0 || Math.abs(slow.get(at) - slow.get(at - 1)) < 0.02, "no jump: " + at);
        }
        assertEquals(1, slow.getFirst(), 1e-9);
        assertEquals(1, slow.getLast(), 1e-9);
        assertTrue(new Sight().slowly().shares().isEmpty());
    }

    @Test
    void whatOnePieceMustDoIsNothingToTheNext() {
        final List<Double> shares = new ArrayList<>(Collections.nCopies(50, 0.3));
        shares.addAll(Collections.nCopies(50, 1.0));
        final List<Integer> pieces = new ArrayList<>(Collections.nCopies(50, 0));
        pieces.addAll(Collections.nCopies(50, 1));
        final Sight slow = new Sight(shares, pieces, 0, 0.1).slowly();
        assertEquals(shares, slow.shares().stream().map(share -> Math.round(share * 1000) / 1000.0).toList());
        // just before the cut, between two moments, it is as in the first, and just after as in the second
        assertTrue(slow.nearer(camera, head, 4.95, 0).eye().minus(head).length() < 0.31 * eye.minus(head).length());
        assertSame(camera, slow.nearer(camera, head, 4.95, 1));
    }

    @Test
    void justRoundAMomentItIsAsItIsAllThrough() {
        final List<Trace.Moment> moments = new ArrayList<>();
        for (int at = 0; at < 300; at++) {
            moments.add(new Trace.Moment(new Vec3(0, 1000, at * 100), 0, camera));
        }
        final Shots shots = new Shots("shots 1\n0 beside offset=60,2,0 fov=10 least=0.1\n"
                + "12.5 beside offset=-60,2,0 fov=10"
                + " least=0.1\n").endingAt(30);
        final Ahead ahead = new Ahead(shots, new Trace(moments, 0.1), new Lie(at -> at.x() > 3000 && at.z() > 9000
                && at.z() < 11_000 ? 5000 : 0));
        final Sight all = ahead.sight();
        assertTrue(all.shares().stream().anyMatch(share -> share < 0.6), "a hill is in the way of some of it");
        for (final double at : new double[] {0, 3.3, 7.95, 10, 12.44, 12.5, 13, 29.9}) {
            final int piece = shots.now(at);
            assertEquals(all.nearer(camera, head, at, piece).eye().z(), ahead.around(at).nearer(camera, head, at, piece)
                    .eye().z(), 1e-6, "" + at);
        }
    }
}
