package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.shade.Shader;
import com.example.fxsuite.vulkan.shade.Stage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkComputePipelineCreateInfo;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBinding;
import org.lwjgl.vulkan.VkDescriptorSetLayoutCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkMemoryBarrier;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPipelineShaderStageCreateInfo;
import org.lwjgl.vulkan.VkPushConstantRange;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.List;

import static org.lwjgl.vulkan.KHRAccelerationStructure.VK_PIPELINE_STAGE_ACCELERATION_STRUCTURE_BUILD_BIT_KHR;
import static org.lwjgl.vulkan.VK13.*;

/**
 * A rule the card works a mesh's points out by, with no picture drawn: for meshes whose points change from frame to
 * frame by a rule the card can follow, so that Java hands over only what the rule is told and never the points. The
 * rule is a shader run once for each point. It reads four things, each a run of numbers, bound at nothing to three:
 * the points as the mesh was sent, something more said of each point when it was sent, what it is told this time, and
 * the points it writes, laid out as the mesh's are; and it is pushed how many points there are, as one whole number.
 * What it does with them is its own: the kit knows nothing of it.
 *
 * <p>Many meshes are worked out in one go ({@link #done}), their triangles for rays fitted again to them, and all of
 * it is done before that comes back. Never while a frame is drawn.
 */
public final class Working implements AutoCloseable {

    /** How many points the rule is run for at once, which its shader says too. */
    public static final int TOGETHER = 64;
    private static final int READS = 4;

    private final Reach reach;
    private final Recording recording;
    private final Kept<Of.Told> reads;
    private final Kept<Of.Telling> telling;
    private final Kept<Of.Pipeline> pipeline;

    Working(final Reach reach, final Recording recording, final Compiler compiler, final Shader rule) {
        if (rule.stage() != Stage.COMPUTE) {
            throw new IllegalArgumentException("a rule points are worked out by is a shader run for each point, not "
                    + rule.stage());
        }
        this.reach = reach;
        this.recording = recording;
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorSetLayoutBinding.Buffer each = VkDescriptorSetLayoutBinding.calloc(READS, stack);
            for (int which = 0; which < READS; which++) {
                each.get(which).binding(which).descriptorType(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(1)
                        .stageFlags(VK_SHADER_STAGE_COMPUTE_BIT);
            }
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateDescriptorSetLayout").of(vkCreateDescriptorSetLayout(device,
                    VkDescriptorSetLayoutCreateInfo.calloc(stack).sType$Default().pBindings(each), null, made));
            this.reads = reach.owner().kept("a rule's readings, described", made.get(0),
                    raw -> vkDestroyDescriptorSetLayout(device, raw, null));
            new Checked("vkCreatePipelineLayout").of(vkCreatePipelineLayout(device,
                    VkPipelineLayoutCreateInfo.calloc(stack).sType$Default().pSetLayouts(stack.longs(reads.raw()))
                            .pPushConstantRanges(VkPushConstantRange.calloc(1, stack)
                                    .stageFlags(VK_SHADER_STAGE_COMPUTE_BIT).offset(0).size(Integer.BYTES)), null,
                    made));
            this.telling = reach.owner().kept("a rule's telling, described", made.get(0),
                    raw -> vkDestroyPipelineLayout(device, raw, null));
            final Kept<Of.Module> module = new Piped(reach, compiler).module(rule);
            try {
                final VkComputePipelineCreateInfo.Buffer asked = VkComputePipelineCreateInfo.calloc(1, stack)
                        .sType$Default().layout(telling.raw());
                asked.get(0).stage(VkPipelineShaderStageCreateInfo.calloc(stack).sType$Default()
                        .stage(VK_SHADER_STAGE_COMPUTE_BIT).module(module.raw()).pName(stack.UTF8("main")));
                new Checked("vkCreateComputePipelines")
                        .of(vkCreateComputePipelines(device, VK_NULL_HANDLE, asked, null, made));
                this.pipeline = reach.owner().kept("a rule", made.get(0),
                        raw -> vkDestroyPipeline(device, raw, null));
            } finally {
                module.close();
            }
        }
    }

    Kept<Of.Told> reads() {
        return reads;
    }

    /**
     * Each of {@code meshes} worked out afresh, told what {@code told} holds for it, in their order; and its
     * triangles for rays fitted again to it. All in one go, and done before this comes back. Each was sent to be
     * worked out by this rule.
     */
    public void done(final List<Sent> meshes, final List<ByteBuffer> told) {
        if (meshes.size() != told.size()) {
            throw new IllegalArgumentException(meshes.size() + " meshes are not told by " + told.size());
        }
        if (meshes.isEmpty()) {
            return;
        }
        for (int which = 0; which < meshes.size(); which++) {
            meshes.get(which).told(this, told.get(which));
        }
        final Strokes strokes = recording.begun();
        final VkCommandBuffer commands = strokes.commands();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            vkCmdBindPipeline(commands, VK_PIPELINE_BIND_POINT_COMPUTE, pipeline.raw());
            for (final Sent mesh : meshes) {
                vkCmdBindDescriptorSets(commands, VK_PIPELINE_BIND_POINT_COMPUTE, telling.raw(), 0,
                        stack.longs(mesh.worked().raw()), null);
                vkCmdPushConstants(commands, telling.raw(), VK_SHADER_STAGE_COMPUTE_BIT, 0,
                        stack.ints(mesh.many()));
                vkCmdDispatch(commands, (mesh.many() + TOGETHER - 1) / TOGETHER, 1, 1);
            }
            // what was written is read next by what draws and, on a card that answers rays, by what fits triangles
            vkCmdPipelineBarrier(commands, VK_PIPELINE_STAGE_COMPUTE_SHADER_BIT, VK_PIPELINE_STAGE_VERTEX_INPUT_BIT
                    | (reach.rays() ? VK_PIPELINE_STAGE_ACCELERATION_STRUCTURE_BUILD_BIT_KHR : 0), 0,
                    VkMemoryBarrier.calloc(1, stack).sType$Default().srcAccessMask(VK_ACCESS_SHADER_WRITE_BIT)
                            .dstAccessMask(VK_ACCESS_VERTEX_ATTRIBUTE_READ_BIT | VK_ACCESS_SHADER_READ_BIT), null,
                    null);
        }
        meshes.forEach(mesh -> mesh.refitted(strokes));
        recording.sent();
    }

    @Override
    public void close() {
        pipeline.close();
        telling.close();
        reads.close();
    }
}
