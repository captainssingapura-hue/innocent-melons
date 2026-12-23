package com.example.fxsuite.vulkan.term;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A bake as a surface reads it: each fact from its own layer, each number of its shape from the byte it was packed in;
 * its colour told by whoever wears it, but for what of it is its own; and which way it faces turned from the plane it
 * was baked on into the ways of whatever surface wears it, wherever that faces.
 */
class BakedTest {

    private static final double CLOSE = 1e-9;
    private static final double EIGHT = 0.5 / 255;

    private final List<Fact> facts = List.of(Fact.COLOUR, Fact.FACING, Fact.RELIEF);
    private final Baked baked = new Baked(facts, new Real(0.5), new Real(0.5));

    @Test
    void eachNumberOfAShapeIsReadFromWhereItWasPacked() {
        final int point = Share.HEIGHT.packed(0.2) | Share.SHADE.packed(0.4) | Share.OWN.packed(0.6)
                | Share.COVER.packed(0.8);
        final double[] put = {0.2, 0.4, 0.6, 0.8};
        for (final Share share : Share.values()) {
            assertEquals(put[share.ordinal()], share.of(point), CLOSE, share.name());
            assertEquals(put[share.ordinal()], at(baked.share(share).node(), 0, 0, point)[0], CLOSE, share.name());
        }
        assertThrows(IllegalArgumentException.class, () -> new Baked(List.of(Fact.COLOUR), new Real(0), new Real(0))
                .facing());
    }

    @Test
    void aColourToldIsTakenByAllOfItButWhatIsItsOwn() {
        // of white it was a half and a tenth, and the tenth is its own
        final int colour = 0xff000000 | 0x999999;
        final double[] told = at(baked.told(new Colour(0.5, 0.2, 1)).node(), colour, 0, Share.OWN.packed(0.1));
        assertArrayEquals(new double[] {0.35, 0.2, 0.6}, told, 2 * EIGHT);
    }

    @Test
    void aWaySaidRelativeToTheSurfaceTurnsWithIt() {
        final Vec3 half = new Vec3(0.6, 0, 0.8);
        // a wall looking back along the world, to whoever looks at it the world's right is its right
        same(new Vec3(0.6, 0, -0.8), upon(half, new Vec3(0, 0, -1)));
        // turned to look along the world, its right is the world's left
        same(new Vec3(-0.6, 0, 0.8), upon(half, new Vec3(0, 0, 1)));
        same(new Vec3(0.8, 0, 0.6), upon(half, new Vec3(1, 0, 0)));
        // a slope: up it, and out of it
        final double steep = Math.toRadians(28);
        final Vec3 out = new Vec3(0, Math.cos(steep), -Math.sin(steep));
        same(out, upon(new Vec3(0, 0, 1), out));
        same(new Vec3(0, Math.sin(steep), Math.cos(steep)), upon(new Vec3(0, 1, 0), out));
        same(out, upon(new Vec3(0, 0, 1), out.times(7)));
    }

    @Test
    void aSurfaceThatLiesLevelTakesTheWorldsRightAndAheadForItsOwn() {
        same(new Vec3(0.6, 0.8, 0), upon(new Vec3(0.6, 0, 0.8), new Vec3(0, 1, 0)));
        same(new Vec3(0, 0.8, 0.6), upon(new Vec3(0, 0.6, 0.8), new Vec3(0, 1, 0)));
    }

    @Test
    void theSunComesUpOverAPointsHorizonTheWayItStands() {
        final int horizon = Toward.RIGHT.packed(0.4) | Toward.LEFT.packed(0) | Toward.UP.packed(0.2)
                | Toward.DOWN.packed(0.2);
        for (final Toward toward : Toward.values()) {
            assertEquals(toward == Toward.RIGHT ? 0.4 : toward == Toward.LEFT ? 0 : 0.2, toward.of(horizon), EIGHT);
        }
        // on a wall that looks back along the world, whose right is the world's
        assertEquals(0.5, sunned(horizon, 36, 1, 0), 0.01, "on its horizon to the right");
        assertEquals(1, sunned(horizon, 36, -1, 0), "with nothing to the left to hide it");
        assertEquals(1, sunned(horizon, 73, 1, 0), 0.01, "twice as high");
        assertEquals(0, sunned(horizon, 0, 1, 0), 0.01, "along the wall");
        assertEquals(0.5, sunned(horizon, 18, 0, 1), 0.01, "on its horizon above");
        assertEquals(0.5, sunned(horizon, 27, Math.sqrt(0.5), -Math.sqrt(0.5)), 0.01, "half way between two of them");
    }

    /** How much sun a point of {@code horizon} has, it standing {@code high} degrees out from a wall, so far aside. */
    private double sunned(final int horizon, final double high, final double right, final double up) {
        final double along = Math.cos(Math.toRadians(high));
        final double out = Math.sin(Math.toRadians(high));
        return new Reckoning(new Baked(List.of(Fact.HORIZON), new Real(0.5), new Real(0.5)).sunned(new Upon()).node())
                .at(new Worn().given(new Sample().with("faces", 0, 0, -1).with("frame.sunTowards", -right * along, -up
                        * along, out), new Layers(1, List.of(new int[] {horizon}))))[0];
    }

    private Vec3 upon(final Vec3 said, final Vec3 faces) {
        final double[] way = new Reckoning(new Upon().facing(new Direction(new Constant(new double[] {said.x(),
                said.y(), said.z()}))).node()).at(new Sample().with("faces", faces.x(), faces.y(), faces.z()));
        return new Vec3(way[0], way[1], way[2]);
    }

    private double[] at(final Node read, final int colour, final int facing, final int relief) {
        return new Reckoning(read).at(new Worn().given(new Sample(), new Layers(1, List.of(new int[] {colour},
                new int[] {facing}, new int[] {relief}))));
    }

    private void same(final Vec3 expected, final Vec3 found) {
        assertEquals(0, expected.minus(found).length(), CLOSE, expected + " and " + found);
    }
}
