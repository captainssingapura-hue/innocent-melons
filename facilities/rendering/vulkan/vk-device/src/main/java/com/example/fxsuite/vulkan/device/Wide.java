package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkRenderingAttachmentInfo;
import org.lwjgl.vulkan.VkRenderingInfo;
import org.lwjgl.vulkan.VkViewport;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;

import static org.lwjgl.vulkan.VK13.*;

/**
 * A wide picture to draw frames on before they are shown: of colours that run far past what a screen shows, drawn
 * as any frame is, and then brought onto what is shown by looks that read it. Under it are so many levels, each
 * half as wide and tall as the one before: where it is asked, a look going down draws each level from the one
 * above it, and a look going up adds each back onto the one above it, before the last look reads the picture and
 * the first level and draws what is shown. What any of those looks does with what it reads is theirs: the kit
 * knows nothing of it.
 *
 * <p>Its pictures are made at the size of whatever it is drawn for, and made again when that size changes. Each
 * frame, the looks are told what was last said to them ({@link #told}).
 */
public final class Wide implements AutoCloseable {

    private final Reach reach;
    private final Covering down;
    private final Covering up;
    private final Covering last;
    private final int many;
    private final Meter meter;
    private final Kept<Of.Sampler> sampler;
    private final Reworked reworked;
    private Optional<Levels> levels = Optional.empty();
    private Filling downward;
    private Filling upward;
    private Filling lastly;
    private boolean chained;
    /** The look that gathers a picture made several times over, beginning the gathering, and adding to it. */
    private final Covering gather;
    private final Covering added;
    /** Which time of how many the picture is being made, and what the look that gathers is told each time and last. */
    private int time;
    private int times = 1;
    private Filling each;
    private Filling whole;

    /**
     * A wide picture with {@code many} levels under it, brought down by {@code down}, back up by {@code up} and onto
     * what is shown by {@code last}: the first two reading one picture each and drawing on wide colours, the last
     * reading two and drawing what is shown; and measured by {@code first} and {@code reduce}, as
     * {@link #metered} says; and a picture made several times over gathered by {@code gather} and {@code added}, as
     * {@link #gathering} says.
     */
    Wide(final Reach reach, final Covering down, final Covering up, final Covering last, final int many,
         final Covering first, final Covering reduce, final Covering gather, final Covering added) {
        if (gather.onto() != Covering.Onto.WIDE || added.onto() != Covering.Onto.WIDE_ADDED
                || gather.covered().pictures() != 1 || added.covered().pictures() != 1) {
            throw new IllegalArgumentException("a wide picture's look that gathers reads one picture, and writes wide"
                    + " colours to begin with and adds to them after");
        }
        this.gather = gather;
        this.added = added;
        if (many < 1 || down.covered().pictures() != 1 || up.covered().pictures() != 1
                || last.covered().pictures() != 2) {
            throw new IllegalArgumentException("a wide picture has a level or more, its looks going down and up "
                    + "reading one picture each and its last look two");
        }
        if (down.onto() != Covering.Onto.WIDE || up.onto() != Covering.Onto.WIDE_ADDED
                || last.onto() != Covering.Onto.SHOWN) {
            throw new IllegalArgumentException("a wide picture's look going down writes wide colours, its look going "
                    + "up adds to them, and its last look draws what is shown");
        }
        this.reach = reach;
        this.down = down;
        this.up = up;
        this.last = last;
        this.many = many;
        this.meter = new Meter(reach, first, reduce);
        this.sampler = new Sampling(reach).blended("the reading of wide colours");
        this.reworked = new Reworked(reach);
    }

    /**
     * Its scene worked over, from the next frame on, once it is drawn and before anything is made of it: by each of
     * {@code looks} in turn, told what {@code each} holds for it. A look reads two pictures, the scene's colours as
     * the look before left them and its depths as numbers, one for the nearest there is down to nothing, and writes
     * wide colours; they come two at a time. With none, as a picture always was.
     */
    public Wide reworked(final List<Covering> looks, final List<Filling> each) {
        reworked.asked(looks, each);
        return this;
    }

    Reworked reworking() {
        return reworked;
    }

    /**
     * Its looks told what they are to be told from the next frame on: the look going down {@code downward}, the look
     * going up {@code upward}, the last {@code lastly}; and whether the levels are drawn at all ({@code chain}).
     * Unchained, the last look still reads the first level, which holds what it last held or nothing: it is for
     * that look to read it only where it was asked to be drawn.
     */
    public Wide told(final Filling downward, final Filling upward, final Filling lastly, final boolean chain) {
        if (!downward.layout().equals(down.covered().told()) || !upward.layout().equals(up.covered().told())
                || !lastly.layout().equals(last.covered().told())) {
            throw new IllegalArgumentException("each look of a wide picture is told what it reads as its own");
        }
        this.downward = downward;
        this.upward = upward;
        this.lastly = lastly;
        this.chained = chain;
        return this;
    }

