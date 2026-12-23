package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Sample;
import com.example.fxsuite.vulkan.term.Scatter;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Tint;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A look made for baking: its shaders say one fact of a thing and nothing of any light; rays are asked only for how
 * much sky a point sees and how high its horizon is, and only where a look asks any. And a surface told how much of the
 * sky it sees, which is where that comes to be read, lit by so much less of the light on everything and by as much of
 * the sun.
 */
class TakenTest {

    private final Seen seen = new Seen();
    private final Surface surface = new Surface(new Tint().colour(), List.of(new Term("squares", new Colour(1, 0, 0),
            new Scatter(seen.at().across().floored(), seen.at().up().floored(), 3, 1).settling(seen.covers()), 1)),
            new Colour(0.5, 0.5, 0.5), 20).mirroring(new Colour(0.1, 0.1, 0.1));

    @Test
    void nothingOfAnyLightHasAPartInIt() {
        for (final Taken.What what : Taken.What.values()) {
            final String code = body(new Taken(new Laid(true), surface, what, 4));
            for (final String light : List.of("sun", "ambient", "sky", "ground", "mirrors", "lamps", "depths")) {
                assertFalse(code.contains(light), what + " reads " + light + ": " + code);
            }
            assertTrue(code.contains(", 0.0);"), "what it covers is left not solid");
        }
        assertTrue(body(new Taken(new Laid(), surface, Taken.What.COLOUR, 4)).contains("draw.tint"));
    }

    @Test
    void raysAreAskedOnlyForWhatStandsAboutAPointAndOnlyWhereALookAsksAny() {
        for (final Taken.What what : Taken.What.values()) {
            assertEquals(what.asks(), body(new Taken(new Laid(true), surface, what, 4)).contains(
                    "rayQueryInitializeEXT"), what.name());
            assertFalse(body(new Taken(new Laid(), surface, what, 4)).contains("rayQuery"), what.name());
        }
    }

    @Test
    void whatIsSeenThroughIsNotBaked() {
        assertThrows(IllegalArgumentException.class, () -> new Taken(new Laid(), surface.clear(0.5),
                Taken.What.COLOUR, 4));
    }

    @Test
    void aSurfaceThatSeesPartOfTheSkyIsLitByThatMuchOfTheLightOnEverythingAndByAllOfTheSun() {
        final Surface white = new Surface(new Colour(1, 1, 1), List.of(), new Colour(0, 0, 0), 1);
        final Light light = new Light(new Vec3(0, -1, 0), new Vec3(0.5, 0.5, 0.5), new Vec3(0.4, 0.4, 0.4));
        assertEquals(0.9, lit(white, light), 1e-9);
        assertEquals(0.6, lit(white.shaded(new Real(0.25)), light), 1e-9);
        assertEquals(0.225, lit(white.shaded(new Real(0.25), new Real(0.25)), light), 1e-9, "told of the sun as well");
        assertThrows(IllegalArgumentException.class, () -> white.shaded(new Real(1)).above(white, new Real(1)));
    }

    private double lit(final Surface of, final Light light) {
        final Look look = new Look(new Laid(), of);
        final Sample there = look.lighting().given(seen.sample(new Vec3(0, 10, 0), 0), new Vec3(0, 1, 0),
                new Vec3(0, -90, 100), light);
        return look.lit().worked(there)[0];
    }

    /** What its shader for each pixel does, what it declares left out. */
    private String body(final Taken taken) {
        final String code = taken.fragment().code();
        return code.substring(code.indexOf("void main()"));
    }
}
