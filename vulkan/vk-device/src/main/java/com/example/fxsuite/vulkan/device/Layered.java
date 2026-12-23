package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkBufferImageCopy;
import org.lwjgl.vulkan.VkClearColorValue;
import org.lwjgl.vulkan.VkImageBlit;
import org.lwjgl.vulkan.VkImageSubresourceRange;

import static org.lwjgl.vulkan.VK13.*;

/**
 * The commands that fill a stack of pictures, written down by {@code strokes}: a layer of {@code image} copied from
 * where Java handed it over, and each of its halved sizes made from the one before by the card, which evens the four
 * points each new point stands for; every layer left ready to be read. Its first size is {@code size} points each
 * way, of {@code sizes} in all, the last a single point.
 */
record Layered(Strokes strokes, Kept<Of.Image> image, int size, int sizes) {

    /** The first {@code layers} layers, nothing on them yet, made white at every size. */
    void whitened(final int layers) {
        final Strokes.Within all = new Strokes.Within(0, sizes, 0, layers);
        strokes.moved(image, Move.TO_BE_FILLED_FIRST, all);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkClearColorValue white = VkClearColorValue.calloc(stack).float32(stack.floats(1, 1, 1, 1));
            vkCmdClearColorImage(strokes.commands(), image.raw(), VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, white,
                    VkImageSubresourceRange.calloc(stack).aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).levelCount(sizes)
                            .layerCount(layers));
        }
        strokes.moved(image, Move.FILLED_TO_BE_SAMPLED, all);
    }

    /** Layer {@code layer}, which has been read, made what {@code from} holds, and its halved sizes made of it. */
    void filled(final int layer, final Bytes from) {
        strokes.moved(image, Move.TO_BE_FILLED, new Strokes.Within(0, sizes, layer, 1));
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkBufferImageCopy.Buffer whole = VkBufferImageCopy.calloc(1, stack)
                    .imageSubresource(part -> part.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).baseArrayLayer(layer)
                            .layerCount(1))
                    .imageExtent(each -> each.width(size).height(size).depth(1));
            vkCmdCopyBufferToImage(strokes.commands(), from.buffer().raw(), image.raw(),
                    VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, whole);
        }
        for (int which = 1; which < sizes; which++) {
            strokes.moved(image, Move.FILLED_TO_BE_HALVED, new Strokes.Within(which - 1, 1, layer, 1));
            halved(layer, which);
        }
        if (sizes > 1) {
            strokes.moved(image, Move.HALVED_TO_BE_SAMPLED, new Strokes.Within(0, sizes - 1, layer, 1));
        }
        strokes.moved(image, Move.FILLED_TO_BE_SAMPLED, new Strokes.Within(sizes - 1, 1, layer, 1));
    }

    /** Size {@code which} of layer {@code layer} made from the size before it, half as many points each way. */
    private void halved(final int layer, final int which) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageBlit.Buffer half = VkImageBlit.calloc(1, stack)
                    .srcSubresource(from -> from.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).mipLevel(which - 1)
                            .baseArrayLayer(layer).layerCount(1))
                    .dstSubresource(to -> to.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).mipLevel(which)
                            .baseArrayLayer(layer).layerCount(1));
            half.srcOffsets(1).set(size >> which - 1, size >> which - 1, 1);
            half.dstOffsets(1).set(size >> which, size >> which, 1);
            vkCmdBlitImage(strokes.commands(), image.raw(), VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, image.raw(),
                    VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, half, VK_FILTER_LINEAR);
        }
    }
}
