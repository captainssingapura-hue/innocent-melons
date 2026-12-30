package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.shade.Laid;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorBufferInfo;
import org.lwjgl.vulkan.VkDescriptorImageInfo;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.lwjgl.vulkan.VkDescriptorSetAllocateInfo;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBinding;
import org.lwjgl.vulkan.VkDescriptorSetLayoutCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPushConstantRange;
import org.lwjgl.vulkan.VkWriteDescriptorSet;
import org.lwjgl.vulkan.VkWriteDescriptorSetAccelerationStructureKHR;

import java.nio.LongBuffer;
import java.util.Optional;

import static org.lwjgl.vulkan.KHRAccelerationStructure.VK_DESCRIPTOR_TYPE_ACCELERATION_STRUCTURE_KHR;
import static org.lwjgl.vulkan.VK13.*;

/**
 * What a look is told, as the card has it described, made from the layouts and from nothing else: a block told once
 * a frame, and a picture of depths to look things up in, each bound where {@code laid} says the shaders'
 * declarations have it; and what is pushed with each thing drawn. Both of its shaders read the block and what is
 * pushed; the picture is looked up by the shader run for each pixel. Lights to be lit by are bound beside them; what
 * stands for rays, for a look that asks any. The list of pictures a look may read is described by itself, once for all
 * of them ({@link Listing}).
 */
record Described(Reach reach, Laid laid) {

    /** Which shaders read what is pushed with each thing drawn: both. */
    static final int PUSHED = VK_SHADER_STAGE_VERTEX_BIT | VK_SHADER_STAGE_FRAGMENT_BIT;

    /** How many things a look is bound: the frame, its depths and its lights; and two for rays. */
    private int bindings() {
        return base() + (laid.beyond() ? 2 : 0);
    }

    /** How many it is bound before what is behind it, for a look that reads that. */
    private int base() {
        return laid.rays() ? 5 : 3;
    }

