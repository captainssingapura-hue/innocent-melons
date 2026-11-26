package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.State;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Stride;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.core.whole.Asking;
import melons.innocent.core.whole.Dispatcher;
import melons.innocent.core.whole.Given;
import melons.innocent.core.whole.Whole;

import java.util.Map;
import java.util.Optional;

/**
 * A world of the core's own things, as the world a walk's figure goes in: whatever stands in it, of whatever
 * shape, with the core's walker among them, things and walker ticked together by the core's one tick. Nothing is
 * asked of the things; where they move, they move as the core moves them.
 */
public final class OnThings implements Stage {

    /** What the walker is called. */
    private static final String NAME = "the walker";

    private Walker walker = new Walker(NAME);
    private final Dispatcher dispatcher;
    private State things;
    private Optional<Standing> standing = Optional.empty();
    private Optional<Stride> why = Optional.empty();

    /**
     * The world whose things are {@code things}, ticked by {@code core}, its surfaces as {@code facts} says;
     * the walker explains what it works out where {@code walks} does.
     */
    public OnThings(final Core<?> core, final State things, final Facts facts, final Walks walks) {
        this.dispatcher = new Dispatcher(core, walks, facts);
        this.things = things;
    }

    /** The same, the walker explaining nothing. */
    public OnThings(final Core<?> core, final State things, final Facts facts) {
        this(core, things, facts, new Walks());
    }

    @Override
    public void set(final Spot feet, final double yaw) {
        standing = Optional.of(new Standing(feet, yaw));
    }

    @Override
    public void sized(final Biped sizes) {
        walker = walker.sized(sizes);
    }

    @Override
    public boolean set() {
        return standing.isPresent();
    }

    @Override
    public Standing standing() {
        return standing.orElseThrow();
    }

    @Override
    public Standing ticked(final Wish wish) {
        final Given given = dispatcher.ticked(new Whole(things).walked(walker, standing()),
                new Asking(new Asked(), Map.of(NAME, wish)));
        things = given.whole().things();
        standing = Optional.of(given.whole().standings().get(NAME));
        why = Optional.ofNullable(given.strides().get(NAME));
        return standing();
    }

    @Override
    public State state() {
        return things;
    }

    /** Why the walker went as it did at the last tick; nothing, before any. */
    public Optional<Stride> why() {
        return why;
    }
}
