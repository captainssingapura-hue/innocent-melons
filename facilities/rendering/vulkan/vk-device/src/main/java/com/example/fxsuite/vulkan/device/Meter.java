package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import org.lwjgl.vulkan.VkCommandBuffer;

import java.nio.ByteBuffer;
import java.util.Optional;

import static org.lwjgl.vulkan.VK13.VK_BUFFER_USAGE_TRANSFER_DST_BIT;

/**
 * What a wide picture is brought down to one pixel by, and that pixel read back: a first look reading the picture
 * onto a small picture, and a second reading each small picture onto one half as wide and tall, down to one pixel,
 * which is copied where Java can read it once the frame is done. What the two looks make of what they read is
 * theirs; the kit hands back the pixel's four numbers as they are.
 */
final class Meter {

    /** The pixel's four numbers, sixteen bits each. */
    private static final int PIXEL = 8;

    private final Covering first;
    private final Covering reduce;
    private final Bytes read;
    private Filling firstly;
    private Filling reducing;
    private boolean asked;
    private boolean taken;

    Meter(final Reach reach, final Covering first, final Covering reduce) {
        if (first.covered().pictures() != 1 || reduce.covered().pictures() != 1
                || first.onto() != Covering.Onto.WIDE || reduce.onto() != Covering.Onto.WIDE) {
            throw new IllegalArgumentException("a wide picture's meter reads one picture with each look and writes"
                    + " wide colours");
        }
        this.first = first;
        this.reduce = reduce;
        this.read = new Bytes(reach, "a wide picture's meter, read back", PIXEL, VK_BUFFER_USAGE_TRANSFER_DST_BIT);
    }

    Covering first() {
        return first;
    }

    Covering reduce() {
        return reduce;
    }

    /** Told what its two looks are told from the next frame on, and whether to measure at all. */
    void told(final Filling firstly, final Filling reducing, final boolean measure) {
        if (!firstly.layout().equals(first.covered().told()) || !reducing.layout().equals(reduce.covered().told())) {
            throw new IllegalArgumentException("each look of a wide picture's meter is told what it reads as its own");
        }
        this.firstly = firstly;
        this.reducing = reducing;
        this.asked = measure;
    }

    /** {@code at}'s picture brought down to one pixel by {@code commands}, and that pixel copied back. */
    void measured(final Wide wide, final VkCommandBuffer commands, final Levels at) {
        if (!asked) {
            return;
        }
        final Strokes strokes = new Strokes(commands);
        for (int step = 0; step < Levels.METER_STEPS; step++) {
            final Sheet sheet = at.meter(step);
            strokes.moved(sheet.image(), Move.TO_BE_DRAWN_ON);
            wide.covered(commands, sheet.view(), Levels.METERED >> step, Math.max(1, Levels.METERED / 2 >> step),
                    step == 0 ? first : reduce, at.metering(step), step == 0 ? firstly : reducing, Optional.empty());
            if (step + 1 < Levels.METER_STEPS) {
                strokes.moved(sheet.image(), Move.TO_BE_SAMPLED);
            } else {
                strokes.moved(sheet.image(), Move.TO_BE_READ);
                strokes.read(sheet.image(), read, 1, 1);
            }
        }
        taken = true;
    }

    /** The last pixel measured, its four numbers; nothing until a frame has been measured. */
    Optional<double[]> reading() {
        if (!taken) {
            return Optional.empty();
        }
        final ByteBuffer bytes = read.read();
        final double[] four = new double[PIXEL / 2];
        for (int at = 0; at < four.length; at++) {
            four[at] = Float.float16ToFloat(bytes.getShort(2 * at));
        }
        return Optional.of(four);
    }

    /** Forgotten what it measured, as for pictures made again. */
    void forgotten() {
        taken = false;
    }

    void close() {
        read.close();
    }
}
