package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorImageInfo;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.lwjgl.vulkan.VkDescriptorSetAllocateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkWriteDescriptorSet;

import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.lwjgl.vulkan.VK13.*;

/**
 * A wide picture at one size, and all that is drawn and read with it: the picture of wide colours a frame is drawn
 * on and the depths it is drawn against; so many more pictures of wide colours, each half as wide and tall as the
 * one before; and, for each look that reads any of them, which it reads. The first level is read from the picture
 * a frame is drawn on, each after it from the one before; going back up, each level is read onto the one before
 * it; and the last look reads the picture a frame was drawn on and the first level.
 */
final class Levels {

    /** How many pixels across the meter's first picture is, and half as many down; and how many it has to one. */
    static final int METERED = 64;
    static final int METER_STEPS = 7;
    /** How many readings the look that gathers has, at most. */
    private static final int GATHERINGS = 3;

    private final Reach reach;
    private final int width;
    private final int height;
    private final Sheet scene;
    private final Sheet depths;
    /** A second picture as large as the scene's, and what reads the scene and it with the depths, where worked over. */
    private final Sheet other;
    private final List<Kept<Of.Bound>> reworking = new ArrayList<>();
    private final Past past;
    private final List<Sheet> levels = new ArrayList<>();
    private final Kept<Of.Tellings> pool;
    private final List<Kept<Of.Bound>> down = new ArrayList<>();
    private final List<Kept<Of.Bound>> up = new ArrayList<>();
    private final Kept<Of.Bound> last;
    /** The meter's pictures, from the first, {@link #METERED} across, down to one pixel; and what reads each. */
    private final List<Sheet> meter = new ArrayList<>();
    private final List<Kept<Of.Bound>> metering = new ArrayList<>();
    /**
     * Where a picture made several times over is gathered, where it is to be, and what the look that gathers reads:
     * the picture to begin the gathering, the picture to add to it, and the gathering to put back on the picture.
     */
    private final Optional<Sheet> gathered;
    private final List<Kept<Of.Bound>> gathering = new ArrayList<>();

    /**
     * The pictures for a frame {@code width} pixels by {@code height}, with {@code many} levels under it, each made
     * ready to be read with nothing on it by {@code strokes}; and what {@code wide}'s looks read of them, read the way
     * {@code sampler} reads.
     */
    Levels(final Reach reach, final Strokes strokes, final Wide wide, final Kept<Of.Sampler> sampler,
           final int width, final int height, final boolean gathers) {
        this.reach = reach;
        this.width = width;
        this.height = height;
        final int many = wide.many();
        this.gathered = gathers ? Optional.of(new Sheet(reach, "a wide picture gathered", Paper.WIDE, width,
                height)) : Optional.empty();
        this.scene = new Sheet(reach, "a wide picture", Paper.WIDE, width, height);
        this.depths = new Sheet(reach, "a wide picture's depths", Paper.DEPTH_LOOKED_UP, width, height);
        this.other = new Sheet(reach, "a wide picture's second", Paper.WIDE, width, height);
        for (int level = 1; level <= many; level++) {
            levels.add(new Sheet(reach, "a wide picture's level " + level, Paper.WIDE, wide(level), tall(level)));
        }
        for (int step = 0; step < METER_STEPS; step++) {
            meter.add(new Sheet(reach, "a wide picture's meter " + step, Paper.WIDE, METERED >> step,
                    Math.max(1, METERED / 2 >> step)));
        }
        this.pool = pool(2 * many + 1 + METER_STEPS + GATHERINGS + 2, 2 * many + 2 + METER_STEPS + GATHERINGS + 4);
        reworking.add(bound(wide.last().reads(), scene, sampler, wide.reworking().nearest()));
        reworking.add(bound(wide.last().reads(), other, sampler, wide.reworking().nearest()));
        this.past = new Past(other.view(), depths.view(), sampler, wide.reworking().nearest());
        strokes.moved(other.image(), Move.TO_BE_SAMPLED_EMPTY);
        gathered.ifPresent(sheet -> {
            gathering.add(bound(wide.gather().reads(), List.of(scene), sampler));
            gathering.add(bound(wide.added().reads(), List.of(scene), sampler));
            gathering.add(bound(wide.gather().reads(), List.of(sheet), sampler));
        });
        for (int level = 1; level <= many; level++) {
            down.add(bound(wide.down().reads(), List.of(level == 1 ? scene : levels.get(level - 2)), sampler));
            if (level > 1) {
                up.add(bound(wide.up().reads(), List.of(levels.get(level - 1)), sampler));
            }
        }
        this.last = bound(wide.last().reads(), List.of(scene, levels.getFirst()), sampler);
        for (int step = 0; step < METER_STEPS; step++) {
            metering.add(bound((step == 0 ? wide.first() : wide.reduce()).reads(), List.of(step == 0 ? scene
                    : meter.get(step - 1)), sampler));
        }
        levels.forEach(sheet -> strokes.moved(sheet.image(), Move.TO_BE_SAMPLED_EMPTY));
    }

