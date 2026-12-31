package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorBufferInfo;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.lwjgl.vulkan.VkDescriptorSetAllocateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkWriteDescriptorSet;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.List;

import static org.lwjgl.vulkan.VK13.*;

/**
 * What a mesh whose points the card works out keeps besides the points drawn: the points as it was sent, what more
 * was said of each then, and room for what its rule is told each time; and the four bound for the rule to read.
 */
final class Posed {

    private final Working by;
    private final Bytes rest;
    private final Bytes beside;
    private final Bytes told;
    private final Kept<Of.Tellings> pool;
    private final Kept<Of.Bound> bound;

    /**
     * For a mesh whose points drawn are {@code points}, sent as {@code sent}, with {@code more} said of each point,
     * worked out by {@code by}, which is told {@code telling} bytes each time.
     */
    Posed(final Reach reach, final Recording recording, final Working by, final ByteBuffer sent,
          final ByteBuffer more, final int telling, final Bytes points) {
        this.by = by;
        this.rest = carded(reach, recording, "a mesh's points as sent", sent);
        this.beside = carded(reach, recording, "what more is said of a mesh's points", more);
        this.told = new Bytes(reach, "what a mesh's rule is told", telling, VK_BUFFER_USAGE_STORAGE_BUFFER_BIT);
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final LongBuffer made = stack.mallocLong(1);
            final VkDescriptorPoolSize.Buffer each = VkDescriptorPoolSize.calloc(1, stack);
            each.get(0).type(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(4);
            new Checked("vkCreateDescriptorPool").of(vkCreateDescriptorPool(device,
                    VkDescriptorPoolCreateInfo.calloc(stack).sType$Default().maxSets(1).pPoolSizes(each), null, made));
            this.pool = reach.owner().kept("a mesh's readings for its rule, kept", made.get(0),
                    raw -> vkDestroyDescriptorPool(device, raw, null));
            new Checked("vkAllocateDescriptorSets").of(vkAllocateDescriptorSets(device,
                    VkDescriptorSetAllocateInfo.calloc(stack).sType$Default().descriptorPool(pool.raw())
                            .pSetLayouts(stack.longs(by.reads().raw())), made));
            final List<Bytes> read = List.of(rest, beside, told, points);
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(read.size(), stack);
            for (int which = 0; which < read.size(); which++) {
                written.get(which).sType$Default().dstSet(made.get(0)).dstBinding(which)
                        .descriptorType(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(1)
                        .pBufferInfo(VkDescriptorBufferInfo.calloc(1, stack).buffer(read.get(which).buffer().raw())
                                .offset(0).range(read.get(which).size()));
            }
            vkUpdateDescriptorSets(device, written, null);
            this.bound = reach.owner().kept("a mesh's readings for its rule", made.get(0), raw -> { });
        }
    }

    /** {@code bytes} kept in the card's own memory, for a rule to read. */
    private Bytes carded(final Reach reach, final Recording recording, final String name, final ByteBuffer bytes) {
        final Bytes staged = new Bytes(reach, name + ", on their way", bytes.remaining(),
                VK_BUFFER_USAGE_TRANSFER_SRC_BIT);
        try {
            staged.filled(bytes);
            final Bytes own = new Bytes(reach, name, bytes.remaining(), VK_BUFFER_USAGE_STORAGE_BUFFER_BIT
                    | VK_BUFFER_USAGE_TRANSFER_DST_BIT, VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT);
            recording.begun().copied(staged, own);
            recording.sent();
            return own;
        } finally {
            staged.close();
        }
    }

    /** Told {@code bytes} for the next time its rule is run, which is {@code rule}. */
    void told(final Working rule, final ByteBuffer bytes) {
        if (rule != by) {
            throw new IllegalArgumentException("a mesh is worked out by the rule it was sent to be worked out by");
        }
        if (bytes.remaining() != told.size()) {
            throw new IllegalArgumentException("its rule is told " + told.size() + " bytes, not " + bytes.remaining());
        }
        told.filled(bytes);
    }

    Kept<Of.Bound> bound() {
        return bound;
    }

    void close() {
        bound.close();
        pool.close();
        told.close();
        beside.close();
        rest.close();
    }
}
