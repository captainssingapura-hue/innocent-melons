package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.avatar.look.Gait;
import com.example.fxsuite.avatar.sim.Avatar;
import com.example.fxsuite.avatar.sim.Body;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.bench.subject.Tone;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Where the eyes of a flight's bot are: midway between the two that glow among its parts as it is drawn; or,
 * steadied, where they would be if it stood still where it is, facing as it faces, so they go as the body goes and
 * not as the head does.
 *
 * @param bot  the bot
 * @param head how high over its feet its head is, where it has no eyes that glow
 */
record BotEyes(Bot bot, double head) {

    /** Its eyes held still where {@code shown} has it, the bot {@code scale} of its full size. */
    Vec3 steady(final Aloft shown, final double scale) {
        final Body still = Body.standing(new com.example.fxsuite.avatar.sim.Vec3(0, 0, 0), 0);
        final Vec3 from = glowing(bot.placed(still, 0, Gait.of(new Avatar(still, false), 0, 0)))
                .orElse(new Vec3(0, head, 0)).times(scale);
        final double sin = Math.sin(Math.toRadians(shown.yaw()));
        final double cos = Math.cos(Math.toRadians(shown.yaw()));
        return new Vec3(shown.feet().x() + cos * from.x() + sin * from.z(), shown.feet().y() + from.y(),
                shown.feet().z() - sin * from.x() + cos * from.z());
    }

    /** Midway between the eyes that glow among {@code parts}; nowhere, where the figure has none. */
    Optional<Vec3> glowing(final List<Courier.Placed> parts) {
        final List<Courier.Placed> glowing = parts.stream().filter(part -> part.tone() == Tone.VISOR).toList();
        if (glowing.isEmpty()) {
            return Optional.empty();
        }
        Vec3 sum = new Vec3(0, 0, 0);
        for (final Courier.Placed eye : glowing) {
            sum = sum.plus(new Vec3(eye.stands().at(0, 3), eye.stands().at(1, 3), eye.stands().at(2, 3)));
        }
        return Optional.of(sum.times(1.0 / glowing.size()));
    }
}