    /** Where {@code sets} readings of {@code pictures} pictures in all are kept. */
    private Kept<Of.Tellings> pool(final int sets, final int pictures) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkDescriptorPoolSize.Buffer each = VkDescriptorPoolSize.calloc(1, stack);
            each.get(0).type(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(pictures);
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkCreateDescriptorPool").of(vkCreateDescriptorPool(device,
                    VkDescriptorPoolCreateInfo.calloc(stack).sType$Default().maxSets(sets).pPoolSizes(each), null,
                    made));
            return reach.owner().kept("a wide picture's readings, kept", made.get(0),
                    raw -> vkDestroyDescriptorPool(device, raw, null));
        }
    }

    /** One reading of {@code pictures}, each at its own place from nothing on, as {@code reads} describes them. */
    private Kept<Of.Bound> bound(final Kept<Of.Told> reads, final List<Sheet> pictures,
                                 final Kept<Of.Sampler> sampler) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkAllocateDescriptorSets").of(vkAllocateDescriptorSets(device,
                    VkDescriptorSetAllocateInfo.calloc(stack).sType$Default().descriptorPool(pool.raw())
                            .pSetLayouts(stack.longs(reads.raw())), made));
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(pictures.size(), stack);
            for (int which = 0; which < pictures.size(); which++) {
                final VkDescriptorImageInfo.Buffer read = VkDescriptorImageInfo.calloc(1, stack)
                        .sampler(sampler.raw()).imageView(pictures.get(which).view().raw())
                        .imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL);
                written.get(which).sType$Default().dstSet(made.get(0)).dstBinding(which)
                        .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1)
                        .pImageInfo(read);
            }
            vkUpdateDescriptorSets(device, written, null);
            return reach.owner().kept("a wide picture's reading", made.get(0), raw -> { });
        }
    }

    /** One reading of two pictures: {@code colours}, and after it the depths, read as {@code nearest} reads. */
    private Kept<Of.Bound> bound(final Kept<Of.Told> reads, final Sheet colours, final Kept<Of.Sampler> sampler,
                                 final Kept<Of.Sampler> nearest) {
        final VkDevice device = reach.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final LongBuffer made = stack.mallocLong(1);
            new Checked("vkAllocateDescriptorSets").of(vkAllocateDescriptorSets(device,
                    VkDescriptorSetAllocateInfo.calloc(stack).sType$Default().descriptorPool(pool.raw())
                            .pSetLayouts(stack.longs(reads.raw())), made));
            final VkWriteDescriptorSet.Buffer written = VkWriteDescriptorSet.calloc(2, stack);
            written.get(0).sType$Default().dstSet(made.get(0)).dstBinding(0)
                    .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1)
                    .pImageInfo(VkDescriptorImageInfo.calloc(1, stack).sampler(sampler.raw())
                            .imageView(colours.view().raw()).imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL));
            written.get(1).sType$Default().dstSet(made.get(0)).dstBinding(1)
                    .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1)
                    .pImageInfo(VkDescriptorImageInfo.calloc(1, stack).sampler(nearest.raw())
                            .imageView(depths.view().raw())
                            .imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_READ_ONLY_OPTIMAL));
            vkUpdateDescriptorSets(device, written, null);
            return reach.owner().kept("a wide picture's reading, worked over", made.get(0), raw -> { });
        }
    }

    /** The second picture: what a scene is worked over on, and where what was drawn before a look is kept. */
    Sheet other() {
        return other;
    }

    /** What a look that reads what is behind it reads: the second picture, and the depths. */
    Past past() {
        return past;
    }

    /** What a look that works the scene over reads: at nothing the scene and its depths, at one the second picture. */
    Kept<Of.Bound> reworking(final int which) {
        return reworking.get(which);
    }

    /** Whether these are of a frame {@code wide} pixels by {@code tall}. */
    boolean fit(final int wide, final int tall) {
        return wide == width && tall == height;
    }

    /** How many pixels wide level {@code level} is: half as many as the level before, and one at least. */
    int wide(final int level) {
        return Math.max(1, width >> level);
    }

    /** How many pixels tall level {@code level} is. */
    int tall(final int level) {
        return Math.max(1, height >> level);
    }

    /** What a frame is drawn on: the wide picture and its depths. */
    Ground ground() {
        return new Ground(scene.image(), scene.view(), depths, width, height);
    }

    /** The depths a frame is drawn against, kept for what is laid over it once it is finished. */
    Sheet depths() {
        return depths;
    }

    Sheet scene() {
        return scene;
    }

    /** Level {@code level}, counted from one. */
    Sheet level(final int level) {
        return levels.get(level - 1);
    }

    /** What the look going down reads to draw level {@code level}: the level before it, or the picture. */
    Kept<Of.Bound> down(final int level) {
        return down.get(level - 1);
    }

    /** What the look going up reads to add level {@code level} to the level before it. */
    Kept<Of.Bound> up(final int level) {
        return up.get(level - 2);
    }

    /** What the last look reads: the picture, and the first level. */
    Kept<Of.Bound> last() {
        return last;
    }

    /** The meter's picture at {@code step}, from nothing: the last one pixel. */
    Sheet meter(final int step) {
        return meter.get(step);
    }

    /** What the meter's look at {@code step} reads: the picture, or the meter's picture before. */
    Kept<Of.Bound> metering(final int step) {
        return metering.get(step);
    }

    /** Whether it has where a picture made several times over is gathered. */
    boolean gathers() {
        return gathered.isPresent();
    }

    /** Where a picture made several times over is gathered. */
    Sheet gathered() {
        return gathered.orElseThrow();
    }

    /**
     * What the look that gathers reads, {@code which} of three: the picture, to begin the gathering; the picture, to
     * add to it; the gathering, to put back on the picture.
     */
    Kept<Of.Bound> gathering(final int which) {
        return gathering.get(which);
    }

    void close() {
        reworking.reversed().forEach(Kept::close);
        gathering.reversed().forEach(Kept::close);
        metering.reversed().forEach(Kept::close);
        last.close();
        up.reversed().forEach(Kept::close);
        down.reversed().forEach(Kept::close);
        pool.close();
        meter.reversed().forEach(Sheet::close);
        levels.reversed().forEach(Sheet::close);
        other.close();
        depths.close();
        scene.close();
        gathered.ifPresent(Sheet::close);
    }
}
