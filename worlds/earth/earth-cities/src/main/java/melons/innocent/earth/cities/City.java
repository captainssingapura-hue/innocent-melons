package melons.innocent.earth.cities;

import melons.innocent.earth.globe.Spot;

/**
 * A place where people live.
 *
 * @param name   what it is called
 * @param kind   what it is
 * @param people how many live in it and round it, roughly; nothing, where that is not said
 * @param spot   where it is
 */
public record City(String name, Kind kind, int people, Spot spot) {

    /** What a place is, as the map has it, and how much more it counts for than its people alone. */
    public enum Kind {
        /** The capital of a country. */
        CAPITAL(4, 500_000),
        /** Where a province or a state is governed from, or a country besides from its capital. */
        SEAT(2, 10_000),
        TOWN(1, 1_000),
        /** Where some stay to study the ice. */
        STATION(1, 10_000);

        private final double times;
        private final double least;

        Kind(final double times, final double least) {
            this.times = times;
            this.least = least;
        }
    }

    /** How much it counts for beside others, as if by its people. */
    public double weight() {
        return Math.max(kind.least, kind.times * people);
    }
}
