package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.layout.Field;
import com.example.fxsuite.vulkan.layout.Kind;
import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A mesh that bends, with no card. A box whose lower points follow one bone and whose upper points another: posed
 * as it was bound, its numbers are the mesh's own; one bone moved, only its points move; a point that follows both
 * halfway goes half as far; a bone turned turns its points' facings with them and leaves them a unit long; where
 * on its surface a point is never changes; and what does not fit is refused.
 */
class BendingTest {

    private static final int EACH = 36;

    private final Layout layout = new Layout("Point", List.of(new Field("point", Kind.TRIPLE),
            new Field("facing", Kind.TRIPLE), new Field("on", Kind.TRIPLE)));
    private final Mesh box = new Cuboid(1, 2, 1).formed();

    /** The box bound: what is over its middle to the second bone, the rest to the first. */
    private Bending bound() {
        final List<Follows> follows = new ArrayList<>();
        for (final Vec3 point : box.points()) {
            follows.add(new Follows(point.y() > 0 ? 1 : 0));
        }
        return new Bending(layout, box, follows);
    }

    @Test
    void posedAsItWasBoundItsNumbersAreTheMeshsOwn() {
        final Bending bending = bound();
        assertEquals(2, bending.bones());
        final ByteBuffer rest = new Packed(layout, box).points();
        final ByteBuffer bent = bending.bent(List.of(new Mat4(), new Mat4()));
        assertEquals(rest.remaining(), bent.remaining());
        for (int at = 0; at < rest.remaining(); at += Float.BYTES) {
            assertEquals(rest.getFloat(at), bent.getFloat(at), 1e-6, "the number " + at / Float.BYTES);
        }
    }

    @Test
    void oneBoneMovedOnlyItsPointsMoveAndWhereOnTheSurfaceEachIsStaysAsItWas() {
        final ByteBuffer rest = new Packed(layout, box).points();
        final ByteBuffer bent = bound().bent(List.of(new Mat4(), new Mat4(new Vec3(3, 0, 0))));
        for (int point = 0; point < box.points().size(); point++) {
            final double moved = box.points().get(point).y() > 0 ? 3 : 0;
            assertEquals(rest.getFloat(EACH * point) + moved, bent.getFloat(EACH * point), 1e-6, "across");
            assertEquals(rest.getFloat(EACH * point + 4), bent.getFloat(EACH * point + 4), 1e-6, "up");
            for (int number = 3; number < 9; number++) {
                assertEquals(rest.getFloat(EACH * point + 4 * number), bent.getFloat(EACH * point + 4 * number),
                        1e-6, "its facing and where on the surface it is");
            }
        }
    }

    @Test
    void aPointThatFollowsTwoBonesHalfwayGoesHalfAsFar() {
        final List<Follows> follows = new ArrayList<>();
        for (int point = 0; point < box.points().size(); point++) {
            follows.add(new Follows(0, 1, 0.5));
        }
        final ByteBuffer bent = new Bending(layout, box, follows)
                .bent(List.of(new Mat4(), new Mat4(new Vec3(0, 0, 8))));
        for (int point = 0; point < box.points().size(); point++) {
            assertEquals(box.points().get(point).z() + 4, bent.getFloat(EACH * point + 8), 1e-6);
        }
    }

    @Test
    void aBoneTurnedTurnsItsPointsFacingsWithThemAndLeavesThemAUnitLong() {
        final Mat4 quarter = new Turned(new Vec3(0, 0, 1), 90).matrix();
        final ByteBuffer bent = bound().bent(List.of(quarter, quarter));
        for (int point = 0; point < box.points().size(); point++) {
            final Vec3 was = box.facings().get(point);
            final Vec3 should = quarter.clip(was).shown().minus(quarter.clip(new Vec3(0, 0, 0)).shown());
            final Vec3 is = new Vec3(bent.getFloat(EACH * point + 12), bent.getFloat(EACH * point + 16),
                    bent.getFloat(EACH * point + 20));
            assertEquals(0, is.minus(should).length(), 1e-6, "turned as its bone is");
            assertEquals(1, is.length(), 1e-6, "a unit long");
        }
    }

    @Test
    void whatDoesNotFitIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Bending(layout, box, List.of(new Follows(0))),
                "a binding for another number of points");
        assertThrows(IllegalArgumentException.class, () -> bound().bent(List.of(new Mat4())),
                "a pose with too few bones");
        assertThrows(IllegalArgumentException.class, () -> new Follows(List.of(0, 1), List.of(0.5, 0.4)),
                "shares that are not all of a point");
        assertThrows(IllegalArgumentException.class,
                () -> new Follows(List.of(0, 1, 2, 3, 4), List.of(0.2, 0.2, 0.2, 0.2, 0.2)), "five bones");
    }
}
