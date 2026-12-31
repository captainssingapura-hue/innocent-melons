package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.avatar.look.Gait;
import com.example.fxsuite.avatar.sim.Avatar;
import com.example.fxsuite.avatar.sim.Body;
import com.example.fxsuite.avatar.sim.Vec3;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;

import java.util.List;

/**
 * A flight's figure posed as what it is doing has it: flying, or on its feet.
 *
 * @param bot       the figure
 * @param grounding what has it on its feet, where it is
 * @param scale     how big it is, one being its full size
 */
record Posing(Bot bot, Grounding grounding, double scale) {

    /** How far a figure of full size goes in one turn of its stride, on its feet, in centimetres. */
    private static final double STRIDE = 150;

    /** The figure where {@code shown} has it, looking as {@code looking} does. */
    List<Courier.Placed> figures(final Aloft shown, final Chasing looking) {
        return new Scaled(scale).about(grounding.afoot() ? afoot(shown) : flying(shown, looking), shown.feet());
    }

    /** A body flying where the figure is, the engine's way up (down is up), for its gait to hold itself as it would. */
    private List<Courier.Placed> flying(final Aloft shown, final Chasing looking) {
        final Body body = Body.standing(at(shown), shown.yaw()).toggledFlight();
        return bot.placed(body, shown.thrust(), Gait.of(new Avatar(body, false), shown.yaw(), -looking.down()));
    }

    /** The figure on its feet: walking as fast as it goes, its stride by how far it has. */
    private List<Courier.Placed> afoot(final Aloft shown) {
        final double speed = Math.hypot(shown.going().x(), shown.going().z());
        final Body body = new Body(at(shown), shown.yaw(), shown.yaw(), speed, 0, 0, 0, false, true,
                grounding.strode() / (STRIDE * scale) * 2 * Math.PI, 0);
        return bot.placed(body, 0, Gait.of(new Avatar(body, false), shown.yaw(), 0), false, grounding::rise);
    }

    private Vec3 at(final Aloft shown) {
        return new Vec3(shown.feet().x(), -shown.feet().y(), shown.feet().z());
    }
}
