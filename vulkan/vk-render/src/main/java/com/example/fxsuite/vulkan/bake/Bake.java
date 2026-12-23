package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.term.Fact;

import java.util.List;

/**
 * Pictures of a thing seen straight on through a plane, one to each of {@code facts} in their order, each {@code width}
 * points across and {@code height} down, row by row from the top, as the card takes them; and how high the thing
 * stands on the whole, as a share of what the plane looks through. Where nothing of the thing was seen, a point says
 * what the nearest that was says, so that nothing else shows at an edge read between points; only its cover is nothing.
 */
public record Bake(int width, int height, List<Fact> facts, List<int[]> pictures, double mean) {

    public Bake {
        facts = List.copyOf(facts);
        pictures = List.copyOf(pictures);
        for (final int[] picture : pictures) {
            if (picture.length != width * height) {
                throw new IllegalArgumentException("a picture of a bake is " + width + " points by " + height
                        + ", and not " + picture.length + " in all");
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

    /** All of it as one picture to be worn, a layer to each fact, in their order. */
    public Layers worn() {
        return new Layers(width, height, pictures);
    }
}
