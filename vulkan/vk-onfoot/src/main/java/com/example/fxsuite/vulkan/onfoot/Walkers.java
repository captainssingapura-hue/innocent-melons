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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Who walks on a stage: the walk's own figure, and whoever walks beside it. Each one beside is a walker of its
 * own in the same world, set down where it is said to be from the figure, and asked the very
 * same thing at every tick; so each has its own feet on its own ground and is barred by what it meets itself.
 * All of them go by one gait, a walk or a march. Walkers do not meet each other.
 */
public final class Walkers {

    /** What the figure is called. */
    public static final String LEAD = "the walker";

    private Walker lead = new Walker(LEAD);
    private List<Walker> beside = List.of();
    private List<Beside> places = List.of();
    private Optional<Standing> standing = Optional.empty();
    private List<Standing> companions = List.of();

    /** All set down: the figure at {@code feet} facing {@code yaw}, and each one beside it further to its right. */
    public void set(final Spot feet, final double yaw) {
        final double way = Math.toRadians(yaw);
        final Spot right = new Spot(Math.cos(way), 0, -Math.sin(way));
        final Spot ahead = new Spot(Math.sin(way), 0, Math.cos(way));
        standing = Optional.of(new Standing(feet, yaw));
        final List<Standing> set = new ArrayList<>();
        for (final Beside other : places) {
            set.add(new Standing(feet.plus(right.times(other.right())).minus(ahead.times(other.behind())), yaw));
        }
        companions = List.copyOf(set);
    }

    /** The figure is as big as {@code sizes} say. */
    public void sized(final Biped sizes) {
        lead = lead.sized(sizes);
    }

    /** The figure's hands keep hold as {@code kinds} say. */
    public void holding(final List<Leaf<?>> kinds) {
        lead = lead.holding(kinds);
    }

    /** These walk beside the figure, the first nearest it, from when it is next set down. */
    public void beside(final List<Beside> others) {
        places = List.copyOf(others);
        beside = others.stream().map(other -> new Walker(other.name(), other.sizes()).holding(other.holds())
                .going(lead.gait())).toList();
    }

    /** All of them go by {@code gait} from now on: a walk, or one of the marches. */
    public void marching(final Leaf<?> gait) {
        lead = lead.going(gait);
        beside = beside.stream().map(walker -> walker.going(gait)).toList();
    }

    public boolean set() {
        return standing.isPresent();
    }

    public Standing standing() {
        return standing.orElseThrow();
    }

    /** How each one beside the figure stands, the nearest first; none before they are set down. */
    public List<Standing> companions() {
        return companions;
    }

    /** A tick of {@code things} with all of them in it, each asked {@code wish}. */
    public Given ticked(final Dispatcher dispatcher, final State things, final Wish wish) {
        Whole whole = new Whole(things).walked(lead, standing());
        final Map<String, Wish> wishes = new LinkedHashMap<>(Map.of(LEAD, wish));
        final boolean accompanied = companions.size() == beside.size();
        for (int place = 0; accompanied && place < beside.size(); place++) {
            whole = whole.walked(beside.get(place), companions.get(place));
            wishes.put(beside.get(place).name(), wish);
        }
        final Given given = dispatcher.ticked(whole, new Asking(new Asked(), wishes));
        standing = Optional.of(given.whole().standings().get(LEAD));
        if (accompanied) {
            companions = beside.stream().map(walker -> given.whole().standings().get(walker.name())).toList();
        }
        return given;
    }
}
