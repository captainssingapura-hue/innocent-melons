package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.form.Levelled;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Surface;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Looks whose points slide between two heights by a rule: only they are laid out and written otherwise than looks
 * always were; the rule is the same in the shader and in Java's working; and a point that has slid the whole way either
 * way is exactly where it was to come to.
 */
class SlidingTest {

    private final Surface grey = new Surface(new Colour("#808080"), List.of(), new Colour(0, 0, 0), 1);
    /** One at the spot the rule goes by, and nothing as far across as the band's first number says. */
    private final Sliding rule = given -> new Real(1).less(given.from().across()
            .over(given.band().across()));
    private final Mesh flat = new Mesh(List.of(new Vec3(0, 10, 0), new Vec3(50, 12, 0), new Vec3(100, 14, 0)), List.of(
            new Vec3(0, 1, 0), new Vec3(0, 1, 0), new Vec3(0, 1, 0)), List.of(0, 1, 2));

    @Test
    void aLookWhosePointsDoNotSlideIsLaidOutAndWrittenAsItAlwaysWas() {
        final Laid plain = new Laid();
        assertEquals(3, plain.point().fields().size());
        assertEquals(3, plain.copyPlace());
        assertEquals(96, plain.draw().blockBytes());
        assertEquals(plain, plain.sliding(true).sliding(false));
        assertFalse(plain.equals(plain.sliding(true)));
        final String code = new Look(plain, grey).vertex().code();
        assertTrue(code.contains("void main() {\n    vec4 seenFrom = draw.placed * (copied * vec4(point, 1.0));\n"));
        assertFalse(code.contains("lies") || code.contains("band") || code.contains("moved"));
        assertTrue(new Look(plain, grey).outline().isEmpty(), "and is drawn into the sun's picture as all else is");
    }

    @Test
    void aLookWhosePointsSlideIsToldOneHeightMoreOfEachAndNoMoreThanEveryCardTakesWithADraw() {
        final Laid sliding = new Laid().sliding(true);
        final Look look = new Look(sliding, grey, Optional.of(rule));
        assertEquals("lies", sliding.point().fields().getLast().name());
        assertEquals(128, sliding.draw().blockBytes(), "as much as every card takes with each thing drawn");
        assertEquals(new Laid().frame(), sliding.frame(), "a frame is told alike, so both are drawn in one");
        assertEquals(new Laid().copy(), sliding.copy());
        for (final String code : List.of(look.vertex().code(), look.outline().orElseThrow().code())) {
            assertTrue(code.contains("layout(location = 3) in float lies;"));
            assertTrue(code.contains("layout(location = 4) in mat4 copied;"));
            assertTrue(code.contains("vec3 fromEye = (draw.placed * (copied * vec4(point, 1.0))).xyz + draw.moved;"));
            assertTrue(code.contains("vec4(slid, 1.0)"));
        }
        assertTrue(look.vertex().code().contains("    at = on;\n"), "its patterns lie where they lay");
    }

    @Test
    void aLookIsNotLaidOutToSlideWithoutARuleNorGivenOneItIsNotLaidOutFor() {
        assertThrows(IllegalArgumentException.class, () -> new Look(new Laid().sliding(true), grey));
        assertThrows(IllegalArgumentException.class, () -> new Look(new Laid(), grey, Optional.of(rule)));
        assertThrows(IllegalArgumentException.class, () -> new Packed(new Laid().sliding(true).point(), flat),
                "a mesh that knows one height for each point is no mesh for it");
    }

    @Test
    void aPointIsExactlyAtTheOneHeightOrTheOtherAtEitherEndAndBetweenThemBetween() {
        final Levelled levelled = new Levelled(flat, List.of(1.1, 2.2, 3.3));
        assertEquals(flat.points(), levelled.slid(from -> 1).points());
        assertEquals(List.of(1.1, 2.2, 3.3), levelled.slid(from -> 0).points().stream().map(Vec3::y).toList());
        final ToDoubleFunction<Vec3> worked = rule.worked(new Sliding.Told(new Vec3(100, 0, 0), 0, 0));
        final List<Vec3> slid = levelled.slid(worked).points();
        assertEquals(10, slid.get(0).y(), 0, "at the spot it is its own");
        assertEquals((2.2 + 12) / 2, slid.get(1).y(), 1e-12);
        assertEquals(3.3, slid.get(2).y(), 0);
        assertEquals(1, worked.applyAsDouble(new Vec3(-40, 0, 0)), 0, "and past either end is that end");
        assertEquals(flat.points(), new Levelled(flat).slid(worked).points(), "one height known, and nothing slides");
    }
}
