package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.State;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Wish;
import melons.innocent.core.whole.Asking;
import melons.innocent.core.whole.Dispatcher;
import melons.innocent.core.whole.Given;
import melons.innocent.core.whole.Whole;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Who walks on a stage: the walk's own figure, and whoever walks beside it. The one beside is a walker of its
 * own in the same world, set down a metre and a half to the right of the figure and asked the very same thing at
 * every tick; so it has its own feet on its own ground and is barred by what it meets itself. Walkers do not
 * meet each other.
 */
public final class Walkers {

    /** What the two are called, and how far to the right the one beside is set down. */
    public static final String LEAD = "the walker";
    public static final String BESIDE = "the legs beside it";
    private static final double ASIDE = 150;

    private Walker lead = new Walker(LEAD);
    private Optional<Walker> beside = Optional.empty();
    private Optional<Standing> standing = Optional.empty();
    private Optional<Standing> companion = Optional.empty();

    /** Both set down: the figure at {@code feet} facing {@code yaw}, and whoever is beside it to its right. */
    public void set(final Spot feet, final double yaw) {
        final double way = Math.toRadians(yaw);
        standing = Optional.of(new Standing(feet, yaw));
        companion = beside.map(walker -> new Standing(
                feet.plus(new Spot(Math.cos(way), 0, -Math.sin(way)).times(ASIDE)), yaw));
    }

    /** The figure is as big as {@code sizes} say. */
    public void sized(final Biped sizes) {
        lead = lead.sized(sizes);
    }

    /** The figure's hands keep hold as {@code kinds} say. */
    public void holding(final List<Leaf<?>> kinds) {
        lead = lead.holding(kinds);
    }

    /** Someone as big as {@code sizes} say walks beside the figure, from when it is next set down. */
    public void beside(final Biped sizes) {
        beside = Optional.of(new Walker(BESIDE, sizes));
    }

    public boolean set() {
        return standing.isPresent();
    }

    public Standing standing() {
        return standing.orElseThrow();
    }

    /** How whoever walks beside the figure stands; nothing if nobody does. */
    public Optional<Standing> companion() {
        return companion;
    }

    /** A tick of {@code things} with both in it, each asked {@code wish}. */
    public Given ticked(final Dispatcher dispatcher, final State things, final Wish wish) {
        Whole whole = new Whole(things).walked(lead, standing());
        final Map<String, Wish> wishes = new LinkedHashMap<>(Map.of(LEAD, wish));
        if (beside.isPresent() && companion.isPresent()) {
            whole = whole.walked(beside.get(), companion.get());
            wishes.put(BESIDE, wish);
        }
        final Given given = dispatcher.ticked(whole, new Asking(new Asked(), wishes));
        standing = Optional.of(given.whole().standings().get(LEAD));
        companion = companion.map(was -> given.whole().standings().get(BESIDE));
        return given;
    }
}
