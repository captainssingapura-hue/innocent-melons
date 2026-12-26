package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Allround;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Sample;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Worn;
import com.example.fxsuite.vulkan.view.Skyways;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cards turned to the eye, and surfaces that are not there all over: only a look that asks for either is written
 * otherwise than looks always were; and what a card that shows a thing from every side reads of its sheet is each of
 * the three pictures the eye's way lies among, by the very shares the ways themselves are reckoned by.
 */
class TurningTest {

    private final Surface grey = new Surface(new Colour("#808080"), List.of(), new Colour(0, 0, 0), 1);
    private final Skyways ways = new Skyways(5, 2);
    private final Allround.Sheet sheet = new Allround.Sheet(List.of(Fact.COLOUR, Fact.RELIEF), ways, 0.25, 1, 1, 0);

    @Test
    void aLookThatAsksForNeitherIsWrittenAsItAlwaysWas() {
        for (final Laid plain : List.of(new Laid(), new Laid(true), new Laid(true).picturing(true))) {
            assertEquals(3, plain.passed().fields().size());
            assertEquals(plain, plain.turning(true).turning(false));
            assertFalse(plain.equals(plain.turning(true)));
            final Look look = new Look(plain, grey);
            assertTrue(look.vertex().code().contains("    vec4 seenFrom = draw.placed * (copied * vec4(point, 1.0));\n"
                    + "    at = on;\n"));
            for (final String code : List.of(look.vertex().code(), look.fragment().code())) {
                assertFalse(code.contains("turned;") || code.contains("discard") || code.contains("there"), code);
            }
            assertTrue(look.fragment().code().contains("frame.beam * vec4(from + normalize(faces) * frame.eased.x, "));
        }
    }

    @Test
    void aCardIsToldNoMoreThanAnyThingIsAndTakesOnlyWhereItsCornersAre() {
        final Laid turning = new Laid().turning(true);
        assertEquals(new Laid().frame(), turning.frame());
        assertEquals(new Laid().draw(), turning.draw());
        assertEquals(new Laid().copy(), turning.copy());
        assertEquals(new Laid().point(), turning.point());
        assertEquals("turned", turning.passed().fields().getLast().name());
        assertEquals(List.of("point"), turning.taking());
        final String code = new Look(turning, grey).vertex().code();
        assertFalse(code.contains("facing") || code.contains("in vec3 on;"));
    }

    @Test
    void aSurfaceThatIsOnlySomewhereThrowsAwayTheRestAndStandsAlone() {
        final Surface cut = grey.onlyWhere(new Seen().at().across());
        final String code = new Look(new Laid(true), cut).fragment().code();
        assertTrue(code.contains("bool there = at.x >= 0.5;") || code.contains(" >= 0.5;"), code);
        assertEquals(2, code.split("discard;", -1).length);
        assertTrue(code.contains("if (frame.rays.y > 0.0 && there) {"), "and asks nothing where it is not");
        assertFalse(new Look(new Laid(true), cut).mixed(), "it is solid where it is");
        assertThrows(IllegalArgumentException.class, () -> cut.above(grey, new Real(0.5)));
    }

    /** A sheet each of whose pictures is as much there as {@code each} says, all over. */
    private Layers pictured(final double[] each) {
        final int points = 20;
        final int[] relief = new int[points * points];
        for (int at = 0; at < relief.length; at++) {
            final int column = at % points / (points / ways.across());
            final int row = at / points / (points / ways.across());
            relief[at] = Share.COVER.packed(each[row * ways.across() + column]);
        }
        final int[] white = new int[points * points];
        Arrays.fill(white, 0xffffffff);
        return new Layers(points, List.of(white, relief));
    }

    private Sample seen(final Vec3 way, final double round, final Layers worn) {
        // the thing stands so far round, and the eye looks at it from a way in its own frame
        final double cosine = Math.cos(round);
        final double sine = Math.sin(round);
        return new Worn().given(new Seen().sample(new Vec3(0, 0, 0), 0).with("faces", way.x() * cosine - way.z() * sine,
                way.y(), way.x() * sine + way.z() * cosine).with("turned", cosine, sine, 100), worn);
    }

    @Test
    void whatIsReadIsEachPictureByTheShareItsWayHas() {
        final Random chance = new Random(9);
        final double[] each = new double[25];
        for (int one = 0; one < each.length; one++) {
            each[one] = Math.round(chance.nextDouble() * 255) / 255.0;
        }
        final Layers worn = pictured(each);
        final Reckoning there = new Reckoning(new Allround(sheet, 0, 1).there().node().folded());
        for (int one = 0; one < 400; one++) {
            final double up = one % 7 == 0 ? 0 : chance.nextDouble();
            final double round = chance.nextDouble() * 2 * Math.PI;
            final Vec3 way = new Vec3(Math.sqrt(1 - up * up) * Math.cos(round), up, Math.sqrt(1 - up * up)
                    * Math.sin(round));
            final double told = ways.near(way).stream().mapToDouble(near -> near.share() * each[near.row() * 5
                    + near.column()]).sum();
            assertEquals(told, there.at(seen(way, chance.nextDouble() * 7, worn))[0], 1e-4, way.toString());
        }
    }

    @Test
    void theNearestCountsForMoreWhereItIsAskedToAndAllAreStillOne() {
        final double[] all = new double[25];
        Arrays.fill(all, 1);
        final Reckoning there = new Reckoning(new Allround(sheet, 0, 3).there().node().folded());
        assertEquals(1, there.at(seen(new Vec3(0.3, 0.5, 0.7).unit(), 1, pictured(all)))[0], 1e-6);
    }
}
