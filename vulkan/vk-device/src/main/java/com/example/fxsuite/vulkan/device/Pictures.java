package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkImageCreateInfo;
import org.lwjgl.vulkan.VkImageViewCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import org.lwjgl.vulkan.VkSamplerCreateInfo;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.LongBuffer;

import static org.lwjgl.vulkan.VK13.*;

/**
 * One stack of pictures kept on the card for the looks that read them: so many layers, all of one size, each a
 * picture of colours, a byte each of red, green, blue and how solid, kept as they are handed over with no screen's
 * curve gone through. A look that reads pictures is bound to the whole stack once, and which layers a thing wears is
 * told with each thing drawn ({@link com.example.fxsuite.vulkan.shade.Laid#draw}), so things of any number of
 * pictures are drawn with one look and nothing is bound between them.
 *
 * <p>Each layer is filled from Java's own points ({@link #filled}), and may be filled again. Beside a layer as it was
 * filled are kept its halved sizes, each half as many points each way as the one before, down to a single point, made
 * by the card as the layer is filled; a look reads whichever suits how much of the picture a pixel covers, blended
 * with the next. A layer never filled is white all over. What a layer means, a colour or a way or a number, is for
 * whoever fills it and whoever reads it.
 */
public final class Pictures implements AutoCloseable {

    private static final int POINT = 4;

    private final Recording recording;
    private final int size;
    private final int layers;
    private final Kept<Of.Image> image;
    private final Kept<Of.Memory> memory;
    private final Kept<Of.View> view;
    private final Kept<Of.Sampler> sampler;
    /** Where a layer's points are handed over, one layer at a time. */
    private final Bytes handed;

    /** {@code layers} pictures, each {@code size} points across and as many down, white all over. */
    Pictures(final Reach reach, final Recording recording, final int size, final int layers) {
        if (size <= 0 || Integer.bitCount(size) != 1) {
            throw new IllegalArgumentException("a stack's pictures are halved down to one point, so they are 1, 2, 4,"
                    + " 8 or so on points each way, not " + size);
        }
        if (layers <= 0) {
            throw new IllegalArgumentException("a stack has a layer or more, not " + layers);
        }
        allowed(reach, size, layers);
        this.recording = recording;
        this.size = size;
        this.layers = layers;
        this.image = image(reach);
        this.memory = new Stored(reach).behind(image, VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT);
        this.view = view(reach);
        this.sampler = sampler(reach);
        this.handed = new Bytes(reach, "a picture handed over", POINT * size * size, VK_BUFFER_USAGE_TRANSFER_SRC_BIT);
        new Layered(recording.begun(), image, size, sizes()).whitened(layers);
        recording.sent();
    }

    /** Refused, where the card keeps no pictures so large or so many in one stack. */
    private void allowed(final Reach reach, final int across, final int many) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPhysicalDeviceProperties has = VkPhysicalDeviceProperties.malloc(stack);
            vkGetPhysicalDeviceProperties(reach.card(), has);
            final int largest = has.limits().maxImageDimension2D();
            final int most = has.limits().maxImageArrayLayers();
            if (across > largest || many > most) {
                throw new IllegalArgumentException("the card " + reach.name() + " keeps at most " + most
                        + " pictures in a stack, each at most " + largest + " points each way, not " + many + " of "
                        + across);
            }
        }
    }

    private Kept<Of.Image> image(final Reach reach) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageCreateInfo asked = VkImageCreateInfo.calloc(stack).sType$Default()
                    .imageType(VK_IMAGE_TYPE_2D).format(Paper.PICTURED.format())
                    .extent(each -> each.width(size).height(size).depth(1))
                    .mipLevels(sizes()).arrayLayers(layers).samples(VK_SAMPLE_COUNT_1_BIT)
                    .tiling(VK_IMAGE_TILING_OPTIMAL).usage(Paper.PICTURED.use())
                    .sharingMode(VK_SHARING_MODE_EXCLUSIVE).initialLayout(VK_IMAGE_LAYOUT_UNDEFINED);
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateImage").of(vkCreateImage(device, asked, null, made));
            return reach.owner().kept("a stack of pictures", made.get(0), raw -> vkDestroyImage(device, raw, null));
        }
    }

    /** The whole stack as it is read: every layer, at every size. */
    private Kept<Of.View> view(final Reach reach) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageViewCreateInfo asked = VkImageViewCreateInfo.calloc(stack).sType$Default()
                    .image(image.raw()).viewType(VK_IMAGE_VIEW_TYPE_2D_ARRAY).format(Paper.PICTURED.format())
                    .subresourceRange(all -> all.aspectMask(Paper.PICTURED.aspect())
                            .levelCount(sizes()).layerCount(layers));
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateImageView").of(vkCreateImageView(device, asked, null, made));
            return reach.owner().kept("the view of a stack of pictures", made.get(0),
                    raw -> vkDestroyImageView(device, raw, null));
        }
    }

    /**
     * How the stack is read: between points, the four nearest blended; between sizes, the two nearest blended; seen at
     * a slant, as finely as the short way of what a pixel covers asks, read several times along the long way, where the
     * card can ({@link Slanted}); and past a picture's edge, the edge's own colours.
     */
    private Kept<Of.Sampler> sampler(final Reach reach) {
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
            return reach.owner().kept("the reading of a stack of pictures", made.get(0),
                    raw -> vkDestroySampler(device, raw, null));
        }
    }

    /** How many sizes each layer is kept at: as it was filled, and each half of the one before, down to one point. */
    private int sizes() {
        return Integer.numberOfTrailingZeros(size) + 1;
    }

    /** How many points across each picture is, and down. */
    public int size() {
        return size;
    }

    /** How many layers there are. */
    public int layers() {
        return layers;
    }

    /**
     * Layer {@code layer}, counted from nothing, made {@code pixels}, row by row from the top, each as a screen takes
     * it, how solid, then red, green and blue, a byte each; and every halved size of it made again: done, all of it,
     * before this comes back, for the frames drawn from now on. Not while a frame is being drawn.
     */
    public Pictures filled(final int layer, final int[] pixels) {
        if (layer < 0 || layer >= layers) {
            throw new IllegalArgumentException("the stack has " + layers + " layers, and no layer " + layer);
        }
        if (pixels.length != size * size) {
            throw new IllegalArgumentException("a layer is " + size + " points each way, and not " + pixels.length
                    + " in all");
        }
        final ByteBuffer points = ByteBuffer.allocate(POINT * pixels.length).order(ByteOrder.LITTLE_ENDIAN);
        points.asIntBuffer().put(pixels);
        handed.filled(points);
        new Layered(recording.begun(), image, size, sizes()).filled(layer, handed);
        recording.sent();
        return this;
    }

    Kept<Of.View> view() {
        return view;
    }

    Kept<Of.Sampler> sampler() {
        return sampler;
    }

    @Override
    public void close() {
        handed.close();
        sampler.close();
        view.close();
        image.close();
        memory.close();
    }
}
