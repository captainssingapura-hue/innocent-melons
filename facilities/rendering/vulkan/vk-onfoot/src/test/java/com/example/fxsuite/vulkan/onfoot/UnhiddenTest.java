package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.Sight;
import melons.innocent.core.rest.State;
import melons.innocent.core.tick.Ticker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The walk's camera, kept this side of what stands between it and the figure. With nothing between it is left where
 * it was; a wall behind the figure brings it in to a little before the wall, still on the same way and looking the
 * same way; a wall right at the figure's back brings it in to half the way; and a wall beyond where the camera is
 * does nothing.
 */
class UnhiddenTest {

    private final Vec3 head = new Vec3(0, 160, 0);
    private final Chasing behind = new Chasing();

    /** A world with a wall four metres square standing across the way, so far behind the figure. */
    private State walled(final double back) {
        return new State(new Ground(), new Ticker()).stood(new Rigid("wall", new Box(400, 400, 20), 2_400),
                new Placed(new Spot(0, 200, -back)));
    }

    private Vec3 eye(final Chasing chasing) {
        return chasing.camera(head, 0, (x, z) -> 0).eye();
    }

    @Test
    void withNothingBetweenItIsLeftWhereItWas() {
        assertSame(behind, new Unhidden(new State(new Ground(), new Ticker())).of(behind, head, 0));
        assertTrue(eye(behind).z() < -600, "seven metres back, facing ahead");
    }

    @Test
    void aWallBehindTheFigureBringsItInToALittleBeforeTheWall() {
        final State state = walled(300);
        final Chasing brought = new Unhidden(state).of(behind, head, 0);
        final Vec3 eye = eye(brought);
        assertTrue(eye.z() > -290 && eye.z() < -240, "this side of the wall's near face, and near it: " + eye.z());
        assertEquals(1, new Sight(state).clear(new Spot(0, 160, 0), new Spot(eye.x(), eye.y(), eye.z())), 0,
                "with a clear way to the figure's head");
        assertEquals(behind.down(), brought.down(), 0, "looking down as it did");
        assertEquals(behind.round(), brought.round(), 0);
    }

    @Test
    void aWallRightAtTheFiguresBackBringsItInToHalfTheWay() {
        final Chasing brought = new Unhidden(walled(40)).of(behind, head, 0);
        assertTrue(brought.distance() > 10 && brought.distance() < 31, "half of some thirty: " + brought.distance());
        assertTrue(eye(brought).z() > -30, "between the figure and the wall");
    }

    @Test
    void whereTheHeadIsItselfInSomethingTheCameraStaysALittleWayOffAndIsStillACamera() {
        // a wall the figure's head is in the middle of: nothing of the way to the camera is clear
        final Chasing brought = new Unhidden(walled(0)).of(behind, head, 0);
        assertEquals(10, brought.distance(), 1e-9, "never onto the head itself");
        assertTrue(eye(brought).minus(head).length() > 5, "and a camera can still be made of it");
    }

    @Test
    void aWallBeyondWhereTheCameraIsDoesNothing() {
        assertSame(behind, new Unhidden(walled(900)).of(behind, head, 0));
    }
}
