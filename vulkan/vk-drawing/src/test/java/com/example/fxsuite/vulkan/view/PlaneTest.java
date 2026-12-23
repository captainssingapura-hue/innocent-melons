package com.example.fxsuite.vulkan.view;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An oblong of a plane looked at straight on: its middle in the middle of its picture, its edges at the picture's
 * edges, right to the right and up at the top, and how deep a point is drawn how high it stands; its parts each showing
 * a part of it; and it as a sheet, out of the plane by what is said, its points saying where in the picture they are.
 */
class PlaneTest {

    private static final double CLOSE = 1e-9;

    /** A slope of 30 degrees looking back along the world and up, 80 wide and 40 up it. */
    private final Vec3 middle = new Vec3(500, 300, -200);
    private final Vec3 across = new Vec3(1, 0, 0);
    private final Vec3 up = new Vec3(0, 0.5, Math.sqrt(0.75));
    private final Plane plane = new Plane(middle, across, up, 80, 40, 6, 2);

    @Test
    void outOfItIsTowardWhoeverSeesAcrossItToTheRightAndUpItAtTheTop() {
        final Vec3 out = plane.out();
        assertEquals(1, out.length(), CLOSE);
        assertEquals(-0.5, out.z(), CLOSE, "back along the world, toward whoever looks along it");
        assertEquals(Math.sqrt(0.75), out.y(), CLOSE, "and up");
    }

    @Test
    void itsEdgesAreThePicturesAndHowDeepAPointIsDrawnIsHowHighItStands() {
        same(new Vec3(0, 0, 0.25), shown(plane, 0, 0, 0));
        same(new Vec3(1, 0, 0.25), shown(plane, 40, 0, 0));
        same(new Vec3(0, -1, 0.25), shown(plane, 0, 20, 0));
        same(new Vec3(0, 0, 1), shown(plane, 0, 0, 6));
        same(new Vec3(0, 0, 0), shown(plane, 0, 0, -2));
        assertEquals(3, plane.high(plane.share(3)), CLOSE);
        assertEquals(0.625, plane.share(3), CLOSE);
    }

    @Test
    void eachOfItsPartsShowsItsOwnPartOfIt() {
        final Plane part = plane.part(3, 0, 4);
        assertEquals(20, part.wide(), CLOSE);
        assertEquals(10, part.tall(), CLOSE);
        same(new Vec3(1, -1, 0.25), shown(part, 40, 20, 0));
        same(new Vec3(-1, 1, 0.25), shown(part, 20, 10, 0));
    }

    @Test
    void asASheetItFacesOutAndEachOfItsPointsSaysWhereInThePictureItIs() {
        final Mesh sheet = plane.sheet(4);
        assertEquals(2, sheet.triangles());
        for (int point = 0; point < 4; point++) {
            final Vec3 from = sheet.points().get(point).minus(middle);
            assertEquals(4, from.dot(plane.out()), CLOSE);
            assertEquals(from.dot(across) / 80 + 0.5, sheet.ons().get(point).x(), CLOSE);
            assertEquals(0.5 - from.dot(up) / 40, sheet.ons().get(point).y(), CLOSE);
        }
        assertTrue(sheet.crossed(0).dot(plane.out()) > 0 && sheet.crossed(1).dot(plane.out()) > 0);
        assertEquals(80 * 40, sheet.area(), 1e-6);
    }

    @Test
    void waysThatAreNotSquareOrNotOneLongAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Plane(middle, across, new Vec3(0.1, 1, 0), 1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Plane(middle, across, up.times(2), 1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Plane(middle, across, up, 0, 1, 1, 1));
    }

    /** Where what is so far across, up and out of the plane falls in the picture of {@code part}. */
    private Vec3 shown(final Plane part, final double right, final double higher, final double out) {
        return part.seen(plane).clip(across.times(right).plus(up.times(higher)).plus(plane.out().times(out))).shown();
    }

    private void same(final Vec3 expected, final Vec3 found) {
        assertEquals(0, expected.minus(found).length(), CLOSE, expected + " and " + found);
    }
}
