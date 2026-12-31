package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where what a film is of goes is known at any moment of it, and how high the land there is. */
class TraceTest {

    private final Camera played = new Camera(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0,
            1), 48, 10);
    /** A hundred metres a second along the world, for ten. */
    private final Trace trace = new Trace(IntStream.rangeClosed(0, 100).mapToObj(at -> new Trace.Moment(new Vec3(0, 500,
            at * 1000), at, played)).toList(), 0.1);

    @Test
    void betweenTwoMomentsItIsBetweenTheTwo() {
        assertEquals(33_300, trace.middle(3.33).z(), 1e-6);
        assertEquals(0, trace.middle(-1).z());
        assertEquals(100_000, trace.middle(11).z());
        assertEquals(33, trace.moment(3.33).yaw());
        assertEquals(100, trace.moment(99).yaw());
        assertEquals(500, new Trace(List.of(trace.moments().getFirst()), 0.1).middle(4).y());
    }

    @Test
    void theMapHasAllOfItWithRoomRoundIt() {
        final Relief relief = new Relief(trace, at -> at.x() + 2 * at.z(), 41);
        assertEquals(41, relief.deep());
        assertTrue(relief.left() <= -30_000 && relief.near() <= -25_000);
        assertTrue(relief.near() + relief.apart() * 40 >= 125_000);
        assertEquals(1234 + 2 * 45_678, relief.under(new Vec3(1234, 0, 45_678)), 1e-6);
        assertEquals(relief.high(0, 0), relief.under(new Vec3(-1e9, 0, -1e9)), "off it, as at its edge");
    }

    @Test
    void landThatIsNotKnownIsFlat() {
        assertEquals(0, new Relief(trace, at -> Double.NEGATIVE_INFINITY, 5).high(2, 2));
    }
}
