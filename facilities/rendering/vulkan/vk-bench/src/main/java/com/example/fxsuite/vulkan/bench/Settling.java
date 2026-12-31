package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.view.Camera;

/**
 * A place waited for till all that is seen of it is on the card: a film's frame is drawn at the run's own time, so
 * waiting for what streams onto the card costs no frame.
 *
 * @param place the place
 */
record Settling(Place place) {

    /** How long a frame waits, at most, in thousand-millionths of a second. */
    private static final long WAITING = 20_000_000_000L;

    /** Readied for {@code camera} again and again till it has settled, or it has been waited for long enough. */
    void settled(final Camera camera) {
        final long began = System.nanoTime();
        place.readied(camera);
        while (!place.settled() && System.nanoTime() - began < WAITING) {
            Thread.onSpinWait();
            place.readied(camera);
        }
    }
}
