package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.form.Layers;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import org.lwjgl.vulkan.VkSamplerCreateInfo;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

import static org.lwjgl.vulkan.VK13.*;

/**
 * Every picture the card keeps for things to wear ({@link Print}), and the one long list of them that all looks that
 * read any are bound ({@link Listing}). A picture made is given the lowest place that is free, and its place is free
 * again when it goes. A place with no picture is white, as the first always is, the place of a thing that wears none:
 * so a thing told a place whose picture has gone is seen to be wrong, and nothing is read that is not there. The kit
 * waits for each frame to be done before it does anything more, so between frames nothing on the card reads any of it;
 * while one is being drawn nothing comes and nothing goes.
 */
final class Prints {

    private static final int POINT = 4;
    private static final int WHITE = 0xffffffff;

    private final Reach reach;
    private final Recording recording;
    private final Plots plots;
    private final Listing listing;
    private final Kept<Of.Sampler> sampler;
    private final Print white;
    /** The places that are free again, the lowest first; every one from {@link #next} on has never been had. */
    private final PriorityQueue<Integer> free = new PriorityQueue<>();
    private final int largest;
    private final int layers;
    private int next;
    private int count;
    /** Where pictures' points are handed over: made as large as has been wanted. */
    private Bytes handed;

    Prints(final Reach reach, final Recording recording) {
        this.reach = reach;
        this.recording = recording;
        this.plots = new Plots(reach);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPhysicalDeviceProperties has = VkPhysicalDeviceProperties.malloc(stack);
            vkGetPhysicalDeviceProperties(reach.card(), has);
            this.largest = has.limits().maxImageDimension2D();
            this.layers = has.limits().maxImageArrayLayers();
        }
        this.listing = new Listing(reach, new Listed(reach.card()).places());
        this.sampler = sampler();
        this.white = made(List.of(new Layers(1, List.of(new int[] {WHITE})))).getFirst();
        listing.written(0, listing.places(), white.view(), sampler);
    }

    /**
     * How a picture is read: between points, the four nearest blended; between sizes, the two nearest blended; seen at
     * a slant, as finely as the short way of what a pixel covers asks, read several times along the long way, where the
     * card can ({@link Slanted}); and past a picture's edge, the edge's own colours.
     */
    private Kept<Of.Sampler> sampler() {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkSamplerCreateInfo asked = VkSamplerCreateInfo.calloc(stack).sType$Default()
                    .magFilter(VK_FILTER_LINEAR).minFilter(VK_FILTER_LINEAR)
                    .mipmapMode(VK_SAMPLER_MIPMAP_MODE_LINEAR).maxLod(VK_LOD_CLAMP_NONE)
                    .anisotropyEnable(reach.slanted() > 1).maxAnisotropy(reach.slanted())
                    .addressModeU(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE)
                    .addressModeV(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE)
                    .addressModeW(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE);
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateSampler").of(vkCreateSampler(device, asked, null, made));
            return reach.owner().kept("the reading of pictures", made.get(0),
                    raw -> vkDestroySampler(device, raw, null));
        }
    }

    /**
     * A picture made of each of {@code all}, in their order, each in the list at its own place, all of them handed to
     * the card at once. Where one is refused, none is made.
     */
    List<Print> made(final List<Layers> all) {
        recording.between();
        for (final Layers one : all) {
            if (Math.max(one.width(), one.height()) > largest || one.count() > layers) {
                throw new IllegalArgumentException("the card " + reach.name() + " keeps pictures of at most " + layers
                        + " layers, each at most " + largest + " points each way, not " + one.count() + " of "
                        + one.width() + " by " + one.height());
            }
        }
        if (count + all.size() > listing.places()) {
            throw new IllegalStateException("the card's list has " + listing.places() + " places for pictures, and "
                    + count + " of them are had");
        }
        final List<Print> made = new ArrayList<>();
        try {
            for (final Layers one : all) {
                final Integer place = free.poll();
                made.add(new Print(this, reach, plots, one, place == null ? next++ : place));
                count++;
            }
            filled(made, all, true);
        } catch (final RuntimeException refused) {
            made.forEach(this::left);
            throw refused;
        }
        made.forEach(one -> listing.written(one.place(), 1, one.view(), sampler));
        return made;
    }

    void filled(final Print print, final Layers with) {
        recording.between();
        filled(List.of(print), List.of(with), false);
    }

    private void filled(final List<Print> prints, final List<Layers> with, final boolean first) {
        final int bytes = Math.toIntExact(with.stream().mapToLong(one -> (long) POINT * one.width() * one.height()
                * one.count()).sum());
        if (handed == null || handed.size() < bytes) {
            if (handed != null) {
                handed.close();
            }
            handed = new Bytes(reach, "pictures handed over", bytes, VK_BUFFER_USAGE_TRANSFER_SRC_BIT);
        }
        handed.written(into -> with.forEach(one -> laid(one, into)));
        final Strokes strokes = recording.begun();
        int from = 0;
        for (int one = 0; one < prints.size(); one++) {
            new Layered(strokes, prints.get(one)).filled(handed, from, first);
            from += POINT * with.get(one).width() * with.get(one).height() * with.get(one).count();
        }
        recording.sent();
    }

    /** {@code one}'s layers put into {@code into}, one after another. */
    private void laid(final Layers one, final ByteBuffer into) {
        for (int layer = 0; layer < one.count(); layer++) {
            into.asIntBuffer().put(one.points(layer));
            into.position(into.position() + POINT * one.width() * one.height());
        }
    }

    /** {@code print} let go, and its place white and free. Once gone, it goes no further. */
    void left(final Print print) {
        if (print.gone()) {
            return;
        }
        recording.between();
        listing.written(print.placed(), 1, white.view(), sampler);
        print.let();
        plots.back(print.plot());
        free.add(print.placed());
        count--;
        if (count <= 1) {
            // none left but the white one
            plots.cleared();
            if (handed != null) {
                handed.close();
                handed = null;
            }
        }
    }

    /** The list, for a look that reads pictures to be built with, and bound. */
    Listing listing() {
        return listing;
    }

    /** How many pictures there are besides the white one, and how much they stand in, of how much. */
    Printed said() {
        final double megabyte = 1024.0 * 1024;
        return new Printed(count - 1, listing.places() - 1, plots.used() / megabyte, plots.held() / megabyte, plots
                .fields(), largest, layers);
    }

    void close() {
        if (count == 1) {
            left(white);
        }
        sampler.close();
        listing.close();
    }
}
