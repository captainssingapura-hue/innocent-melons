package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.shade.Covered;
import com.example.fxsuite.vulkan.shade.Shader;
import com.example.fxsuite.vulkan.shade.Stage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBinding;
import org.lwjgl.vulkan.VkDescriptorSetLayoutCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkGraphicsPipelineCreateInfo;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPipelineVertexInputStateCreateInfo;
import org.lwjgl.vulkan.VkPushConstantRange;

import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.vulkan.VK13.*;

/**
 * A look on the card that covers a whole picture and reads others, built once and ready to draw with: its two
 * shaders compiled, how it reads its pictures and what it is told described, all from what {@link Covered} says.
 * It is drawn as one triangle over all of the picture, and asks no depth and keeps none. Which pictures it reads is
 * said by whoever draws with it, each time; the kit knows nothing of what it does with them. Closed, it lets go of
 * all it made, newest first.
 */
public final class Covering implements AutoCloseable {

    /** What a covering look draws on. */
    public enum Onto {
        /** Wide colours, written over what was there. */
        WIDE,
        /** Wide colours, added to what was there. */
        WIDE_ADDED,
        /** The colours a screen takes, with the picture of depths that is drawn against beside them, not asked. */
        SHOWN
    }

    private final Covered covered;
    private final Onto onto;
    private final Kept<Of.Told> reads;
    private final Kept<Of.Telling> telling;
    private final Kept<Of.Pipeline> pipeline;

    /** The look {@code covered} describes, the shader for each pixel {@code fragment}, drawing {@code onto}. */
    Covering(final Reach reach, final Compiler compiler, final Covered covered, final Shader fragment,
             final Onto onto) {
        if (fragment.stage() != Stage.FRAGMENT) {
            throw new IllegalArgumentException("a look that covers a picture is given the shader for each pixel, not "
                    + fragment.stage());
        }
        this.covered = covered;
        this.onto = onto;
        this.reads = reads(reach);
        this.telling = telling(reach);
        this.pipeline = pipeline(reach, compiler, fragment);
    }

    /** How its pictures are read, described: each read at a place of its own, from nothing on. */
    private Kept<Of.Told> reads(final Reach reach) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorSetLayoutBinding.Buffer each = VkDescriptorSetLayoutBinding
                    .calloc(covered.pictures(), stack);
            for (int which = 0; which < covered.pictures(); which++) {
                each.get(which).binding(which).descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
                        .descriptorCount(1).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
            }
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateDescriptorSetLayout").of(vkCreateDescriptorSetLayout(device,
                    VkDescriptorSetLayoutCreateInfo.calloc(stack).sType$Default().pBindings(each), null, made));
            return reach.owner().kept("a covering look's pictures, described", made.get(0),
                    raw -> vkDestroyDescriptorSetLayout(device, raw, null));
        }
    }

    /** All it is told, described: its pictures, and what is pushed with each time it is drawn. */
    private Kept<Of.Telling> telling(final Reach reach) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkPushConstantRange.Buffer pushed = VkPushConstantRange.calloc(1, stack)
                    .stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT).offset(0).size(covered.told().blockBytes());
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreatePipelineLayout").of(vkCreatePipelineLayout(device,
                    VkPipelineLayoutCreateInfo.calloc(stack).sType$Default().pSetLayouts(stack.longs(reads.raw()))
                            .pPushConstantRanges(pushed), null, made));
            return reach.owner().kept("a covering look's telling, described", made.get(0),
                    raw -> vkDestroyPipelineLayout(device, raw, null));
        }
    }

    private Kept<Of.Pipeline> pipeline(final Reach reach, final Compiler compiler, final Shader fragment) {
        final VkDevice device = reach.device();
        final Piped piped = new Piped(reach, compiler);
        final List<Kept<Of.Module>> modules = new ArrayList<>(List.of(piped.module(covered.vertex())));
        try (MemoryStack stack = MemoryStack.stackPush()) {
            modules.add(piped.module(fragment));
            final Fixed fixed = new Fixed(stack);
            final VkGraphicsPipelineCreateInfo.Buffer asked = VkGraphicsPipelineCreateInfo.calloc(1, stack)
                    .sType$Default()
                    .pNext(fixed.covering(onto == Onto.SHOWN ? Paper.COLOUR : Paper.WIDE, onto == Onto.SHOWN)
                            .address())
                    .pStages(piped.stages(modules, stack))
                    .pVertexInputState(VkPipelineVertexInputStateCreateInfo.calloc(stack).sType$Default())
                    .pInputAssemblyState(fixed.triangles()).pViewportState(fixed.sized())
                    .pRasterizationState(fixed.anyFacing()).pMultisampleState(fixed.sampledOnce())
                    .pDepthStencilState(fixed.unheeded()).pColorBlendState(fixed.laid(onto == Onto.WIDE_ADDED))
                    .pDynamicState(fixed.saidLater()).layout(telling.raw());
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateGraphicsPipelines")
                    .of(vkCreateGraphicsPipelines(device, VK_NULL_HANDLE, asked, null, made));
            return reach.owner().kept("a covering look", made.get(0), raw -> vkDestroyPipeline(device, raw, null));
        } finally {
            modules.reversed().forEach(Kept::close);
        }
    }

    /** What it was described by. */
    public Covered covered() {
        return covered;
    }

    /** What it draws on. */
    public Onto onto() {
        return onto;
    }

    Kept<Of.Told> reads() {
        return reads;
    }

    Kept<Of.Telling> telling() {
        return telling;
    }

    Kept<Of.Pipeline> pipeline() {
        return pipeline;
    }

    @Override
    public void close() {
        pipeline.close();
        telling.close();
        reads.close();
    }
}
