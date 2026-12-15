package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.State;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.tick.Ticker;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.core.whole.Dispatcher;
import melons.innocent.core.whole.Given;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Shapes;

import java.util.ArrayList;
import java.util.List;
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

    /** How near a block is handed to the core, and how far the figure goes before they are handed afresh. */
    private static final double NEAR = 6_000;
    private static final double AFRESH = 1_500;

    private final Walkers walkers = new Walkers();
    private final Dispatcher dispatcher = new Dispatcher(new Core<>(new Loose()), new Walks(), new Facts() {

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
    private Optional<Spot> handed = Optional.empty();
    private final List<Rigid> strewn = new ArrayList<>();
    /** Things of the place's own that stand whatever is near, handed every time with the blocks. */
    private final State fixed;

    /** A place of boxes and nothing else. */
    public OnBlocks() {
        this(new State(new Ground(), new Ticker()));
    }

    /** A place of boxes and of {@code fixed}'s things besides, which stand wherever the walker is. */
    public OnBlocks(final State fixed) {
        this.fixed = fixed;
    }

    @Override
    public void set(final Spot feet, final double yaw) {
        walkers.set(feet, yaw);
        handed = Optional.empty();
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
            strewn.add(thing.rigid());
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
        final Spot feet = standing().feet();
        if (handed.map(was -> was.minus(feet).length() > AFRESH).orElse(true)) {
            // the blocks near it are handed afresh; what lies about loose is stood again where it has come to
            final State before = things;
            things = blocks.near(feet, NEAR, things.tick());
            for (final String name : fixed.things().keySet()) {
                things = things.stood(fixed.things().get(name), fixed.placed(name).orElseThrow());
            }
            for (final Rigid loose : strewn) {
                things = things.stood(loose, before.placed(loose.name()).orElseThrow());
            }
            handed = Optional.of(feet);
        }
        final Given given = walkers.ticked(dispatcher, things, wish);
        things = given.whole().things();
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
