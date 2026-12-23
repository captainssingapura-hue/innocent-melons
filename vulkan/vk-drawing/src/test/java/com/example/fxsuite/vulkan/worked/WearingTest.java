package com.example.fxsuite.vulkan.worked;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Panel;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Direction;
import com.example.fxsuite.vulkan.term.Constant;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A flat plate that wears pictures, as Java works its picture out and with no card: its colour a picture's, and lit as
 * another picture says it faces and not as its form does. A look laid out to read no pictures is refused such a
 * surface, and one that reads none has nothing of them in its shaders.
 */
class WearingTest {

    private static final int SIZE = 64;
    private final Laid laid = new Laid().picturing(true);
    /** Four centimetres each way, its foot at nothing, facing against the world's third way. */
    private final Mesh plate = new Panel(4, 4, 4).formed();
    private final Camera camera = new Orbit(new Vec3(0, 2, 0), 0, 0, 10).camera(40, 1);
    /** The sun low to the plate's right, a white light, with a fifth of white on everything. */
    private final Light side = new Light(new Vec3(-1, 0, 0), new Vec3(0.8, 0.8, 0.8), new Vec3(0.2, 0.2, 0.2));
    private final Vec3 sky = new Vec3(0, 0, 0);
    private final Colour none = new Colour(0, 0, 0);
    /** The left half facing the world's right, where the sun is; the right half the other way. */
    private final Layers parted = new Layers(2, List.of(new int[] {0xffffffff, 0xffffffff, 0xffffffff, 0xffffffff},
            new int[] {0xffff8080, 0xff008080, 0xffff8080, 0xff008080}));

    @Test
    void aPlateWhosePictureFacesTheSunOnItsLeftAndAwayOnItsRightIsBrightAndDark() {
        final Surface worn = new Surface(picture(0).colour(), List.of(), none, 8).facing(picture(1).facing());
        final Picture picture = new Worked(new Look(laid, worn), plate, new Vec3(0, 0, 0), camera, side, sky, 1)
                .wearing(parted).picture(SIZE, SIZE);
        assertEquals(255, picture.part(SIZE / 4, SIZE / 2, 0), 1, "the half that faces the sun");
        assertEquals(51, picture.part(3 * SIZE / 4, SIZE / 2, 0), 1, "the half that faces away: a fifth");
        final Surface plain = new Surface(picture(0).colour(), List.of(), none, 8);
        final Picture flat = new Worked(new Look(laid, plain), plate, new Vec3(0, 0, 0), camera, side, sky, 1)
                .wearing(parted).picture(SIZE, SIZE);
        assertEquals(flat.at(SIZE / 4, SIZE / 2), flat.at(3 * SIZE / 4, SIZE / 2), "said nothing, one flat plate");
        assertEquals(51, flat.part(SIZE / 4, SIZE / 2, 0), 1, "with the sun along it, lit by none of it");
    }

    @Test
    void aWaySaidTheWayTheFormFacesChangesNothingAndItsLengthIsOfNoMatter() {
        final Light slanted = new Light(new Vec3(-1, -1, 1), new Vec3(0.8, 0.7, 0.6), new Vec3(0.2, 0.2, 0.2),
                new Vec3(0.2, 0.4, 0.9), new Vec3(0.3, 0.2, 0.1));
        final Surface shining = new Surface(new Colour(0.5, 0.4, 0.3), List.of(), new Colour(0.5, 0.5, 0.5), 20)
                .mirroring(new Colour(0.1, 0.1, 0.1)).glancing(new Colour(0.8, 0.8, 0.8));
        final Surface said = shining.facing(new Direction(new Constant(new double[] {0, 0, -3})));
        final Picture formed = new Worked(new Look(new Laid(), shining), plate, new Vec3(0, 0, 0), camera, slanted,
                sky, 1).picture(SIZE, SIZE);
        final Picture told = new Worked(new Look(new Laid(), said), plate, new Vec3(0, 0, 0), camera, slanted, sky, 1)
                .picture(SIZE, SIZE);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                assertEquals(formed.at(x, y), told.at(x, y), "at " + x + ", " + y);
            }
        }
        assertNotEquals(formed.at(1, 1), formed.at(SIZE / 2, SIZE / 2), "the plate is there to be seen");
    }

    @Test
    void whichPictureAThingWearsIsToldWithItAndNotInItsLook() {
        final Look look = new Look(laid, new Surface(picture(0).colour(), List.of(), none, 8));
        final Layers red = new Layers(1, List.of(new int[] {0xffff0000}));
        final Layers blue = new Layers(1, List.of(new int[] {0xff0000ff}));
        final Light even = new Light(new Vec3(0, -1, 0), new Vec3(0, 0, 0), new Vec3(1, 1, 1));
        final Worked bare = new Worked(look, plate, new Vec3(0, 0, 0), camera, even, sky, 1);
        assertEquals(0xffff0000, bare.wearing(red).picture(SIZE, SIZE).at(SIZE / 2, SIZE / 2));
        assertEquals(0xff0000ff, bare.wearing(blue).picture(SIZE, SIZE).at(SIZE / 2, SIZE / 2));
    }

    @Test
    void onlyALookLaidOutToReadPicturesIsBoundThemAndAnyOtherIsAsItWas() {
        final Surface worn = new Surface(picture(0).colour(), List.of(), none, 8).facing(picture(1).facing());
        final String code = new Look(laid, worn).fragment().code();
        assertTrue(code.contains("layout(set = 1, binding = 0) uniform sampler2DArray pictures[];"));
        assertTrue(code.contains("vec3 faced = "));
        assertFalse(code.contains("normalize(faces)"), "nothing goes by the way its form faces");
        assertThrows(IllegalStateException.class, () -> new Look(new Laid(), worn).fragment());
        final Look plain = new Look(new Laid(), new Surface(new Colour(1, 0, 0), List.of(), none, 8));
        for (final String shader : List.of(plain.fragment().code(), plain.vertex().code())) {
            assertFalse(shader.contains("pictures") || shader.contains("wears") || shader.contains("worn")
                    || shader.contains("faced"), shader);
        }
        assertEquals(new Laid().draw(), laid.draw(), "what a thing is told is laid out alike for both");
        assertEquals(new Laid().copy(), laid.copy(), "and so is a copy");
        assertTrue(new Look(laid, worn).vertex().code().contains("worn = wears > 0.0 ? wears : draw.wears;"));
        assertEquals(new Laid(true).picturing(true), new Laid().picturing(true).asking(true));
        assertNotEquals(new Laid(), laid);
    }

    /** The plate's own picture {@code layer}, laid over the whole of it, its top at the plate's top. */
    private Pictured picture(final int layer) {
        final Point at = new Seen().at();
        return new Pictured(layer, at.across().over(4).plus(new Real(0.5)), new Real(1).less(at.up().over(4)));
    }
}
