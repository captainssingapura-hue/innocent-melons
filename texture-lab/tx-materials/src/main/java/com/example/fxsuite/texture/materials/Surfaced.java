package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Surface;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The materials of one place, each with the one surface it has there: the very same, however often and by whomever it is
 * asked for. What draws tells surfaces apart by which they are, and a look is slow to make ready; so a place that asks
 * {@link Shades} afresh for each thing in it makes the same look again for each. Any thread may ask.
 */
public final class Surfaced {

    private final Map<Material, Surface> all = new ConcurrentHashMap<>();

    /** {@code material}'s surface. */
    public Surface of(final Material material) {
        return all.computeIfAbsent(material, new Shades()::of);
    }

    /** Every surface that has been asked for so far. */
    public List<Surface> all() {
        return List.copyOf(all.values());
    }
}
