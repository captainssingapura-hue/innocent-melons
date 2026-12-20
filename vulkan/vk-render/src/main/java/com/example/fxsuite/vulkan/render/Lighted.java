package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Lamps;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.shade.Lamping;

import java.util.List;

/**
 * The lights a place says, kept on the card for the looks lit by them: laid out again ({@link Lamping}) and put on
 * the card only when the place hands other lights than it last did, which it does only when they change; asked each
 * frame, it costs nothing then.
 */
public final class Lighted implements AutoCloseable {

    private static final double MILLION = 1e6;

    private final Lamps lamps;
    private List<Lamp> told;
    private int count;
    private double took;

    /** Lights on {@code card}: none, until told some. */
    public Lighted(final Card card) {
        this.lamps = card.lamps();
    }

    /** Kept as {@code those} say, where they are other lights than were last told; and on the card, for frames. */
    public Lamps told(final List<Lamp> those) {
        if (those != told) {
            final long began = System.nanoTime();
            lamps.filled(new Lamping(those).packed());
            took = (System.nanoTime() - began) / MILLION;
            told = those;
            count = those.size();
        }
        return lamps;
    }

    /** In a few words, how many lights there are and how long they last took to lay out and put on the card. */
    public String said() {
        return String.format(java.util.Locale.ROOT, "%d lights, laid out in %.1f ms", count, took);
    }

    @Override
    public void close() {
        lamps.close();
    }
}
