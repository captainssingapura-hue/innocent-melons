package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.bench.subject.Melon;
import com.example.fxsuite.vulkan.bench.subject.Sword;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.Upright;
import melons.innocent.physics.existences.Movements;

import java.util.ArrayList;
import java.util.List;

/**
 * A bot and what is in its hands: the bot holding its posture, with a sword at its right palm where it keeps a
 * one-handed hold, and a melon between its palms where it carries one. What is in a hand is drawn where the hand
 * is, whichever movement has the hand; so a sword whose hand a melon has taken goes with the melon.
 *
 * @param bot   the bot
 * @param holds what its hands keep hold of
 */
record Dressed(Bot bot, List<Leaf<?>> holds) {

    /** Its parts and its things, in its own frame, its body as {@code posture} says and its arms as {@code hands}. */
    List<Courier.Placed> held(final Upright posture, final Hands hands) {
        final List<Courier.Placed> all = new ArrayList<>(bot.held(posture, hands));
        final double times = bot.tall() / new Bot().tall();
        if (holds.contains(new Movements.GenericOneHanded())) {
            all.addAll(new Sword(times).at(bot.palm(posture, hands, Leg.RIGHT)));
        }
        if (holds.contains(new Movements.GenericCarry())) {
            all.addAll(new Melon(times).between(bot.palm(posture, hands, Leg.LEFT),
                    bot.palm(posture, hands, Leg.RIGHT)));
        }
        return all;
    }
}
