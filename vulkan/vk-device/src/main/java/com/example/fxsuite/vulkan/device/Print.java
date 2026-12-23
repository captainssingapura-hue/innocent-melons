package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.form.Layers;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkImageCreateInfo;
import org.lwjgl.vulkan.VkImageViewCreateInfo;
import org.lwjgl.vulkan.VkMemoryRequirements;

import java.nio.LongBuffer;

import static org.lwjgl.vulkan.VK13.*;

/**
 * One picture kept on the card for things to wear, of any size and shape, wide or tall: a layer to each thing it says,
 * all of one size, a byte each of red, green, blue and how solid, kept as they are handed over with no screen's curve
 * gone through. It has a place of its own in the card's list of pictures ({@link #place}), which whatever wears it is
 * told with each draw or with each copy ({@link com.example.fxsuite.vulkan.shade.Laid#draw}); so things of any number
 * of pictures are drawn with one look, and nothing is bound between them. Made and let go by itself, between frames and
 * never while one is drawn; its place is then white until another has it.
 *
 * <p>Beside each layer as it was handed over are kept its halved sizes, each half as many points each way as the one
 * before, rounded down and never less than one, to a single point; made by the card, and read whichever suits how much
 * of the picture a pixel covers, blended with the next. The card halves an even
 * number of points evenly and an odd one not: it takes some of them twice and passes over others, and a pattern as fine
 * as the points comes out lighter or darker than it is. So a picture is best a size that can be halved evenly many
 * times over each way, 384 by 96 as well as 256 by 256.
 */
public final class Print implements AutoCloseable {

    private final Prints prints;
    private final int width;
    private final int height;
    private final int layers;
    private final int place;
    private final Plots.Plot plot;
    private final Kept<Of.Image> image;
    private final Kept<Of.View> view;
    private boolean gone;

    /** Room for a picture of {@code of}'s size, nothing on it yet, to be at {@code place} in the list. */
    Print(final Prints prints, final Reach reach, final Plots plots, final Layers of, final int place) {
        this.prints = prints;
        this.width = of.width();
        this.height = of.height();
        this.layers = of.count();
        this.place = place;
        this.image = image(reach);
        try {
            this.plot = stood(reach, plots);
        } catch (final RuntimeException refused) {
            image.close();
            throw refused;
        }
        this.view = view(reach);
    }

    private Kept<Of.Image> image(final Reach reach) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageCreateInfo asked = VkImageCreateInfo.calloc(stack).sType$Default()
                    .imageType(VK_IMAGE_TYPE_2D).format(Paper.PICTURED.format())
                    .extent(each -> each.width(width).height(height).depth(1))
                    .mipLevels(sizes()).arrayLayers(layers).samples(VK_SAMPLE_COUNT_1_BIT)
                    .tiling(VK_IMAGE_TILING_OPTIMAL).usage(Paper.PICTURED.use())
                    .sharingMode(VK_SHARING_MODE_EXCLUSIVE).initialLayout(VK_IMAGE_LAYOUT_UNDEFINED);
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateImage").of(vkCreateImage(device, asked, null, made));
            return reach.owner().kept("a picture to be worn", made.get(0), raw -> vkDestroyImage(device, raw, null));
        }
    }

    private Plots.Plot stood(final Reach reach, final Plots plots) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkMemoryRequirements needs = VkMemoryRequirements.malloc(stack);
            vkGetImageMemoryRequirements(reach.device(), image.raw(), needs);
            final Plots.Plot given = plots.given(needs.size(), needs.alignment(), needs.memoryTypeBits());
            new Checked("vkBindImageMemory").of(vkBindImageMemory(reach.device(), image.raw(), given.memory().raw(),
                    given.at()));
            return given;
        }
    }

    /** The whole picture as it is read: every layer, at every size. */
    private Kept<Of.View> view(final Reach reach) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageViewCreateInfo asked = VkImageViewCreateInfo.calloc(stack).sType$Default()
                    .image(image.raw()).viewType(VK_IMAGE_VIEW_TYPE_2D_ARRAY).format(Paper.PICTURED.format())
                    .subresourceRange(all -> all.aspectMask(Paper.PICTURED.aspect())
                            .levelCount(sizes()).layerCount(layers));
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateImageView").of(vkCreateImageView(device, asked, null, made));
            return reach.owner().kept("the view of a picture to be worn", made.get(0),
                    raw -> vkDestroyImageView(device, raw, null));
        }
    }

    /** How many sizes each layer is kept at: as it was handed over, and each half of the one before, to one point. */
    int sizes() {
        return Integer.SIZE - Integer.numberOfLeadingZeros(Math.max(width, height));
    }

    /**
     * Its place in the card's list: what a thing that wears it is told, with its draw or with its copy. Never nothing,
     * which is the place of no picture; and another picture's once this is closed.
     */
    public int place() {
        view.raw();
        return place;
    }

    /** How many points across it is. */
    public int width() {
        return width;
    }

    /** How many points down. */
    public int height() {
        return height;
    }

    /** How many layers it has. */
    public int layers() {
        return layers;
    }

    /** How many megabytes of the card's memory it stands in, its halved sizes and all. */
    public double megabytes() {
        return plot.bytes() / (1024.0 * 1024);
    }

    /**
     * It made {@code of}, which is as large and has as many layers, and every halved size made again: done before this
     * comes back, for the frames drawn from now on; whatever wears it wears that. Not while a frame is being drawn.
     */
    public Print filled(final Layers of) {
        view.raw();
        if (of.width() != width || of.height() != height || of.count() != layers) {
            throw new IllegalArgumentException("a picture " + width + " by " + height + " of " + layers + " layers is"
                    + " filled with one like it, not one " + of.width() + " by " + of.height() + " of " + of.count());
        }
        prints.filled(this, of);
        return this;
    }

    Kept<Of.Image> image() {
        return image;
    }

    Kept<Of.View> view() {
        return view;
    }

    Plots.Plot plot() {
        return plot;
    }

    /** Let go: nothing drawn from now on may be told its place as its own. Not while a frame is being drawn. */
    @Override
    public void close() {
        prints.left(this);
    }

    /** Whether it has been let go. */
    boolean gone() {
        return gone;
    }

    /** Its place, whether or not it is still its own. */
    int placed() {
        return place;
    }

    /** What it is on the card gone; for whoever has seen that nothing reads it. */
    void let() {
        gone = true;
        view.close();
        image.close();
    }
}
