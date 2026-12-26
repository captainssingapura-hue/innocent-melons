package com.example.fxsuite.vulkan.device;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceAccelerationStructureFeaturesKHR;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures;
import org.lwjgl.vulkan.VkPhysicalDeviceRayQueryFeaturesKHR;
import org.lwjgl.vulkan.VkPhysicalDeviceRayTracingPositionFetchFeaturesKHR;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan12Features;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan13Features;
import org.lwjgl.vulkan.VkQueue;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.vulkan.VK13.*;

/**
 * The card as the kit's own classes reach it: the card chosen, opened; the queue its commands are sent down; and the
 * owner of whatever is made on it for others. Opened with what the kit draws by: drawing straight to a picture's
 * views, with no pass described ahead; and, where the card has it, with what answers rays, what keeps a long
 * list of pictures and what reads them finely along a slant. Nothing made on it outlives it: its own owner closes it
 * last of all.
 */
final class Reach {

    private final Choosing.Chosen chosen;
    private final VkDevice device;
    private final Kept<Of> opened;
    private final VkQueue queue;
    private final Owner theirs;
    private final Holding holding = new Holding();
    /** Whether it was opened to answer rays. */
    private final boolean rays;
    /** Whether it was opened to keep a long list of pictures. */
    private final boolean lists;
    /** How many readings of a picture it takes along a slant, at the most. */
    private final float slanted;

    /** {@code chosen} opened, kept by {@code own}; what is made on it for others kept by {@code theirs}. */
    Reach(final Choosing.Chosen chosen, final List<String> windowed, final Owner own, final Owner theirs) {
        this.chosen = chosen;
        this.theirs = theirs;
        final Rays answering = new Rays(chosen.card());
        this.rays = Boolean.parseBoolean(System.getProperty("vulkan.rays", "true")) && answering.answered();
        final List<String> opened = new ArrayList<>(windowed);
        opened.addAll(rays ? answering.needed() : List.of());
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDeviceQueueCreateInfo.Buffer queues = VkDeviceQueueCreateInfo.calloc(1, stack).sType$Default()
                    .queueFamilyIndex(chosen.family()).pQueuePriorities(stack.floats(1));
            final VkPhysicalDeviceVulkan13Features drawnBy = VkPhysicalDeviceVulkan13Features.calloc(stack)
                    .sType$Default().dynamicRendering(true).shaderDemoteToHelperInvocation(true);
            final Listed listed = new Listed(chosen.card());
            this.lists = listed.can();
            final VkPhysicalDeviceVulkan12Features switched = listed.asked(VkPhysicalDeviceVulkan12Features.calloc(
                    stack).sType$Default().bufferDeviceAddress(rays));
            if (rays) {
                switched.pNext(rayed(stack));
            }
            drawnBy.pNext(switched.address());
            final Slanted reading = new Slanted(chosen.card());
            this.slanted = reading.readings();
            final PointerBuffer extensions = stack.mallocPointer(opened.size());
            opened.forEach(extension -> extensions.put(stack.UTF8(extension)));
            final VkDeviceCreateInfo asked = VkDeviceCreateInfo.calloc(stack).sType$Default()
                    .pNext(drawnBy.address()).pQueueCreateInfos(queues).ppEnabledExtensionNames(extensions.flip())
                    .pEnabledFeatures(VkPhysicalDeviceFeatures.calloc(stack).samplerAnisotropy(reading.asked()));
            final PointerBuffer made = stack.mallocPointer(1);
            new Checked("vkCreateDevice").of(vkCreateDevice(chosen.card(), asked, null, made));
            final VkDevice card = new VkDevice(made.get(0), chosen.card(), asked);
            this.device = card;
            this.opened = own.kept("the card " + chosen.name(), card.address(), raw -> vkDestroyDevice(card, null));
            final PointerBuffer down = stack.mallocPointer(1);
            vkGetDeviceQueue(card, chosen.family(), 0, down);
            this.queue = new VkQueue(down.get(0), card);
        }
    }

    /** What a card that answers rays is opened with switched on, one thing leading to the next; the first. */
    private long rayed(final MemoryStack stack) {
        final VkPhysicalDeviceRayQueryFeaturesKHR asks = VkPhysicalDeviceRayQueryFeaturesKHR.calloc(stack)
                .sType$Default().rayQuery(true);
        final VkPhysicalDeviceRayTracingPositionFetchFeaturesKHR reads =
                VkPhysicalDeviceRayTracingPositionFetchFeaturesKHR.calloc(stack).sType$Default()
                        .rayTracingPositionFetch(true);
        asks.pNext(reads.address());
        return VkPhysicalDeviceAccelerationStructureFeaturesKHR.calloc(stack).sType$Default()
                .accelerationStructure(true).pNext(asks.address()).address();
    }

    /**
     * Whether the card answers rays: whether a look may ask if anything stands along a straight line. So where the
     * card has what that takes, unless the run is told {@code -Dvulkan.rays=false}.
     */
    boolean rays() {
        return rays;
    }

    /** Whether the card keeps a long list of pictures for its looks to read any of ({@link Listed}). */
    boolean lists() {
        return lists;
    }

    /**
     * How many readings of a picture the card takes along the long way of what a pixel covers of it, at the most: one,
     * where it takes no more.
     */
    float slanted() {
        return slanted;
    }

    /** The card, to make a call on: for its own thread, and while it is open. */
    VkDevice device() {
        opened.raw();
        return device;
    }

    /** The card before it is opened, to ask what it has. */
    VkPhysicalDevice card() {
        opened.raw();
        return chosen.card();
    }

    /** The way in to Vulkan the card was chosen through: what a window's surface is made on. */
    VkInstance way() {
        opened.raw();
        return chosen.card().getInstance();
    }

    /** The queue commands are sent down. */
    VkQueue queue() {
        opened.raw();
        return queue;
    }

    /** Which of the card's families of queues that queue is of. */
    int family() {
        return chosen.family();
    }

    String name() {
        return chosen.name();
    }

    /** How much memory is held on the card, counted as it is asked for and let go. */
    Holding holding() {
        return holding;
    }

    /** The owner of whatever is made on the card for others. */
    Owner owner() {
        return theirs;
    }
}
