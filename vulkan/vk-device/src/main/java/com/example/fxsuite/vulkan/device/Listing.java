package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.shade.Laid;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorImageInfo;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.lwjgl.vulkan.VkDescriptorSetAllocateInfo;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBinding;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBindingFlagsCreateInfo;
import org.lwjgl.vulkan.VkDescriptorSetLayoutCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkWriteDescriptorSet;

import java.nio.LongBuffer;

import static org.lwjgl.vulkan.VK13.*;

/**
 * The long list of pictures as the card has it bound: so many places, each a picture to be read by whichever thing is
 * told the place. It is one and the same for every look that reads pictures and is bound as it stands; a place in it
 * may be written while it is bound, so long as nothing being drawn reads that place, and one that nothing reads need
 * hold nothing.
 */
final class Listing {

    /** How a place may be written: after the list is bound, and while others of it are read; and many hold nothing. */
    private static final int LOOSELY = VK_DESCRIPTOR_BINDING_PARTIALLY_BOUND_BIT
            | VK_DESCRIPTOR_BINDING_UPDATE_AFTER_BIND_BIT | VK_DESCRIPTOR_BINDING_UPDATE_UNUSED_WHILE_PENDING_BIT;

    private final Reach reach;
    private final Laid laid = new Laid();
    private final int places;
    private final Kept<Of.Told> told;
    private final Kept<Of.Tellings> tellings;
    private final Kept<Of.Bound> bound;

    /** A list of {@code places} places, none of them written. */
    Listing(final Reach reach, final int places) {
        this.reach = reach;
        this.places = places;
        this.told = told();
        this.tellings = tellings();
        this.bound = bound();
    }

    private Kept<Of.Told> told() {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorSetLayoutBinding.Buffer one = VkDescriptorSetLayoutBinding.calloc(1, stack)
                    .binding(laid.picturesBound()).descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
                    .descriptorCount(places).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
            final VkDescriptorSetLayoutBindingFlagsCreateInfo loosely = VkDescriptorSetLayoutBindingFlagsCreateInfo
                    .calloc(stack).sType$Default().bindingCount(1).pBindingFlags(stack.ints(LOOSELY));
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateDescriptorSetLayout").of(vkCreateDescriptorSetLayout(device,
                    VkDescriptorSetLayoutCreateInfo.calloc(stack).sType$Default().pNext(loosely.address())
                            .flags(VK_DESCRIPTOR_SET_LAYOUT_CREATE_UPDATE_AFTER_BIND_POOL_BIT).pBindings(one), null,
                    made));
            return reach.owner().kept("a list of pictures, described", made.get(0),
                    raw -> vkDestroyDescriptorSetLayout(device, raw, null));
        }
    }

    private Kept<Of.Tellings> tellings() {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorPoolSize.Buffer all = VkDescriptorPoolSize.calloc(1, stack)
                    .type(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(places);
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateDescriptorPool").of(vkCreateDescriptorPool(device, VkDescriptorPoolCreateInfo
                    .calloc(stack).sType$Default().flags(VK_DESCRIPTOR_POOL_CREATE_UPDATE_AFTER_BIND_BIT).maxSets(1)
                    .pPoolSizes(all), null, made));
            return reach.owner().kept("a list of pictures, kept", made.get(0),
                    raw -> vkDestroyDescriptorPool(device, raw, null));
        }
    }

    private Kept<Of.Bound> bound() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkAllocateDescriptorSets").of(vkAllocateDescriptorSets(reach.device(),
                    VkDescriptorSetAllocateInfo.calloc(stack).sType$Default().descriptorPool(tellings.raw())
                            .pSetLayouts(stack.longs(told.raw())), made));
            return reach.owner().kept("a list of pictures, bound", made.get(0), raw -> { });
        }
    }

    /**
     * {@code many} places from {@code place} on made to hold the picture seen as {@code view}, read the way
     * {@code sampler} reads.
     */
    void written(final int place, final int many, final Kept<Of.View> view, final Kept<Of.Sampler> sampler) {
        // a whole list is more than the stack is for
        final VkDescriptorImageInfo.Buffer read = VkDescriptorImageInfo.calloc(many);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (int one = 0; one < many; one++) {
                read.get(one).sampler(sampler.raw()).imageView(view.raw())
                        .imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL);
            }
            vkUpdateDescriptorSets(reach.device(), VkWriteDescriptorSet.calloc(1, stack).sType$Default()
                    .dstSet(bound.raw()).dstBinding(laid.picturesBound()).dstArrayElement(place)
                    .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(many).pImageInfo(read),
                    null);
        } finally {
            read.free();
        }
    }

    /** How many places it has. */
    int places() {
        return places;
    }

    /** It described, for a look that reads pictures to be built with. */
    Kept<Of.Told> described() {
        return told;
    }

    /** It ready to be bound. */
    Kept<Of.Bound> ready() {
        return bound;
    }

    void close() {
        bound.close();
        tellings.close();
        told.close();
    }
}