    /** The frame's block and the picture of depths, described. */
    Kept<Of.Told> told() {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorSetLayoutBinding.Buffer both = VkDescriptorSetLayoutBinding
                    .calloc(bindings(), stack);
            if (laid.rays()) {
                both.get(2).binding(laid.standingBound())
                        .descriptorType(VK_DESCRIPTOR_TYPE_ACCELERATION_STRUCTURE_KHR)
                        .descriptorCount(1).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
                both.get(3).binding(laid.answersBound()).descriptorType(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER)
                        .descriptorCount(1).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
            }
            both.get(0).binding(laid.frameBound()).descriptorType(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER)
                    .descriptorCount(1).stageFlags(VK_SHADER_STAGE_VERTEX_BIT | VK_SHADER_STAGE_FRAGMENT_BIT);
            both.get(laid.rays() ? 4 : 2).binding(laid.lampsBound()).descriptorType(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER)
                    .descriptorCount(1).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
            both.get(1).binding(laid.depthsBound()).descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
                    .descriptorCount(1).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
            if (laid.beyond()) {
                both.get(base()).binding(laid.beyondBound()).descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
                        .descriptorCount(1).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
                both.get(base() + 1).binding(laid.beyondDepthsBound())
                        .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
                        .descriptorCount(1).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
            }
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateDescriptorSetLayout").of(vkCreateDescriptorSetLayout(device,
                    VkDescriptorSetLayoutCreateInfo.calloc(stack).sType$Default().pBindings(both), null, made));
            return reach.owner().kept("a look's frame, described", made.get(0),
                    raw -> vkDestroyDescriptorSetLayout(device, raw, null));
        }
    }

    /**
     * All a look is told, described: the frame's block as {@code told} has it, and {@code draw} pushed; and after what
     * is of the frame the list of pictures, as {@code listing} has it, for a look that reads any.
     */
    Kept<Of.Telling> telling(final Kept<Of.Told> told, final Layout draw, final Optional<Listing> listing) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPushConstantRange.Buffer pushed = VkPushConstantRange.calloc(1, stack)
                    .stageFlags(PUSHED).offset(0).size(draw.blockBytes());
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreatePipelineLayout").of(vkCreatePipelineLayout(device,
                    VkPipelineLayoutCreateInfo.calloc(stack).sType$Default().pSetLayouts(listing.map(list -> stack
                            .longs(told.raw(), list.described().raw())).orElseGet(() -> stack.longs(told.raw())))
                            .pPushConstantRanges(pushed), null, made));
            return reach.owner().kept("a look's telling, described", made.get(0),
                    raw -> vkDestroyPipelineLayout(device, raw, null));
        }
    }

    /** Where one frame's telling is kept. */
    Kept<Of.Tellings> tellings() {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorPoolSize.Buffer each = VkDescriptorPoolSize.calloc(bindings(), stack);
            if (laid.rays()) {
                each.get(2).type(VK_DESCRIPTOR_TYPE_ACCELERATION_STRUCTURE_KHR).descriptorCount(1);
                each.get(3).type(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(1);
            }
            each.get(0).type(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER).descriptorCount(1);
            each.get(1).type(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1);
            each.get(laid.rays() ? 4 : 2).type(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(1);
            if (laid.beyond()) {
                each.get(base()).type(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1);
                each.get(base() + 1).type(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1);
            }
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateDescriptorPool").of(vkCreateDescriptorPool(device,
                    VkDescriptorPoolCreateInfo.calloc(stack).sType$Default().maxSets(1).pPoolSizes(each), null, made));
            return reach.owner().kept("a look's frame, kept", made.get(0),
                    raw -> vkDestroyDescriptorPool(device, raw, null));
        }
    }

    /**
     * One frame's telling out of {@code from}, described as {@code told} has it and reading {@code frame}'s bytes:
     * ready to be bound. It goes when {@code from} goes.
     */
    Kept<Of.Bound> bound(final Kept<Of.Tellings> from, final Kept<Of.Told> told, final Bytes frame) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkAllocateDescriptorSets").of(vkAllocateDescriptorSets(device,
                    VkDescriptorSetAllocateInfo.calloc(stack).sType$Default().descriptorPool(from.raw())
                            .pSetLayouts(stack.longs(told.raw())), made));
            final VkDescriptorBufferInfo.Buffer read = VkDescriptorBufferInfo.calloc(1, stack)
                    .buffer(frame.buffer().raw()).offset(0).range(frame.size());
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(1, stack).sType$Default()
                    .dstSet(made.get(0)).dstBinding(laid.frameBound())
                    .descriptorType(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER).descriptorCount(1).pBufferInfo(read);
            vkUpdateDescriptorSets(device, written, null);
            return reach.owner().kept("a look's frame, bound", made.get(0), raw -> { });
        }
    }

    /**
     * {@code bound} set to look things up in the picture of depths seen as {@code view}, the way {@code sampler}
     * looks them up: for the frames drawn from now on, until it is set to another.
     */
    void looked(final Kept<Of.Bound> bound, final Kept<Of.View> view, final Kept<Of.Sampler> sampler) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorImageInfo.Buffer read = VkDescriptorImageInfo.calloc(1, stack)
                    .sampler(sampler.raw()).imageView(view.raw())
                    .imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_READ_ONLY_OPTIMAL);
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(1, stack).sType$Default()
                    .dstSet(bound.raw()).dstBinding(laid.depthsBound())
                    .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1).pImageInfo(read);
            vkUpdateDescriptorSets(reach.device(), written, null);
        }
    }

    /**
     * {@code bound} set to read the lights it is lit by from {@code lamps}: for the frames drawn from now on, until
     * it is set to others.
     */
    void behind(final Kept<Of.Bound> bound, final Past past) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(2, stack);
            written.get(0).sType$Default().dstSet(bound.raw()).dstBinding(laid.beyondBound())
                    .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1)
                    .pImageInfo(VkDescriptorImageInfo.calloc(1, stack).sampler(past.blended().raw())
                            .imageView(past.colours().raw()).imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL));
            written.get(1).sType$Default().dstSet(bound.raw()).dstBinding(laid.beyondDepthsBound())
                    .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1)
                    .pImageInfo(VkDescriptorImageInfo.calloc(1, stack).sampler(past.nearest().raw())
                            .imageView(past.depths().raw())
                            .imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_READ_ONLY_OPTIMAL));
            vkUpdateDescriptorSets(reach.device(), written, null);
        }
    }

    void lit(final Kept<Of.Bound> bound, final Bytes lamps) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorBufferInfo.Buffer read = VkDescriptorBufferInfo.calloc(1, stack)
                    .buffer(lamps.buffer().raw()).offset(0).range(lamps.size());
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(1, stack).sType$Default()
                    .dstSet(bound.raw()).dstBinding(laid.lampsBound())
                    .descriptorType(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(1).pBufferInfo(read);
            vkUpdateDescriptorSets(reach.device(), written, null);
        }
    }

    /**
     * {@code bound} set to ask rays of {@code stood}, and to read what what is met answers from {@code answers}:
     * for the frames drawn from now on, until it is set to another. Only for a look laid out to ask rays.
     */
    void asked(final Kept<Of.Bound> bound, final Kept<Of.Structure> stood, final Bytes answers) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkWriteDescriptorSetAccelerationStructureKHR of = VkWriteDescriptorSetAccelerationStructureKHR
                    .calloc(stack).sType$Default().pAccelerationStructures(stack.longs(stood.raw()));
            final VkDescriptorBufferInfo.Buffer read = VkDescriptorBufferInfo.calloc(1, stack)
                    .buffer(answers.buffer().raw()).offset(0).range(answers.size());
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(2, stack);
            written.get(0).sType$Default()
                    .pNext(of.address()).dstSet(bound.raw()).dstBinding(laid.standingBound())
                    .descriptorType(VK_DESCRIPTOR_TYPE_ACCELERATION_STRUCTURE_KHR).descriptorCount(1);
            written.get(1).sType$Default().dstSet(bound.raw()).dstBinding(laid.answersBound())
                    .descriptorType(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(1).pBufferInfo(read);
            vkUpdateDescriptorSets(reach.device(), written, null);
        }
    }
}
