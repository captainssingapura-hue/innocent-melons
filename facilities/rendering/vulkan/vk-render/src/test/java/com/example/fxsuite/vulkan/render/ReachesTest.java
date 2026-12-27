package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * How far a thing reaches where it is copied: moved, turned and made bigger as the copy is, and round all of the
 * copies together.
 */
class ReachesTest {

    private final Laid laid = new Laid();
    /** Ten across, twenty up, forty along, from a corner of its own frame. */
    private final Reaches reaches = new Reaches(laid, new Bounds(new Spot(0, 0, 0), new Spot(10, 20, 40)));

    private void round(final Vec3 least, final Vec3 most, final Mat4... copies) {
        final Bounds box = reaches.round(List.of(copies).stream().map(laid::copied).toList());
        assertEquals(0, new Spot(least.x(), least.y(), least.z()).minus(box.least()).length(), 1e-3);
        assertEquals(0, new Spot(most.x(), most.y(), most.z()).minus(box.most()).length(), 1e-3);
    }

    @Test
    void aCopyReachesAsFarAsItsPlacingTakesIt() {
        final Mat4 moved = new Mat4(new Vec3(100, 200, 300));
        round(new Vec3(100, 200, 300), new Vec3(110, 220, 340), moved);
        round(new Vec3(100, 200, 300), new Vec3(130, 260, 420), moved.times(new Sized(3).matrix()));
        round(new Vec3(90, 200, 260), new Vec3(100, 220, 300), moved.times(new Turned(new Vec3(0, 1, 0), 180)
                .matrix()));
    }

    @Test
    void manyCopiesReachAsFarAsAllOfThem() {
        round(new Vec3(-50, 0, 0), new Vec3(110, 220, 340), new Mat4(new Vec3(100, 200, 300)), new Mat4(new Vec3(-50,
                0, 0)));
    }
}
