package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.State;
import melons.innocent.core.rest.Still;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.tick.Ticker;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.core.whole.Asking;
import melons.innocent.core.whole.Dispatcher;
import melons.innocent.core.whole.Given;
import melons.innocent.core.whole.Whole;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Shapes;

import java.util.Map;
import java.util.Optional;

/**
 * Any place of boxes on level ground, as a world for the core's walker: the place's blocks handed to the core as
 * things that never move ({@link Blocks}), the walker among them, and the two ticked together by the core's one
 * tick. Nothing in it moves but the walker. Every surface is dry, and of no stuff in particular.
 *
 * <p>The core is handed only the blocks near the walker, and handed them afresh when the walker has gone some way
 * or the place says what is in the way has changed.
 */
public final class OnBlocks implements Stage {

    /** What the walker is called. */
    private static final String NAME = "the walker";
    /** How far round the walker blocks are handed to the core, and how far it goes before they are handed afresh. */
    private static final double NEAR = 6_000;
    private static final double AFRESH = 1_500;

    private Walker walker = new Walker(NAME);
    private final Dispatcher dispatcher = new Dispatcher(new Core<>(new Still()), new Walks(), new Facts() {
        @Override
        public Node material(final String provider, final Spot spot) {
            return new Shapes.Box();
        }

        @Override
        public Node condition(final String provider, final Spot spot) {
            return new Conditions.Dry();
        }
    });
    private Blocks blocks = new Blocks(Obstacles.NONE.blocks());
    private State things = new State(new Ground(), new Ticker());
    private Optional<Standing> standing = Optional.empty();
    /** Where the walker was when the core was last handed the blocks; nowhere, where they are to be handed. */
    private Optional<Spot> handed = Optional.empty();

    @Override
    public void set(final Spot feet, final double yaw) {
        standing = Optional.of(new Standing(feet, yaw));
        handed = Optional.empty();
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
        final Spot feet = standing().feet();
        if (handed.map(was -> was.minus(feet).length() > AFRESH).orElse(true)) {
            things = blocks.near(feet, NEAR, things.tick());
            handed = Optional.of(feet);
        }
        final Given given = dispatcher.ticked(new Whole(things).walked(walker, standing()),
                new Asking(new Asked(), Map.of(NAME, wish)));
        things = given.whole().things();
        standing = Optional.of(given.whole().standings().get(NAME));
        return standing();
    }

    @Override
    public State state() {
        return things;
    }

    @Override
    public void inTheWay(final Obstacles said) {
        blocks = new Blocks(said.blocks());
        handed = Optional.empty();
    }
}
