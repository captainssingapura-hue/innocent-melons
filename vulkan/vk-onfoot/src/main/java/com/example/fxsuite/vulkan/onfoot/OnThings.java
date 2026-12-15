package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.State;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Stride;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.core.whole.Dispatcher;
import melons.innocent.core.whole.Given;

import java.util.List;
import java.util.Optional;

/**
 * A world of the core's own things, as the world a walk's figure goes in: whatever stands in it, of whatever
 * shape, with the core's walker among them, things and walker ticked together by the core's one tick. Nothing is
 * asked of the things; where they move, they move as the core moves them.
 */
public final class OnThings implements Stage {

    private final Walkers walkers = new Walkers();
    private final Dispatcher dispatcher;
    private State things;
    private Optional<Stride> why = Optional.empty();

    /** A stage of {@code things}, ticked by {@code core}, their surfaces as {@code facts} say, walked by {@code walks}. */
    public OnThings(final Core<?> core, final State things, final Facts facts, final Walks walks) {
        this.dispatcher = new Dispatcher(core, walks, facts);
        this.things = things;
    }

    /** The same, walked by a walking engine that explains nothing. */
    public OnThings(final Core<?> core, final State things, final Facts facts) {
        this(core, things, facts, new Walks());
    }

    @Override
    public void set(final Spot feet, final double yaw) {
        walkers.set(feet, yaw);
    }

    @Override
    public void sized(final Biped sizes) {
        walkers.sized(sizes);
    }

    @Override
    public void holding(final List<Leaf<?>> kinds) {
        walkers.holding(kinds);
    }

    @Override
    public void beside(final List<Beside> others) {
        walkers.beside(others);
    }

    @Override
    public List<Standing> companions() {
        return walkers.companions();
    }

    @Override
    public void strewn(final List<Strewn> loose) {
        for (final Strewn thing : loose) {
            things = things.stood(thing.rigid(), thing.placed());
        }
    }

    @Override
    public void marching(final Leaf<?> gait) {
        walkers.marching(gait);
    }

    @Override
    public boolean set() {
        return walkers.set();
    }

    @Override
    public Standing standing() {
        return walkers.standing();
    }

    @Override
    public Standing ticked(final Wish wish) {
        final Given given = walkers.ticked(dispatcher, things, wish);
        things = given.whole().things();
        why = Optional.ofNullable(given.strides().get(Walkers.LEAD));
        return standing();
    }

    @Override
    public State state() {
        return things;
    }

    /** What the walking engine said of the figure's last tick, where it explains. */
    public Optional<Stride> why() {
        return why;
    }
}
