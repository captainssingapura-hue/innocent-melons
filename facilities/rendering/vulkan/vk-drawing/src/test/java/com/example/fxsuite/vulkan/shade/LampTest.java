package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A light as the renderer is handed it, held to arithmetic: far off, an oblong gives as much as its brightness times
 * its area over the square of the distance, by the two cosines; close to, never more than its own face; behind its
 * face, nothing; and everywhere in front of a surface, what a sum over a fine grid of spots on it gives, nearly. And
 * lights laid out for a shader: each cell lists the lights that reach into it, the strongest first, and not a light
 * all of the cell is behind.
 */
class LampTest {

    private static final double NITS = 2_000;
    private static final Vec3 WHITE = new Vec3(NITS, NITS, NITS);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** An oblong {@code wide} centimetres square, its middle at {@code high} over the floor's middle, facing down. */
    private Lamp facingDown(final double wide, final double high) {
        return new Lamp(new Vec3(0, high, 0), new Vec3(wide / 2, 0, 0), new Vec3(0, 0, wide / 2), WHITE);
    }

    @Test
    void farOffAnOblongGivesItsBrightnessTimesItsAreaOverTheSquareOfTheDistance() {
        final Lamp lamp = facingDown(20, 300);
        assertTrue(lamp.facing().y() < -0.999, "across crossed with up faces down: " + lamp.facing());
        final double square = NITS * (0.2 * 0.2) / (Math.PI * 3 * 3) * lamp.eased(300);
        assertEquals(square, lamp.gives(new Vec3(0, 0, 0), UP).y(), square * 5e-3, "square on, at three metres");
        final double further = NITS * (0.2 * 0.2) / (Math.PI * 6 * 6) * lamp.eased(600);
        assertEquals(further, lamp.gives(new Vec3(0, -300, 0), UP).y(), further * 5e-3, "at six metres");
        // four metres aside and three below: both cosines three fifths
        final double slanted = NITS * (0.2 * 0.2) * 0.6 * 0.6 / (Math.PI * 5 * 5) * lamp.eased(500);
        assertEquals(slanted, lamp.gives(new Vec3(400, 0, 0), UP).y(), slanted * 5e-3, "slanted");
    }

    @Test
    void closeToItNeverGivesMoreThanItsOwnFaceAndBehindItNothing() {
        final Lamp lamp = facingDown(100, 0.5);
        final double close = lamp.gives(new Vec3(0, 0, 0), UP).y();
        assertTrue(close <= NITS && close > 0.9 * NITS, "nearly all its face, never more: " + close);
        assertEquals(0, lamp.gives(new Vec3(0, 50, 0), UP).y(), "behind its face");
        assertEquals(0, lamp.gives(new Vec3(0, 0, 0), UP.times(-1)).y(), "a surface turned from it");
        assertEquals(0, lamp.gives(new Vec3(lamp.reach() + 1, 0, 0), UP).y(), "past its reach");
    }

    @Test
    void wholeInFrontOfASurfaceItGivesWhatASumOverItsSpotsGives() {
        double largest = 0;
        String where = "";
        for (final double high : new double[] {30, 60, 120, 250}) {
            for (final double aside : new double[] {0, 50, 100, 200}) {
                final Lamp lamp = facingDown(100, high);
                final Vec3 at = new Vec3(aside, 0, 30);
                final double worked = lamp.gives(at, UP).y();
                final double summed = summed(lamp, at, UP);
                final double apart = Math.abs(worked - summed) / summed;
                if (apart > largest) {
                    largest = apart;
                    where = high + " cm under, " + aside + " cm aside";
                }
            }
        }
        // standing upright, half of it under the floor's level: what is under is cut off
        final Lamp upright = new Lamp(new Vec3(0, 20, 100), new Vec3(50, 0, 0), new Vec3(0, 50, 0), WHITE);
        final Vec3 before = new Vec3(30, 0, 160);
        final double cut = Math.abs(upright.gives(before, UP).y() - summed(upright, before, UP))
                / summed(upright, before, UP);
        if (cut > largest) {
            largest = cut;
            where = "standing half under the floor";
        }
        System.out.printf("a light of a metre square as worked out whole against a sum over its spots: %.2f%% apart"
                + " at the most, %s%n", 100 * largest, where);
        assertTrue(largest < 0.01, "within a hundredth: " + largest + " at " + where);
    }

    /** What {@code lamp} gives a white surface at {@code at} facing {@code faces}, summed over 400 by 400 spots. */
    private double summed(final Lamp lamp, final Vec3 at, final Vec3 faces) {
        final int spots = 400;
        double sum = 0;
        for (int i = 0; i < spots; i++) {
            for (int j = 0; j < spots; j++) {
                final Vec3 spot = lamp.middle().plus(lamp.across().times(2 * (i + 0.5) / spots - 1))
                        .plus(lamp.up().times(2 * (j + 0.5) / spots - 1));
                final Vec3 toward = spot.minus(at);
                final double far = toward.length();
                final double square = Math.max(faces.dot(toward) / far, 0);
                final double facing = Math.max(-lamp.facing().dot(toward) / far, 0);
                sum += square * facing / (far * far);
            }
        }
        return NITS * lamp.area() / (spots * spots) * sum / Math.PI * lamp.eased(lamp.middle().minus(at).length());
    }

    @Test
    void eachCellListsTheLightsThatReachIntoItStrongestFirstAndNoneItIsAllBehind() {
        final Lamp near = new Lamp(new Vec3(0, 300, 0), new Vec3(100, 0, 0), new Vec3(0, 100, 0), WHITE);
        final Lamp weak = new Lamp(new Vec3(500, 300, 0), new Vec3(10, 0, 0), new Vec3(0, 10, 0), WHITE);
        final float[] packed = new Lamping(List.of(near, weak)).packed();
        assertEquals(2, packed[5], "two lights");
        final double side = packed[2];
        final int across = (int) packed[3];
        final int listed = (int) packed[6];
        // the cell just before the larger light, which faces along: both reach it, the stronger first
        final int before = cell(packed, 10, 200);
        assertEquals(0, packed[4 * listed + 4 * before], "the stronger first");
        assertEquals(1, packed[4 * listed + 4 * before + 1], "then the weaker");
        // a cell well behind both, which face along: neither
        final int behind = cell(packed, 0, -2_000);
        assertEquals(-1, packed[4 * listed + 4 * behind], "nothing behind them, side " + side + ", " + across);
    }

    /** Which cell {@code across} and {@code along} centimetres are in, of what {@code packed} lays out. */
    private int cell(final float[] packed, final double across, final double along) {
        final int column = (int) Math.floor((across - packed[0]) / packed[2]);
        final int row = (int) Math.floor((along - packed[1]) / packed[2]);
        return row * (int) packed[3] + column;
    }
}
