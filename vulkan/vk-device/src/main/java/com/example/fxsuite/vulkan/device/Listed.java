package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures2;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties2;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan12Features;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan12Properties;

import static org.lwjgl.vulkan.VK13.*;

/**
 * Whether a card keeps a long list of pictures for its looks to read any of, and how long: that a shader may read a
 * different one at every pixel, by a number worked out; that a place in the list may be written while the list is
 * bound and others of it are read; and that places nothing reads may hold nothing. Vulkan calls it descriptor indexing.
 * Every card that answers rays has it, and nearly every other of the last ten years; one without builds no look that
 * reads pictures, and draws everything else as it did.
 */
record Listed(VkPhysicalDevice card) {

    /** As long as a list is made: more than any card has the memory for, of pictures large enough to be looked at. */
    private static final int LONG = 16_384;

    /** Whether the card can. */
    boolean can() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPhysicalDeviceVulkan12Features has = VkPhysicalDeviceVulkan12Features.calloc(stack).sType$Default();
            vkGetPhysicalDeviceFeatures2(card, VkPhysicalDeviceFeatures2.calloc(stack).sType$Default()
                    .pNext(has.address()));
            return has.descriptorIndexing() && has.shaderSampledImageArrayNonUniformIndexing()
                    && has.descriptorBindingSampledImageUpdateAfterBind()
                    && has.descriptorBindingUpdateUnusedWhilePending() && has.descriptorBindingPartiallyBound()
                    && has.runtimeDescriptorArray() && places() > 1;
        }
    }

    /** {@code switched} on for a card that can, for it to be opened with. */
    VkPhysicalDeviceVulkan12Features asked(final VkPhysicalDeviceVulkan12Features switched) {
        final boolean can = can();
        return switched.descriptorIndexing(can).shaderSampledImageArrayNonUniformIndexing(can)
                .descriptorBindingSampledImageUpdateAfterBind(can).descriptorBindingUpdateUnusedWhilePending(can)
                .descriptorBindingPartiallyBound(can).runtimeDescriptorArray(can);
    }

    /** How many places a list has: as many as the card takes in one, and no more than are of any use. */
    int places() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPhysicalDeviceVulkan12Properties has = VkPhysicalDeviceVulkan12Properties.calloc(stack)
                    .sType$Default();
            vkGetPhysicalDeviceProperties2(card, VkPhysicalDeviceProperties2.calloc(stack).sType$Default()
                    .pNext(has.address()));
            int most = LONG;
            // counted unsigned: a card that takes any number says the largest there is
            for (final int limit : new int[] {has.maxDescriptorSetUpdateAfterBindSampledImages(),
                    has.maxDescriptorSetUpdateAfterBindSamplers(),
                    has.maxPerStageDescriptorUpdateAfterBindSampledImages(),
                    has.maxPerStageDescriptorUpdateAfterBindSamplers(),
                    has.maxUpdateAfterBindDescriptorsInAllPools()}) {
                most = (int) Math.min(most, Integer.toUnsignedLong(limit));
            }
            // a few left for what else a look is bound
            return most == LONG ? most : most - 16;
        }
    }
}
