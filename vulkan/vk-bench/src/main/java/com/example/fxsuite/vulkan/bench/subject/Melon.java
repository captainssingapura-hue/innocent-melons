package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A watermelon, as it is carried in both hands: lying across, a hand at each end. It is a figure's own prop, so
 * it is made of what figures are made of: slices of a drum, each as wide as the melon is there, in a melon's
 * greens. It stands for a melon and is not the melon the trials roll; that one is carried as itself. Every size
 * of it is for a figure 1.88 m tall.
 *
 * @param times how many times that size the figure carrying it is
 */
public record Melon(double times) {

    /** How long it is, how thick at its middle, and into how many slices it is cut. */
    private static final double LONG = 31;
    private static final double THICK = 23;
    private static final int SLICES = 9;

    /** Its parts, its ends between {@code left} and {@code right}, the palms holding it, in the figure's frame. */
    public List<Courier.Placed> between(final Vec3 left, final Vec3 right) {
        return shaped(new Mat4(left.plus(right).times(0.5)).times(new Sized(times).matrix()), LONG, THICK);
    }

    /**
     * A melon so long across and so thick, as slices of a drum: its middle and how it is turned as {@code stands}
     * says, its long way lying across that frame.
     */
    public List<Courier.Placed> shaped(final Mat4 stands, final double length, final double thick) {
        // a drum stands upright: turned a quarter about the way ahead, it lies across
        final Mat4 lying = stands.times(new Turned(new Vec3(0, 0, 1), 90).matrix());
        final List<Courier.Placed> slices = new ArrayList<>();
        for (int slice = 0; slice < SLICES; slice++) {
            final double along = ((slice + 0.5) / SLICES - 0.5) * length;
            final double round = thick * Math.sqrt(Math.max(0.05, 1 - 4 * along * along / (length * length)));
            slices.add(new Courier.Placed(Tone.PAINT, lying.times(new Mat4(new Vec3(0, along, 0)))
                    .times(new Sized(round, length / SLICES, round).matrix()), true,
                    slice % 2 == 0 ? new Vec3(0.05, 0.22, 0.08) : new Vec3(0.12, 0.42, 0.14)));
        }
        return slices;
    }
}
