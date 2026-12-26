package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;

import static org.lwjgl.vulkan.VK13.*;

/**
 * How a card reads a picture that is seen at a slant, where a pixel covers much of it one way and little the other. A
 * card that can takes several readings along the long way, each as fine as the short way asks, where one that cannot
 * reads as coarsely as the long way asks and blurs both: Vulkan's anisotropic filtering, which a card may have and is
 * to be opened with. How many readings it takes at the most is the card's to say, and never more than sixteen here;
 * {@code -Dvulkan.slanted=} so many has it take fewer, and 1 has every picture read as a card without it reads it.
 */
record Slanted(VkPhysicalDevice card) {

    private static final int MOST = 16;

    /** Whether the card can, and is asked to. */
    boolean asked() {
        return Integer.getInteger("vulkan.slanted", MOST) > 1 && can();
    }

    private boolean can() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPhysicalDeviceFeatures has = VkPhysicalDeviceFeatures.malloc(stack);
            vkGetPhysicalDeviceFeatures(card, has);
            return has.samplerAnisotropy();
        }
    }

    /** How many readings it takes along a slant, at the most: one, where it cannot or is asked for no more. */
    float readings() {
        if (!asked()) {
            return 1;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPhysicalDeviceProperties has = VkPhysicalDeviceProperties.malloc(stack);
            vkGetPhysicalDeviceProperties(card, has);
            return Math.min(Integer.getInteger("vulkan.slanted", MOST), has.limits().maxSamplerAnisotropy());
        }
    }
}
