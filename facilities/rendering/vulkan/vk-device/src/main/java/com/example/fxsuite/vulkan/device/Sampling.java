package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkSamplerCreateInfo;

import java.nio.LongBuffer;

import static org.lwjgl.vulkan.VK13.*;

/**
 * How a picture is read between its pixels: the four nearest blended, as colours are read, or the one nearest alone,
 * as numbers are that would mean nothing blended with a neighbour's; at the edge, the edge's own.
 */
record Sampling(Reach reach) {

    /** Reading with the four nearest pixels blended, called {@code name}. */
    Kept<Of.Sampler> blended(final String name) {
        return made(name, VK_FILTER_LINEAR);
    }

    /** Reading the nearest pixel alone, called {@code name}. */
    Kept<Of.Sampler> nearest(final String name) {
        return made(name, VK_FILTER_NEAREST);
    }

    private Kept<Of.Sampler> made(final String name, final int filter) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkSamplerCreateInfo asked = VkSamplerCreateInfo.calloc(stack).sType$Default()
                    .magFilter(filter).minFilter(filter).mipmapMode(VK_SAMPLER_MIPMAP_MODE_NEAREST)
                    .addressModeU(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE)
                    .addressModeV(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE)
                    .addressModeW(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE);
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateSampler").of(vkCreateSampler(device, asked, null, made));
            return reach.owner().kept(name, made.get(0), raw -> vkDestroySampler(device, raw, null));
        }
    }
}
