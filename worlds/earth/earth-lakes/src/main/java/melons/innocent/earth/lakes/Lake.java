package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;

/**
 * A lake as the land has it.
 *
 * @param name  what it is called; nothing, where the map does not say
 * @param kind  what kind of lake it is
 * @param level how high its water is, in metres over the sea
 * @param bed   whether the heights are those of its bed; else they are those of its water
 * @param km    how large it is, in square kilometres
 * @param at    a spot in it, near its middle
 * @param water where it is
 */
public record Lake(String name, Outline.Kind kind, double level, boolean bed, double km, Spot at, Patch water) {

    /** The same with its water so high. */
    Lake at(final double other) {
        return new Lake(name, kind, other, bed, km, at, water);
    }

    /** Whether a spot is in it. */
    public boolean covers(final double north, final double east) {
        return water.share(north, east) >= 0.5;
    }
}
