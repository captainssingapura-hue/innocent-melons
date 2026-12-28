package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * A lake as a map has it: roughly.
 *
 * @param name  what it is called; nothing, where the map does not say
 * @param kind  what kind of lake it is
 * @param rings its shores and those of its islands, each closed, no matter which is which
 */
public record Outline(String name, Kind kind, List<List<Spot>> rings) {

    /** What kind of lake one is. */
    public enum Kind {
        LAKE, RESERVOIR, SALT,
        /** One that is dry in most years: salt or clay. */
        DRY
    }

    public Outline {
        rings = rings.stream().map(List::copyOf).toList();
        if (rings.isEmpty()) {
            throw new IllegalArgumentException("a lake with no shore: " + name);
        }
    }
}
