package com.example.fxsuite.texture.lab;

import com.example.fxsuite.vulkan.form.Board;
import com.example.fxsuite.vulkan.form.Cut;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Random;

/**
 * Things made of boards, for showing wood: a beam whose end is seen, a wall of upright panels and a strip of floor.
 * Each board is sawn its own way from the log, the same every time, so no two are alike; the beam has the pith in
 * it, and the wall's boards run from sawn along the rings to sawn across them.
 */
public record Timbered() {

    /** A beam two metres long and twenty centimetres square, lying along the row, the pith a little off its middle. */
    public Mesh beam() {
        return new Board(new Vec3(0, 0, 0), new Vec3(200, 0, 0), new Vec3(0, 0, 20), new Vec3(0, 20, 0),
                new Cut(300, 4, 20)).formed();
    }

    /** Ten upright panels, each thirty centimetres wide and 2.4 metres high, the first three one of each cut. */
    public Mesh panels() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final Random chance = new Random(1907);
        final double[] turned = {0, 90, 45};
        for (int board = 0; board < 10; board++) {
            final double far = 9 + 16 * chance.nextDouble();
            final double round = board < turned.length ? turned[board] : 90 * chance.nextDouble();
            new Board(new Vec3(-135 + 30 * board, 0, 0), new Vec3(0, 240, 0), new Vec3(29.6, 0, 0),
                    new Vec3(0, 0, 2.4), new Cut(400 * board + 300 * chance.nextDouble(), far, round))
                    .formed(forming);
        }
        return forming.formed();
    }

    /** A floor three metres by 1.8 of planks twelve centimetres wide, their ends staggered. */
    public Mesh floor() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final Random chance = new Random(1908);
        for (int row = 0; row < 15; row++) {
            double from = -150 - 120 * chance.nextDouble();
            while (from < 150) {
                final double to = Math.min(150, from + 150);
                final double least = Math.max(-150, from);
                if (to - least > 1) {
                    new Board(new Vec3((least + to) / 2, 0, -84 + 12 * row), new Vec3(to - least, 0, 0),
                            new Vec3(0, 0, 11.8), new Vec3(0, 2, 0), new Cut(5000 * chance.nextDouble(),
                                    8 + 18 * chance.nextDouble(), 90 * chance.nextDouble())).formed(forming);
                }
                from = to;
            }
        }
        return forming.formed();
    }
}
