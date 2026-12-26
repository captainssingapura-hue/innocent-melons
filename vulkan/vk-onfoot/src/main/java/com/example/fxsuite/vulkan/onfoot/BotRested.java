package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.scene.Frame;

import java.util.List;
import java.util.Optional;

/**
 * The low-poly bot at rest: its parts where its place is, its head turned as far as it looks round and no further
 * than a head turns; and where its eyes then are.
 *
 * @param rested how and where it rests
 * @param scale  how big it is, of full size
 */
record BotRested(Rested rested, double scale) {

    /** Where its eyes are over its place, seated and lying: how high, and how far ahead. */
    private static final double SEATED_HIGH = 86;
    private static final double SEATED_AHEAD = 8;
    private static final double LYING_HIGH = 24;
    private static final double LYING_AHEAD = 74;

    Optional<List<Courier.Placed>> drawn(final double look, final boolean headless) {
        final Mat4 placed = rested.matrix().times(new Sized(scale).matrix());
        final Bot bot = new Bot();
        final double head = Math.max(-Rested.HEAD, Math.min(Rested.HEAD, look));
        return bot.rested(rested.posture(), head).map(parts -> headless ? bot.headless(parts) : parts).map(
                parts -> parts.stream().map(part -> new Courier.Placed(part.tone(), placed.times(part.stands()),
                        part.round(), part.tint())).toList());
    }

    Vec3 eyes() {
        final Frame frame = rested.at().get();
        return rested.lying() ? rested.world(frame, 0, LYING_HIGH * scale, LYING_AHEAD * scale)
                : rested.world(frame, 0, SEATED_HIGH * scale, SEATED_AHEAD * scale);
    }
}
