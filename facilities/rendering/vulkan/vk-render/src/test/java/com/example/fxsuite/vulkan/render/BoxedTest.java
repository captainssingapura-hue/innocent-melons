package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * How far a thing reaches: every point of every piece of it, where the piece stands in the thing, turned as it is
 * there; and a thing of no points is no more than the middle of its frame.
 */
class BoxedTest {

    private Whole.Piece piece(final Mat4 placed) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final Vec3 up = new Vec3(0, 1, 0);
        forming.faced(forming.point(new Vec3(0, 0, 0), up, up), forming.point(new Vec3(10, 0, 0), up, up), forming
                .point(new Vec3(0, 0, 40), up, up));
        return new Whole.Piece(null, new Vec3(1, 1, 1), forming.formed(), placed);
    }

    private void reaches(final Bounds box, final Vec3 least, final Vec3 most) {
        final double[] has = {box.least().across(), box.least().up(), box.least().along(), box.most().across(), box
                .most().up(), box.most().along()};
        final double[] ought = {least.x(), least.y(), least.z(), most.x(), most.y(), most.z()};
        for (int way = 0; way < has.length; way++) {
            assertEquals(ought[way], has[way], 1e-9);
        }
    }

    @Test
    void everyPointOfEveryPieceIsInIt() {
        reaches(new Boxed(List.of(piece(new Mat4()), piece(new Mat4(new Vec3(5, 7, 0))))).box(), new Vec3(0, 0, 0),
                new Vec3(15, 7, 40));
        final Mat4 half = new Mat4(new Vec3(100, 20, 300)).times(new Turned(new Vec3(0, 1, 0), 180).matrix());
        reaches(new Boxed(List.of(piece(half))).box(), new Vec3(90, 20, 260), new Vec3(100, 20, 300));
    }

    @Test
    void aThingOfNoPointsReachesNowhere() {
        reaches(new Boxed(List.of()).box(), new Vec3(0, 0, 0), new Vec3(0, 0, 0));
    }
}
