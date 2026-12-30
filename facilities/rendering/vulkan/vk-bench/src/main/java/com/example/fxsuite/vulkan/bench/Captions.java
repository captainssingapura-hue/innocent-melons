package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * What is laid over a picture: the readouts and the names of its place and its run, unless they are to be left out;
 * and what the run is doing other than going, in a line of its own.
 *
 * @param bare   whether the readouts and the names are left out
 * @param notice that line; nothing in it, where there is nothing to say
 */
record Captions(BooleanSupplier bare, Supplier<String> notice) {

    private static final double LETTER = 0.045;
    private static final double HIGH = 0.78;
    private static final double ROUND = 0.03;

    /** Those of a window whose run {@code deck} stops. */
    Captions(final Deck deck) {
        this(deck::bare, deck::notice);
    }

    /** They by {@code pass}, over {@code over}, {@code readouts} laying the readouts and the names. */
    void laid(final Pass pass, final Overlay.Over over, final Runnable readouts) {
        if (!bare.getAsBoolean()) {
            readouts.run();
        }
        final String said = notice.get().toUpperCase(Locale.ROOT);
        if (!said.isEmpty()) {
            final double half = over.wide(said, LETTER) / 2;
            over.shade(pass, -half - ROUND, HIGH - ROUND, half + ROUND, HIGH + LETTER + ROUND);
            over.text(pass, said, -half, HIGH, LETTER, new Vec3(1, 0.86, 0.45));
        }
    }
}
