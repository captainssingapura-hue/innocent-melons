package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;

/**
 * What a flying engine is fed of a sub-world: whether there is room for a box somewhere in it. It is a function of
 * the sub-world as it is at a tick and of nothing else, so the same box is answered the same; the engine asks it
 * before it moves, as often as it likes, and learns nothing else of the sub-world.
 */
public interface Room {

    /** Whether {@code box} is clear of everything of the sub-world. */
    boolean clear(Bounds box);
}
