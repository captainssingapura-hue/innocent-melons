package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.device.Pictures;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Layers;

import java.util.List;

/**
 * Pictures of a thing seen straight on through a plane, one to each of {@code facts} in their order, each {@code size}
 * points across and as many down, row by row from the top, as a stack of pictures takes them; and how high the thing
 * stands on the whole, as a share of what the plane looks through. Where nothing of the thing was seen, a point says
 * what the nearest that was says, so that nothing else shows at an edge read between points; only its cover is nothing.
 */
public record Bake(int size, List<Fact> facts, List<int[]> pictures, double mean) {

    public Bake {
        facts = List.copyOf(facts);
        pictures = List.copyOf(pictures);
        for (final int[] picture : pictures) {
            if (picture.length != size * size) {
                throw new IllegalArgumentException("a picture of a bake is " + size + " points each way, and not "
                        + picture.length + " in all");
            }
        }
        if (facts.size() != pictures.size()) {
            throw new IllegalArgumentException(pictures.size() + " pictures of " + facts);
        }
    }

    /** The picture of {@code fact}. */
    public int[] picture(final Fact fact) {
        return pictures.get(facts.indexOf(fact));
    }

    /** What the pictures come to from so far off that all of each is one point: each the mean of its points. */
    public Layers afar() {
        return new Layers(1, pictures.stream().map(picture -> {
            final long[] sums = new long[Integer.BYTES];
            for (final int point : picture) {
                for (int part = 0; part < sums.length; part++) {
                    sums[part] += point >>> Byte.SIZE * part & 0xff;
                }
            }
            int mean = 0;
            for (int part = 0; part < sums.length; part++) {
                mean |= (int) (sums[part] / picture.length) << Byte.SIZE * part;
            }
            return new int[] {mean};
        }).toList());
    }

    /** {@code stack}'s layers from {@code first} on made these pictures: what a thing told that layer then wears. */
    public void put(final Pictures stack, final int first) {
        for (int one = 0; one < pictures.size(); one++) {
            stack.filled(first + one, pictures.get(one));
        }
    }
}