    /**
     * Its meter told what its two looks are told from the next frame on: the first, reading the picture onto a small
     * picture, {@code firstly}; the second, reading each small picture onto one half as wide and tall down to one
     * pixel, {@code reducing}; and whether to measure at all ({@code measure}). Measured, that one pixel is read
     * back once each frame is done ({@link #reading}).
     */
    public Wide metered(final Filling firstly, final Filling reducing, final boolean measure) {
        meter.told(firstly, reducing, measure);
        return this;
    }

    /**
     * The one pixel the last frame measured was brought down to, its four numbers as its looks left them; nothing
     * until a frame has been measured at the size drawn now.
     */
    public Optional<double[]> reading() {
        return meter.reading();
    }

    /**
     * The next frame drawn as the {@code time}th, from nothing, of {@code times} that one picture is made of: each is
     * gathered, the look that gathers told {@code each} for it, and once the last is, the gathering is put back on the
     * picture, told {@code whole}, and only then brought onto what is shown and measured. Before the last, what is
     * shown is the one time alone, to be drawn over. Once, as a picture always was.
     */
    public Wide gathering(final int time, final int times, final Filling each, final Filling whole) {
        if (times < 1 || time < 0 || time >= times) {
            throw new IllegalArgumentException("a picture is made once or more, and time " + time + " of " + times
                    + " is not one of them");
        }
        if (!each.layout().equals(gather.covered().told()) || !whole.layout().equals(gather.covered().told())) {
            throw new IllegalArgumentException("the look that gathers is told what it reads as its own");
        }
        this.time = time;
        this.times = times;
        this.each = each;
        this.whole = whole;
        return this;
    }

    Covering gather() {
        return gather;
    }

    Covering added() {
        return added;
    }

    Covering first() {
        return meter.first();
    }

    Covering reduce() {
        return meter.reduce();
    }

    int many() {
        return many;
    }

    Covering down() {
        return down;
    }

    Covering up() {
        return up;
    }

    Covering last() {
        return last;
    }

    /**
     * What a frame {@code width} pixels by {@code height} is drawn on: its pictures, made again by {@code strokes}
     * if they are not.
     */
    Ground ground(final int width, final int height, final Strokes strokes) {
        if (lastly == null) {
            throw new IllegalStateException("a wide picture is told what its looks are told before it is drawn on");
        }
        if (levels.isEmpty() || !levels.get().fit(width, height) || levels.get().gathers() != times > 1) {
            new Checked("vkDeviceWaitIdle").of(vkDeviceWaitIdle(reach.device()));
            levels.ifPresent(Levels::close);
            levels = Optional.empty();
            meter.forgotten();
            levels = Optional.of(new Levels(reach, strokes, this, sampler, width, height, times > 1));
        }
        reworked.begun();
        return levels.get().ground();
    }

    /** What a look of the frame being drawn reads of what was drawn before it. */
    Past past() {
        return levels.orElseThrow().past();
    }

    /** The frame being drawn parted where it has come to, by {@code strokes}, drawing on it having ended. */
    void parted(final Strokes strokes) {
        reworked.parted(strokes, levels.orElseThrow());
    }

    /**
     * The picture just drawn brought onto {@code shown}, by {@code commands}: the levels drawn, where they are asked
     * for; then drawing begun on {@code shown}, against the depths the scene was drawn against, kept, and the last
     * look drawn over all of it. What is drawn after this is drawn on {@code shown}, over what the last look drew,
     * hidden by what of the scene is nearer, as it is where the scene is drawn on what is shown itself.
     */
    void brought(final VkCommandBuffer commands, final Ground shown) {
        final Levels at = levels.orElseThrow();
        final Strokes strokes = new Strokes(commands);
        strokes.moved(at.scene().image(), Move.TO_BE_SAMPLED);
        reworked.done(this, commands, strokes, at);
        if (times > 1) {
            gathered(commands, strokes, at);
            if (time < times - 1) {
                shownOn(commands, strokes, shown, at);
                return;
            }
        }
        if (chained) {
            for (int level = 1; level <= many; level++) {
                strokes.moved(at.level(level).image(), Move.TO_BE_DRAWN_ON);
                covered(commands, at.level(level).view(), at.wide(level), at.tall(level), down, at.down(level),
                        downward, Optional.empty());
                strokes.moved(at.level(level).image(), Move.TO_BE_SAMPLED);
            }
            for (int level = many; level > 1; level--) {
                strokes.moved(at.level(level - 1).image(), Move.TO_BE_ADDED_TO);
                covered(commands, at.level(level - 1).view(), at.wide(level - 1), at.tall(level - 1), up,
                        at.up(level), upward, Optional.empty());
                strokes.moved(at.level(level - 1).image(), Move.TO_BE_SAMPLED);
            }
        }
        meter.measured(this, commands, at);
        shownOn(commands, strokes, shown, at);
    }

