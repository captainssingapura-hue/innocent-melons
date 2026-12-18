package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A box each of whose faces lays a pattern as that face lies. */
class BlockTest {

    private final Mesh mesh = new Block(new Vec3(100, 0, 40), new Vec3(130, 300, 640)).formed();

    @Test
    void itIsTheBoxItWasSaidToBeFacingOutward() {
        assertEquals(12, mesh.triangles());
        assertEquals(2 * (30 * 300 + 30 * 600 + 300 * 600), mesh.area(), 1e-6);
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            final Vec3 from = mesh.corner(triangle, 0).minus(new Vec3(115, 150, 340));
            assertTrue(mesh.crossed(triangle).dot(mesh.facing(triangle, 0)) > 0, "wound as it faces");
            assertTrue(from.dot(mesh.facing(triangle, 0)) > 0, "and facing out");
        }
    }

    @Test
    void onEveryUprightFaceAPatternRunsAlongTheFaceAndUpAndOnALevelOneAlongAndAcrossIt() {
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            final Vec3 facing = mesh.facing(triangle, 0);
            double along = 0;
            double up = 0;
            for (int which = 0; which < 3; which++) {
                final Vec3 on = mesh.on(triangle, which);
                final Vec3 at = mesh.corner(triangle, which);
                assertEquals(mesh.on(triangle, 0).z(), on.z(), 1e-9, "one depth to a face");
                assertEquals(Math.abs(facing.y()) > 0.5 ? at.z() : at.y(), on.y(), 1e-9);
                assertEquals(Math.abs(facing.x()) > 0.5 ? at.z() : at.x(), on.x(), 1e-9);
                along = Math.max(along, Math.abs(on.x() - mesh.on(triangle, 0).x()));
                up = Math.max(up, Math.abs(on.y() - mesh.on(triangle, 0).y()));
            }
            assertTrue(along > 1 && up > 1, "the pattern's two ways both run over the face: " + facing);
        }
    }
}
