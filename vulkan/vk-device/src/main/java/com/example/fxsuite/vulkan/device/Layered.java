package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkBufferImageCopy;
import org.lwjgl.vulkan.VkImageBlit;

import static org.lwjgl.vulkan.VK13.*;

/**
 * The commands that fill a picture to be worn, written down by {@code strokes}: all its layers copied from where Java
 * handed them over, and each of their halved sizes made from the one before by the card, which evens the points each
 * new point stands for; all of it left ready to be read.
 */
record Layered(Strokes strokes, Print print) {

    /** All of it made what {@code from} holds from byte {@code at} on; its {@code first} filling, or another. */
    void filled(final Bytes from, final int at, final boolean first) {
        final int sizes = print.sizes();
        final int layers = print.layers();
        strokes.moved(print.image(), first ? Move.TO_BE_FILLED_FIRST : Move.TO_BE_FILLED, new Strokes.Within(0, sizes,
                0, layers));
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkBufferImageCopy.Buffer whole = VkBufferImageCopy.calloc(1, stack).bufferOffset(at)
                    .imageSubresource(part -> part.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(layers))
                    .imageExtent(each -> each.width(print.width()).height(print.height()).depth(1));
            vkCmdCopyBufferToImage(strokes.commands(), from.buffer().raw(), print.image().raw(),
                    VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, whole);
        }
        for (int which = 1; which < sizes; which++) {
            strokes.moved(print.image(), Move.FILLED_TO_BE_HALVED, new Strokes.Within(which - 1, 1, 0, layers));
            halved(which);
        }
        if (sizes > 1) {
            strokes.moved(print.image(), Move.HALVED_TO_BE_SAMPLED, new Strokes.Within(0, sizes - 1, 0, layers));
        }
        strokes.moved(print.image(), Move.FILLED_TO_BE_SAMPLED, new Strokes.Within(sizes - 1, 1, 0, layers));
    }

    /** Size {@code which} of every layer made from the size before it, half as many points each way. */
    private void halved(final int which) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageBlit.Buffer half = VkImageBlit.calloc(1, stack)
                    .srcSubresource(from -> from.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).mipLevel(which - 1)
                            .layerCount(print.layers()))
                    .dstSubresource(to -> to.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).mipLevel(which)
                            .layerCount(print.layers()));
            half.srcOffsets(1).set(halved(print.width(), which - 1), halved(print.height(), which - 1), 1);
            half.dstOffsets(1).set(halved(print.width(), which), halved(print.height(), which), 1);
            vkCmdBlitImage(strokes.commands(), print.image().raw(), VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, print.image()
                    .raw(), VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, half, VK_FILTER_LINEAR);
        }
    }

    /** {@code points} halved so many times, rounded down, and never to nothing. */
    private int halved(final int points, final int times) {
        return Math.max(1, points >> times);
    }
}
