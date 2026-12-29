package melons.innocent.grounds.real;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/** How tall a place's trees are as the map of tree heights has it. */
record MappedTallness(Place place, TreeHeights heights) implements Tallness {

    @Override
    public OptionalDouble metres(final double east, final double north) {
        final OptionalInt metres = heights.metres(place.north(north), place.east(east));
        return metres.isPresent() ? OptionalDouble.of(metres.getAsInt()) : OptionalDouble.empty();
    }

    @Override
    public boolean measured() {
        return true;
    }
}