    /** Drawing begun on {@code shown}, against the scene's depths in {@code at}, and the last look drawn over it. */
    private void shownOn(final VkCommandBuffer commands, final Strokes strokes, final Ground shown, final Levels at) {
        strokes.moved(shown.colours(), Move.TO_BE_DRAWN_ON);
        strokes.moved(at.depths().image(), Move.TO_BE_DRAWN_AGAINST_AGAIN);
        covered(commands, shown.view(), shown.width(), shown.height(), last, at.last(), lastly,
                Optional.of(at.depths()));
    }

    /**
     * The picture just drawn gathered: begun with, the first time; added to what was gathered, after; and, the last
     * time, what was gathered put back on the picture, for the rest to be brought from.
     */
    private void gathered(final VkCommandBuffer commands, final Strokes strokes, final Levels at) {
        final Sheet gathering = at.gathered();
        strokes.moved(gathering.image(), time == 0 ? Move.TO_BE_DRAWN_ON : Move.TO_BE_ADDED_TO);
        covered(commands, gathering.view(), at.wide(0), at.tall(0), time == 0 ? gather : added,
                at.gathering(time == 0 ? 0 : 1), each, Optional.empty());
        strokes.moved(gathering.image(), Move.TO_BE_SAMPLED);
        if (time == times - 1) {
            strokes.moved(at.scene().image(), Move.TO_BE_DRAWN_ON);
            covered(commands, at.scene().view(), at.wide(0), at.tall(0), gather, at.gathering(2),
                    whole, Optional.empty());
            strokes.moved(at.scene().image(), Move.TO_BE_SAMPLED);
        }
    }

    /**
     * Drawing begun on the picture seen as {@code onto}, {@code width} pixels by {@code height}, and {@code with}
     * drawn over all of it, reading what {@code reading} has and told {@code told}. Against {@code depths} where
     * there are any, as they are, drawing is left begun for what comes after; with none, it is ended.
     */
    void covered(final VkCommandBuffer commands, final Kept<Of.View> onto, final int width,
                         final int height, final Covering with, final Kept<Of.Bound> reading, final Filling told,
                         final Optional<Sheet> depths) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final VkRenderingAttachmentInfo.Buffer on = VkRenderingAttachmentInfo.calloc(1, stack).sType$Default()
                    .imageView(onto.raw()).imageLayout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL)
                    .loadOp(with.onto() == Covering.Onto.WIDE_ADDED ? VK_ATTACHMENT_LOAD_OP_LOAD
                            : VK_ATTACHMENT_LOAD_OP_DONT_CARE)
                    .storeOp(VK_ATTACHMENT_STORE_OP_STORE);
            final VkRenderingInfo whole = VkRenderingInfo.calloc(stack).sType$Default()
                    .renderArea(area -> area.extent(size -> size.width(width).height(height)))
                    .layerCount(1).pColorAttachments(on);
            depths.ifPresent(sheet -> whole.pDepthAttachment(VkRenderingAttachmentInfo.calloc(stack).sType$Default()
                    .imageView(sheet.view().raw()).imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_ATTACHMENT_OPTIMAL)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_LOAD).storeOp(VK_ATTACHMENT_STORE_OP_DONT_CARE)));
            vkCmdBeginRendering(commands, whole);
            vkCmdSetViewport(commands, 0, VkViewport.calloc(1, stack).width(width).height(height).maxDepth(1));
            final VkRect2D.Buffer within = VkRect2D.calloc(1, stack);
            within.extent().width(width).height(height);
            vkCmdSetScissor(commands, 0, within);
            vkCmdBindPipeline(commands, VK_PIPELINE_BIND_POINT_GRAPHICS, with.pipeline().raw());
            vkCmdBindDescriptorSets(commands, VK_PIPELINE_BIND_POINT_GRAPHICS, with.telling().raw(), 0,
                    stack.longs(reading.raw()), null);
            final ByteBuffer telling = told.filled();
            vkCmdPushConstants(commands, with.telling().raw(), VK_SHADER_STAGE_FRAGMENT_BIT, 0,
                    stack.malloc(telling.remaining()).put(telling).flip());
            vkCmdDraw(commands, 3, 1, 0, 0);
            if (depths.isEmpty()) {
                vkCmdEndRendering(commands);
            }
        }
    }

    @Override
    public void close() {
        levels.ifPresent(Levels::close);
        levels = Optional.empty();
        meter.close();
        reworked.close();
        sampler.close();
    }
}
