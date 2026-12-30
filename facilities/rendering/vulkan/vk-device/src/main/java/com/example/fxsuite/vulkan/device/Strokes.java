package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.space.Vec3;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkAccelerationStructureBuildGeometryInfoKHR;
import org.lwjgl.vulkan.VkAccelerationStructureBuildRangeInfoKHR;
import org.lwjgl.vulkan.VkBufferCopy;
import org.lwjgl.vulkan.VkBufferImageCopy;
import org.lwjgl.vulkan.VkClearColorValue;
import org.lwjgl.vulkan.VkImageBlit;
import org.lwjgl.vulkan.VkImageCopy;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkImageMemoryBarrier;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkRenderingAttachmentInfo;
import org.lwjgl.vulkan.VkRenderingInfo;
import org.lwjgl.vulkan.VkViewport;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.lwjgl.vulkan.KHRAccelerationStructure.vkCmdBuildAccelerationStructuresKHR;
import static org.lwjgl.vulkan.VK13.*;

/**
 * A frame's commands as they are written down, outside of any drawing: a picture made ready for what comes next,
 * drawing begun on a picture, a picture read back into bytes. What draws is not here but in the {@link Pass} that
 * beginning hands over, so nothing can be drawn before drawing is begun or after it is ended.
 */
final class Strokes {

    private static final float SOLID = 1;
    /** The furthest there is: depth runs backwards, from 1 where the camera begins to see down to nothing. */
    private static final float FURTHEST = 0;

    private final VkCommandBuffer commands;
    /** What is told while drawing is begun and not ended. */
    private final Optional<Recording> recording;

    /** Commands of a frame already begun, to add to them: no drawing is begun by these. */
    Strokes(final VkCommandBuffer commands) {
        this.commands = commands;
        this.recording = Optional.empty();
    }

    /** The commands {@code recording} has begun. */
    Strokes(final VkCommandBuffer commands, final Recording recording) {
        this.commands = commands;
        this.recording = Optional.of(recording);
    }

    /**
     * Part of a picture kept in layers, each at several sizes: so many {@code levels} of size from {@code level} on,
     * the first the largest, of so many {@code layers} from {@code layer} on.
     */
    record Within(int level, int levels, int layer, int layers) {
    }

    /** The commands themselves, for what writes down more than is written here. */
    VkCommandBuffer commands() {
        return commands;
    }

    /** {@code image}, a picture of one layer and one size, made ready as {@code move} says. */
    void moved(final Kept<Of.Image> image, final Move move) {
        moved(image, move, new Within(0, 1, 0, 1));
    }

