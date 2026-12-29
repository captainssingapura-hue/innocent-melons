package com.example.fxsuite.texture.materials;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Constant;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whatever is in the tree of materials is already shaded: every leaf has a surface, and a look can be written from
 * it; what the tree says mirrors, mirrors, and nothing else does; and what it says gives light, gives light, and
 * nothing else does.
 */
class ShadesTest {

    private final Shades shades = new Shades();

    @Test
    void everyLeafOfTheTreeHasASurfaceAndALookIsWrittenFromIt() {
        assertEquals(64, new Materials().tree().leaves().size());
        for (final Leaf<?> leaf : new Materials().tree().leaves()) {
            final Surface surface = shades.of((Material) leaf);
            final Look look = new Look(new Laid(), surface);
            assertTrue(look.fragment().code().contains("shown = vec4("), leaf.title() + " has its shader");
        }
    }

    @Test
    void whatTheTreeSaysMirrorsMirrorsAndWhatItSaysGivesLightGivesLight() {
        for (final Leaf<?> leaf : new Materials().tree().leaves()) {
            final Surface surface = shades.of((Material) leaf);
            assertEquals(leaf.answer(Mirroring.class).isPresent(), !dark(surface.mirror().node()),
                    leaf.title() + " mirrors, or does not, as its branch says");
            assertEquals(leaf.answer(Glowing.class).isPresent(), !dark(surface.glow().node()),
                    leaf.title() + " gives light, or does not, as its branch says");
        }
        assertFalse(dark(shades.of(new Materials.Steel()).mirror().node()));
    }

    private double[] floor(final double covers) {
        final double[] mean = new double[3];
        for (int place = 0; place < 200; place++) {
            final double[] there = new Reckoning(shades.of(new Materials.ForestFloor()).colour().node()).at(new Seen()
                    .sample(new Vec3(3_700.0 * place, 700.0 * place, 5_300.0 * place), covers));
            for (int part = 0; part < 3; part++) {
                mean[part] += there[part] / 200;
            }
        }
        return mean;
    }

    @Test
    void aWoodsFloorIsBrownUnderfootAndGreenFromAMountainside() {
        final double[] near = floor(2);
        final double[] far = floor(400);
        assertTrue(near[0] > near[1] + 0.05 && near[1] > near[2], "brown: " + Arrays.toString(near));
        assertTrue(far[1] > far[0] + 0.05 && far[1] > far[2], "green: " + Arrays.toString(far));
    }

    /** Whether a colour is nothing at all: no red, green or blue. */
    private boolean dark(final com.example.fxsuite.vulkan.term.Node colour) {
        return colour instanceof Constant constant && constant.numbers().stream().allMatch(part -> part == 0);
    }
}
