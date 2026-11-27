package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.bench.subject.GunBot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Upright;
import melons.innocent.physics.existences.Movements;

import java.util.List;

/**
 * Who walks beside a walk's figure, in a row to its right, so that whatever the legs do is seen done by each: a
 * bot holding a sword, a bot carrying a melon in both hands, and two legs carrying a gun. With the walk's own
 * figure, bare-handed unless it is said otherwise, that is the four a movement of the legs is shown on: empty
 * hands, one hand taken, both taken, and no hands at all.
 *
 * @param bot the bot the two with things in their hands are
 * @param gun the legs carrying a gun
 */
record Row(Bot bot, GunBot gun) {

    /** A man's bot twice and the gun's legs. */
    Row() {
        this(new Bot(), new GunBot());
    }

    /** What the hands of the one at {@code place} keep hold of: the first a sword, the second a melon, then none. */
    private List<Leaf<?>> holds(final int place) {
        return place == 0 ? List.of(new Movements.GenericOneHanded())
                : place == 1 ? List.of(new Movements.GenericCarry()) : List.of();
    }

    /** The walkers they are, the nearest the figure first. */
    List<Beside> beside() {
        return List.of(new Beside("the bot with a sword", bot.sizes(), holds(0)),
                new Beside("the bot with a melon", bot.sizes(), holds(1)),
                new Beside("the legs with a gun", gun.sizes(), holds(2)));
    }

    /** The one at {@code place}, in its own frame, its body as {@code posture} says and its arms as {@code hands}. */
    List<Courier.Placed> held(final int place, final Upright posture, final Hands hands) {
        return place < 2 ? new Dressed(bot, holds(place)).held(posture, hands) : gun.held(posture, hands);
    }
}