    /** What {@code part} says of {@code image} made ready as {@code move} says. */
    void moved(final Kept<Of.Image> image, final Move move, final Within part) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageMemoryBarrier.Buffer change = VkImageMemoryBarrier.calloc(1, stack).sType$Default()
                    .srcAccessMask(move.finished()).dstAccessMask(move.begun())
                    .oldLayout(move.from()).newLayout(move.to())
                    .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED).dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                    .image(image.raw())
                    .subresourceRange(of -> of.aspectMask(move.aspect()).baseMipLevel(part.level())
                            .levelCount(part.levels()).baseArrayLayer(part.layer()).layerCount(part.layers()));
            vkCmdPipelineBarrier(commands, move.after(), move.before(), 0, null, null, change);
        }
    }

    /**
     * Drawing begun on {@code colours}, against {@code depths}, both {@code width} pixels by {@code height}: the
     * whole picture cleared to {@code sky} and to the furthest there is; the depths kept when the drawing ends only
     * where {@code kept}, for what is laid over the picture once it is finished.
     */
    private void begun(final Kept<Of.View> colours, final Kept<Of.View> depths, final int width, final int height,
               final Vec3 sky, final boolean kept) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkRenderingAttachmentInfo.Buffer on = VkRenderingAttachmentInfo.calloc(1, stack).sType$Default()
                    .imageView(colours.raw()).imageLayout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR).storeOp(VK_ATTACHMENT_STORE_OP_STORE)
                    .clearValue(clear -> clear.color().float32(0, (float) sky.x()).float32(1, (float) sky.y())
                            .float32(2, (float) sky.z()).float32(3, SOLID));
            final VkRenderingAttachmentInfo against = VkRenderingAttachmentInfo.calloc(stack).sType$Default()
                    .imageView(depths.raw()).imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_ATTACHMENT_OPTIMAL)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR)
                    .storeOp(kept ? VK_ATTACHMENT_STORE_OP_STORE : VK_ATTACHMENT_STORE_OP_DONT_CARE)
                    .clearValue(clear -> clear.depthStencil().depth(FURTHEST));
            final VkRenderingInfo whole = VkRenderingInfo.calloc(stack).sType$Default()
                    .renderArea(area -> area.extent(size -> size.width(width).height(height)))
                    .layerCount(1).pColorAttachments(on).pDepthAttachment(against);
            vkCmdBeginRendering(commands, whole);
            sized(width, height, stack);
        }
    }

    /**
     * Drawing begun again on {@code on}, keeping what is on it: against its depths as they are, which are from now
     * on only tested against and never written, so that they may be read as well.
     */
    private void resumed(final Ground on) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkRenderingAttachmentInfo.Buffer colours = VkRenderingAttachmentInfo.calloc(1, stack)
                    .sType$Default().imageView(on.view().raw())
                    .imageLayout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_LOAD).storeOp(VK_ATTACHMENT_STORE_OP_STORE);
            final VkRenderingAttachmentInfo against = VkRenderingAttachmentInfo.calloc(stack).sType$Default()
                    .imageView(on.depths().view().raw())
                    .imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_READ_ONLY_OPTIMAL)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_LOAD).storeOp(VK_ATTACHMENT_STORE_OP_STORE);
            vkCmdBeginRendering(commands, VkRenderingInfo.calloc(stack).sType$Default()
                    .renderArea(area -> area.extent(size -> size.width(on.width()).height(on.height())))
                    .layerCount(1).pColorAttachments(colours).pDepthAttachment(against));
            sized(on.width(), on.height(), stack);
        }
    }

    /** All of {@code from}, a picture {@code width} pixels by {@code height}, copied onto {@code into}, as large. */
    void copied(final Kept<Of.Image> from, final Kept<Of.Image> into, final int width, final int height) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageCopy.Buffer whole = VkImageCopy.calloc(1, stack);
            whole.srcSubresource().aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(1);
            whole.dstSubresource().aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(1);
            whole.extent().width(width).height(height).depth(1);
            vkCmdCopyImage(commands, from.raw(), VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, into.raw(),
                    VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, whole);
        }
    }

    /** The whole of a picture {@code width} pixels by {@code height} said to be what is drawn on. */
    private void sized(final int width, final int height, final MemoryStack stack) {
        vkCmdSetViewport(commands, 0, VkViewport.calloc(1, stack).width(width).height(height).maxDepth(1));
        final VkRect2D.Buffer within = VkRect2D.calloc(1, stack);
        within.extent().width(width).height(height);
        vkCmdSetScissor(commands, 0, within);
    }

    /**
     * A frame drawn on {@code ground}: its colours and its depths made ready, the whole cleared to {@code sky}, and
     * whatever {@code drawing} draws drawn, by what is handed to it and ended as soon as it is done. Each look
     * drawn with is told what {@code frame} holds, and reads what {@code read} has.
     */
    void drawn(final Ground ground, final Vec3 sky, final Filling frame, final Read read,
               final Consumer<Pass> drawing) {
        drawn(ground, sky, frame, read, drawing, Optional.empty());
    }

    /**
     * The same, drawn on {@code wide} where there is one and brought from it onto {@code ground} once whatever draws
     * says it is laid over ({@link Pass#laidOver}), or is done.
     */
    void drawn(final Ground ground, final Vec3 sky, final Filling frame, final Read read,
               final Consumer<Pass> drawing, final Optional<Wide> wide) {
        final Ground on = wide.map(picture -> picture.ground(ground.width(), ground.height(), this)).orElse(ground);
        moved(on.colours(), Move.TO_BE_DRAWN_ON);
        moved(on.depths().image(), Move.TO_BE_DRAWN_AGAINST);
        begun(on.view(), on.depths().view(), on.width(), on.height(), sky, wide.isPresent());
        final Pass pass = new Pass(commands, frame, Optional.of(wide.map(picture -> read.behind(picture.past()))
                .orElse(read)), Optional.empty(),
                wide.<Runnable>map(picture -> () -> picture.brought(commands, ground)),
                Optional.of((double) on.width() / on.height()), counting());
        // on a wide picture a look that reads what is behind it parts the frame: what is drawn so far is kept for it
        wide.ifPresent(picture -> pass.parting(() -> {
            picture.parted(this);
            resumed(on);
        }));
        drawn(pass, drawing);
    }

    /** What is told of each draw. */
    private Counting counting() {
        return recording.map(Recording::counting).orElseGet(Counting::new);
    }

    /** Whatever {@code drawing} draws drawn by {@code pass}, which is ended as soon as it is done. */
    private void drawn(final Pass pass, final Consumer<Pass> drawing) {
        recording.ifPresent(told -> told.drawing(true));
        try {
            drawing.accept(pass);
        } finally {
            recording.ifPresent(told -> told.drawing(false));
            pass.ended();
        }
    }

    /**
     * Drawing begun on {@code depths} alone, {@code size} pixels each way, whatever was on it forgotten: the whole
     * of it set to the furthest there is, and kept when the drawing ends.
     */
    private void against(final Sheet depths, final int size) {
        moved(depths.image(), Move.TO_BE_DRAWN_AGAINST);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkRenderingAttachmentInfo against = VkRenderingAttachmentInfo.calloc(stack).sType$Default()
                    .imageView(depths.view().raw()).imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_ATTACHMENT_OPTIMAL)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR).storeOp(VK_ATTACHMENT_STORE_OP_STORE)
                    .clearValue(clear -> clear.depthStencil().depth(FURTHEST));
            final VkRenderingInfo whole = VkRenderingInfo.calloc(stack).sType$Default()
                    .renderArea(area -> area.extent(extent -> extent.width(size).height(size)))
                    .layerCount(1).pDepthAttachment(against);
            vkCmdBeginRendering(commands, whole);
            sized(size, size, stack);
        }
    }

    /** {@code depths}, {@code size} pixels each way, set all over to the furthest there is, and ready to look up. */
    void emptied(final Sheet depths, final int size) {
        against(depths, size);
        vkCmdEndRendering(commands);
        moved(depths.image(), Move.TO_BE_LOOKED_UP);
    }

    /**
     * {@code depths}, {@code size} pixels each way, drawn afresh: whatever {@code drawing} draws drawn on it with
     * {@code with}, which is told what {@code frame} holds; then made ready to be looked up.
     */
    void traced(final Sheet depths, final int size, final Filling frame, final Drawing with,
                final Consumer<Pass> drawing) {
        against(depths, size);
        final Pass pass = new Pass(commands, frame, with, counting());
        drawn(pass, drawing);
        moved(depths.image(), Move.TO_BE_LOOKED_UP);
    }

    /** What {@code asked} describes built: pieces a ray can be asked of, {@code count[n]} of them in group n. */
    void built(final VkAccelerationStructureBuildGeometryInfoKHR.Buffer asked, final int[] count) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkAccelerationStructureBuildRangeInfoKHR.Buffer all = VkAccelerationStructureBuildRangeInfoKHR
                    .calloc(count.length, stack);
            for (int group = 0; group < count.length; group++) {
                all.get(group).primitiveCount(count[group]);
            }
            vkCmdBuildAccelerationStructuresKHR(commands, asked, stack.pointers(all.address()));
        }
    }

    /** All of {@code from}'s bytes copied into {@code into}, which holds as many. */
    void copied(final Bytes from, final Bytes into) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            vkCmdCopyBuffer(commands, from.buffer().raw(), into.buffer().raw(),
                    VkBufferCopy.calloc(1, stack).size(from.size()));
        }
    }

    /**
     * {@code onto}, a window's picture so wide and tall, ready to be filled: {@code ground} all over, and on it
     * {@code pictures}, each as much of it as there is room for.
     */
    void hung(final Kept<Of.Image> onto, final int width, final int height, final Vec3 ground,
              final List<Hung> pictures) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkClearColorValue colour = VkClearColorValue.calloc(stack).float32(0, (float) ground.x()).float32(1,
                    (float) ground.y()).float32(2, (float) ground.z()).float32(3, SOLID);
            vkCmdClearColorImage(commands, onto.raw(), VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, colour,
                    VkImageSubresourceRange.calloc(stack).aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).levelCount(1)
                            .layerCount(1));
        }
        for (final Hung one : pictures) {
            final int wide = Math.min(one.picture().width(), width - one.across());
            final int tall = Math.min(one.picture().height(), height - one.down());
            if (wide > 0 && tall > 0) {
                hung(one, onto, wide, tall);
            }
        }
    }

    private void hung(final Hung one, final Kept<Of.Image> onto, final int wide, final int tall) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageCopy.Buffer whole = VkImageCopy.calloc(1, stack)
                    .srcSubresource(part -> part.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(1))
                    .dstSubresource(part -> part.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(1))
                    .dstOffset(at -> at.x(one.across()).y(one.down()))
                    .extent(size -> size.width(wide).height(tall).depth(1));
            vkCmdCopyImage(commands, one.picture().image().raw(), VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, onto.raw(),
                    VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, whole);
        }
    }

    /** The colours of {@code from}, ready to be read, stretched over all of {@code onto}, between pixels blended. */
    void stretched(final Ground from, final Ground onto) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkImageBlit.Buffer whole = VkImageBlit.calloc(1, stack)
                    .srcSubresource(part -> part.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(1))
                    .dstSubresource(part -> part.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(1))
                    .srcOffsets(1, end -> end.set(from.width(), from.height(), 1))
                    .dstOffsets(1, end -> end.set(onto.width(), onto.height(), 1));
            vkCmdBlitImage(commands, from.colours().raw(), VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, onto.colours().raw(),
                    VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, whole, VK_FILTER_LINEAR);
        }
    }

    /** {@code image}, {@code width} pixels by {@code height} and ready to be read, copied whole into {@code into}. */
    void read(final Kept<Of.Image> image, final Bytes into, final int width, final int height) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkBufferImageCopy.Buffer whole = VkBufferImageCopy.calloc(1, stack)
                    .imageSubresource(part -> part.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).layerCount(1))
                    .imageExtent(size -> size.width(width).height(height).depth(1));
            vkCmdCopyImageToBuffer(commands, image.raw(), VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                    into.buffer().raw(), whole);
        }
    }
}
