package com.example.fxsuite.vulkan.flight;

import java.util.Optional;

/**
 * What is below a point flown over: how high the top of whatever lies there is, the ground or the water over it,
 * whichever is higher, in centimetres, height counted up, in the renderer's frame. Read, never changed: the flight
 * keeps above it and does nothing else with it.
 */
public interface Below {

    /** How high whatever lies at ({@code x}, {@code z}) reaches. */
    double under(double x, double z);

    /**
     * How high whatever lies at ({@code x}, {@code z}) reaches at or under the height {@code from}: what is below
     * something that is itself so high, which under a roof is the floor and not the roof. The top of all there is,
     * unless what is below says otherwise, as open land need not.
     */
    default double under(final double x, final double z, final double from) {
        return under(x, z);
    }

    /**
     * How high over the sea the level is where height is nothing, in centimetres: what is added to a height to say
     * an elevation. Nothing, unless what is below is a piece of the Earth that knows.
     */
    default double datum() {
        return 0;
    }

    /**
     * Where on the Earth a spot of the world is, where what is below is a place of the Earth and knows: its
     * latitude, degrees north, and its longitude, degrees east. Nothing, unless said.
     */
    default Optional<double[]> onEarth(final double x, final double z) {
        return Optional.empty();
    }
}
