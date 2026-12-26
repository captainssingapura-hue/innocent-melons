package com.example.fxsuite.vulkan.term;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A picture read in an expression, worked out by Java from its points: at a point's middle that point, between points
 * the four nearest blended, past an edge the edge; of the layers a thing wears the one asked for, counted from its
 * first; as a colour, a way, or a number. And written for the shader as a reading of the very same place.
 */
class PicturedTest {

    private static final double CLOSE = 1e-9;

    /** Two points each way: red and green over blue and white, the last half solid; and a layer of one grey. */
    private final Layers layers = new Layers(2, List.of(new int[] {0xffff0000, 0xff00ff00, 0xff0000ff, 0x80ffffff},
            new int[] {0xff336699, 0xff336699, 0xff336699, 0xff336699}));

    @Test
    void aPlaceIsTheFourPointsNearestItBlendedAndPastAnEdgeTheEdgeGoesOn() {
        assertArrayEquals(new double[] {1, 0, 0}, colour(0.25, 0.25), CLOSE, "the first point's middle");
        assertArrayEquals(new double[] {0, 1, 0}, colour(0.75, 0.25), CLOSE, "the next across");
        assertArrayEquals(new double[] {0, 0, 1}, colour(0.25, 0.75), CLOSE, "the first of the row under it");
        assertArrayEquals(new double[] {0.5, 0.5, 0}, colour(0.5, 0.25), CLOSE, "half way between two");
        assertArrayEquals(new double[] {0.5, 0.5, 0.5}, colour(0.5, 0.5), CLOSE, "the middle of the four");
        assertArrayEquals(new double[] {0.75, 0.25, 0}, colour(0.375, 0.25), CLOSE, "a quarter of the way");
        assertArrayEquals(new double[] {1, 0, 0}, colour(0, 0), CLOSE, "at the corner, the corner's point");
        assertArrayEquals(new double[] {0, 1, 0}, colour(7, -3), CLOSE, "past two edges, the corner between them");
    }

    @Test
    void aLayerIsCountedFromThePicturesFirstAndPastTheLastIsTheLast() {
        final double[] grey = {0.2, 0.4, 0.6};
        assertArrayEquals(grey, at(new Pictured(1, new Real(0.25), new Real(0.25)).colour().node()), CLOSE);
        assertArrayEquals(grey, at(new Pictured(6, new Real(0.25), new Real(0.25)).colour().node()), CLOSE);
        assertThrows(IllegalArgumentException.class, () -> new Pictured(-1, new Real(0), new Real(0)));
    }

    @Test
    void aWayIsAHalfAndAHalfOfItselfAndANumberIsTheRedAndHowSolidIsKeptBeside() {
        final Pictured first = new Pictured(0, new Real(0.25), new Real(0.25));
        assertArrayEquals(new double[] {1, -1, -1}, at(first.facing().node()), CLOSE);
        assertArrayEquals(new double[] {1}, at(first.number().node()), CLOSE);
        assertArrayEquals(new double[] {128 / 255.0}, at(new Pictured(0, new Real(0.75), new Real(0.75)).solid()
                .node()), CLOSE);
    }

    @Test
    void aPictureOfPlacesOnAThingIsReadWhereThePointIsHoweverTheExpressionIsFolded() {
        final Point at = new Seen().at();
        final Node read = new Pictured(0, at.across().over(100), at.up().over(100)).colour()
                .mixed(new Colour(0, 0, 0), new Real(0.5)).node().folded();
        final Sample there = new Worn().given(new Seen().sample(new Vec3(75, 25, 0), 1), layers);
        assertArrayEquals(new double[] {0, 0.5, 0}, new Reckoning(read).at(there), CLOSE);
        assertArrayEquals(new double[] {0, 0.5, 0}, read.worked(there), CLOSE);
        assertThrows(IllegalStateException.class, () -> read.worked(new Seen().sample(new Vec3(75, 25, 0), 1)),
                "where no pictures are given, none is read");
    }

    @Test
    void theShaderReadsThePictureTheThingWearsAtTheSamePlaceAndLayer() {
        final Writing writing = new Writing();
        writing.named(new Pictured(2, new Seen().at().across(), new Seen().at().up()).colour().node());
        assertEquals(List.of("float t0 = at.x;", "float t1 = at.y;", "vec3 t2 = texture("
                + "pictures[nonuniformEXT(int(worn))], vec3(t0, t1, 2.0), log2(draw.coarsened)).rgb;"),
                writing.lines());
    }

    @Test
    void aPictureIsOfLayersAllOfOneSizeAndKeepsItsOwnCopyOfTheirPoints() {
        assertThrows(IllegalArgumentException.class, () -> new Layers(2, List.of(new int[3])));
        assertThrows(IllegalArgumentException.class, () -> new Layers(2, List.of()));
        final int[] points = {0xffffffff};
        final Layers one = new Layers(1, List.of(points));
        points[0] = 0;
        assertTrue(one.at(0, 0.5, 0.5)[0] > 0.99, "changed after, what was handed over is not changed");
    }

    @Test
    void aPictureMayBeWiderThanItIsTallAndIsReadByItsOwnShape() {
        final Layers wide = new Layers(4, 1, List.of(new int[] {0xff000000, 0xffff0000, 0xff00ff00, 0xff0000ff}));
        assertArrayEquals(new double[] {1, 0, 0, 1}, wide.at(0, 0.375, 0.9), CLOSE, "the second of its one row");
        assertArrayEquals(new double[] {0, 0.5, 0.5, 1}, wide.at(0, 0.75, 0), CLOSE, "half way to the last");
        assertThrows(IllegalArgumentException.class, () -> new Layers(4, 2, List.of(new int[4])));
    }

    private double[] colour(final double across, final double down) {
        return at(new Pictured(0, new Real(across), new Real(down)).colour().node());
    }

    private double[] at(final Node read) {
        return new Reckoning(read).at(new Worn().given(new Sample(), layers));
    }
}
