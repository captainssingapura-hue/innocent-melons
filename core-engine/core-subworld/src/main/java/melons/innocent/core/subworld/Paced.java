package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

/**
 * What came of a walking engine's tick: the walker is still on its surface, or it has come to where its surface is
 * not. An engine that walks on a surface says only that it has left it; what is landed on next, if anything, is for
 * the world outside to decide, which knows what other surfaces there are.
 */
public sealed interface Paced {

    /** Where the walker now is, on the surface it is on or at the last spot it had of it. */
    Trod trod();

    /**
     * Still on its surface.
     *
     * @param trod where it now is
     */
    record Kept(Trod trod) implements Paced {
    }

    /**
     * Its surface is not where its step would take it.
     *
     * @param trod   where it stands, the last spot it had of its surface, going as it was
     * @param toward where its feet would be had the surface gone on, at the height they were
     */
    record Left(Trod trod, Spot toward) implements Paced {
    }
}
