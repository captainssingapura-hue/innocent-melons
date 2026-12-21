package com.example.fxsuite.vulkan.bench;

/**
 * A run held still while a picture reads it, or let go to step on: by a {@link Hold} where its steps are taken on a
 * thread of their own, by nothing where they are taken on the picture's own thread ({@link Unheld}).
 */
interface Held {

    /** The run held still: no step of it begins until it is let go. Nothing, where this thread holds it already. */
    void held();

    /** The run let go, to step on. Nothing, where this thread does not hold it. */
    void let();
}
