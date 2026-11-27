package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.State;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;

import java.util.List;

/**
 * The world a walk's figure goes in, by the core: whatever holds the core's things and its walker and ticks them
 * together. A walk sets its figure down in it, asks it for a tick at each step with what the walker is asked, and
 * is told how the walker then stands; and it asks the things as they are, for its camera. A place of boxes is one
 * ({@link OnBlocks}); a trial with a world of its own is another.
 */
public interface Stage {

    /** The walker set down at {@code feet} facing {@code yaw} degrees. */
    void set(Spot feet, double yaw);

    /** Whether the walker has been set down, and not taken away since. */
    boolean set();

    /** How the walker stands and goes: only once it has been set down. */
    Standing standing();

    /** The world a tick on, the walker asked as {@code wish} says: how it then stands and goes. */
    Standing ticked(Wish wish);

    /** The world's things as they stand, for whoever looks along a line through them. */
    State state();

    /** What a place says is in the way, as the old engine has it, now and whenever it changes. */
    default void inTheWay(final Obstacles blocks) {
    }

    /**
     * The walker is as big as {@code sizes} says: the sizes of the figure the walk draws for it, said before it is
     * set down. A world that describes its walker otherwise need not heed it.
     */
    default void sized(final Biped sizes) {
    }

    /** Its hands keep hold as {@code kinds} say, kinds of hold in the order they were taken up; a stage may not heed. */
    default void holding(final List<Leaf<?>> kinds) {
    }

    /**
     * These walk beside the figure, the first nearest it: each a walker of its own asked the same at every tick,
     * from when the figure is next set down; a stage may not heed.
     */
    default void beside(final List<Beside> others) {
    }

    /** How each one beside the figure stands, the nearest first; none if nobody does. */
    default List<Standing> companions() {
        return List.of();
    }

    /** The figure and all beside it go by {@code gait} from now on: a walk, or one of the marches. */
    default void marching(final Leaf<?> gait) {
    }

    /** These loose things are stood in the world, where each is said to be; a stage may not heed. */
    default void strewn(final List<Strewn> loose) {
    }
}
