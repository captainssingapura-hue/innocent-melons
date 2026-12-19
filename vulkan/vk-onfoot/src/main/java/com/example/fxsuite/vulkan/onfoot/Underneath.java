package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.flight.Below;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Walkable;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;

/**
 * What lies below a spot, for a flight, asked of the setting it flies in: the top of the highest thing there, be it a
 * tower's roof, a hillside or the bed of a pond below where height is nothing; and so far down where there is nothing
 * at all. So a flight is kept over the ground that is there, and no level ground is taken for granted.
 */
public record Underneath(Setting setting, double otherwise) implements Below {

    /** How high it looks from, and how far down, in centimetres. */
    private static final double FROM = 1_000_000;
    private static final double REACH = 2_000_000;

    @Override
    public double under(final double x, final double z) {
        return under(x, z, FROM);
    }

    @Override
    public double under(final double x, final double z, final double from) {
        final SortedSet<String> names = setting.named(new Bounds(new Spot(x - 1, FROM - REACH, z - 1), new Spot(x + 1,
                FROM, z + 1)));
        final List<Walkable> all = new ArrayList<>(setting.within(names));
        all.addAll(setting.surfaces(names));
        return all.stream().flatMap(one -> one.under(x, z, from, REACH).stream()).mapToDouble(Footing::high).max()
                .orElse(otherwise);
    }
}
