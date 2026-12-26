package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * What lies below, for one picture: a place is asked about once, however many of the picture's parts want to know it
 * (the camera, the ground under the figure, the readout), since among buildings each asking is a look down through
 * all of them and the run is held still meanwhile. Good for as long as the world stands as it does, and no longer.
 */
final class BelowOnce implements Below {

    private final Below below;
    private final Map<Vec3, Double> told = new HashMap<>();

    BelowOnce(final Below below) {
        this.below = below;
    }

    @Override
    public double under(final double x, final double z) {
        return told.computeIfAbsent(new Vec3(x, Double.POSITIVE_INFINITY, z), any -> below.under(x, z));
    }

    @Override
    public double under(final double x, final double z, final double from) {
        return told.computeIfAbsent(new Vec3(x, from, z), any -> below.under(x, z, from));
    }

    @Override
    public double datum() {
        return below.datum();
    }

    @Override
    public Optional<double[]> onEarth(final double x, final double z) {
        return below.onEarth(x, z);
    }
}
